package com.jurado.shopapp.data.repository

import android.content.Context
import android.net.Uri
import com.jurado.shopapp.data.remote.api.ProductApi
import com.jurado.shopapp.data.remote.dto.RestockRequestDto
import com.jurado.shopapp.data.remote.dto.toDomain
import com.jurado.shopapp.data.remote.dto.toRequest
import com.jurado.shopapp.data.remote.parseApiError
import com.jurado.shopapp.domain.model.Product
import com.jurado.shopapp.domain.model.ProductFilters
import com.jurado.shopapp.domain.model.ProductPayload
import com.jurado.shopapp.domain.repository.ProductRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val api: ProductApi,
    @ApplicationContext private val context: Context,
) : ProductRepository {

    override suspend fun getProducts(filters: ProductFilters): Result<Pair<List<Product>, Int>> =
        runCatching {
            val params = buildMap<String, String> {
                filters.search?.let   { put("search",    it) }
                filters.category?.let { put("category",  it.toString()) }
                filters.priceMin?.let { put("price_min", it.toString()) }
                filters.priceMax?.let { put("price_max", it.toString()) }
                filters.stockMin?.let { put("stock_min", it.toString()) }
                filters.isActive?.let { put("is_active", it.toString()) }
                filters.ordering?.let { put("ordering",  it) }
                put("page",      filters.page.toString())
                put("page_size", filters.pageSize.toString())
            }
            val response = api.getProducts(params)
            if (response.isSuccessful) {
                val body = response.body()!!
                Pair(body.results.map { it.toDomain() }, body.count)
            } else throw parseApiError(response.code(), response.errorBody())
        }

    override suspend fun getProduct(id: Int): Result<Product> = runCatching {
        val response = api.getProduct(id)
        if (response.isSuccessful) response.body()!!.toDomain()
        else throw parseApiError(response.code(), response.errorBody())
    }

    override suspend fun createProduct(payload: ProductPayload): Result<Product> = runCatching {
        val response = api.createProduct(payload.toRequest())
        if (response.isSuccessful) response.body()!!.toDomain()
        else throw parseApiError(response.code(), response.errorBody())
    }

    override suspend fun updateProduct(id: Int, payload: ProductPayload): Result<Product> =
        runCatching {
            val response = api.updateProduct(id, payload.toRequest())
            if (response.isSuccessful) response.body()!!.toDomain()
            else throw parseApiError(response.code(), response.errorBody())
        }

    override suspend fun deleteProduct(id: Int): Result<Unit> = runCatching {
        val response = api.deleteProduct(id)
        if (!response.isSuccessful) throw parseApiError(response.code(), response.errorBody())
    }

    override suspend fun restock(id: Int, quantity: Int): Result<Int> = runCatching {
        val response = api.restock(id, RestockRequestDto(quantity))
        if (response.isSuccessful) response.body()!!.newStock
        else throw parseApiError(response.code(), response.errorBody())
    }

    override suspend fun getStats(): Result<Map<String, Any>> = runCatching {
        val response = api.getStats()
        if (response.isSuccessful) {
            val s = response.body()!!
            mapOf(
                "total_active"   to s.totalActive,
                "total_inactive" to s.totalInactive,
                "avg_price"      to (s.avgPrice ?: 0.0),
                "total_stock"    to (s.totalStock ?: 0),
                "out_of_stock"   to s.outOfStock,
            )
        } else throw parseApiError(response.code(), response.errorBody())
    }

    override suspend fun uploadProductImage(id: Int, uri: Uri): Result<String> =
        runCatching {
            val part     = uri.toMultipart(context, fieldName = "image")
            val response = api.uploadProductImage(id, part)
            if (response.isSuccessful) {
                response.body()?.imageUrl
                    ?: throw IllegalStateException("El servidor no devolvió una URL de imagen")
            } else {
                throw parseApiError(response.code(), response.errorBody())
            }
        }
}

// ── Extensión interna reutilizada por ambos repositorios ──────────────────────

/**
 * Convierte una URI de la galería en un [MultipartBody.Part] listo para Retrofit.
 * Detecta el MIME type real del archivo; si no puede determinarlo usa `image/jpeg`.
 */
internal fun Uri.toMultipart(context: Context, fieldName: String): MultipartBody.Part {
    val resolver    = context.contentResolver
    val mimeType    = resolver.getType(this) ?: "image/jpeg"
    val bytes       = resolver.openInputStream(this)?.use { it.readBytes() }
        ?: error("No se pudo leer el archivo seleccionado")
    val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
    val extension   = mimeType.substringAfterLast('/', "jpg").substringBefore(';')
    val fileName    = "upload.$extension"
    return MultipartBody.Part.createFormData(fieldName, fileName, requestBody)
}