package com.jurado.shopapp.domain.repository


import com.jurado.shopapp.domain.model.User
import com.jurado.shopapp.domain.model.UserPayload
import android.net.Uri
import com.jurado.shopapp.domain.model.NotificationResult

interface UserRepository {
    suspend fun getUsers(
        search:   String?  = null,
        isStaff:  Boolean? = null,
        isActive: Boolean? = null,
        page:     Int?     = null,
    ): Result<Pair<List<User>, Int>>
    suspend fun getUser(id: Int): Result<User>
    suspend fun createUser(payload: UserPayload): Result<User>
    suspend fun updateUser(id: Int, payload: UserPayload): Result<User>
    suspend fun deleteUser(id: Int): Result<Unit>
    suspend fun toggleActive(id: Int): Result<Boolean>
    suspend fun getStats(): Result<Map<String, Int>>
    suspend fun getProfile(): Result<User>
    suspend fun uploadAvatar(uri: Uri): Result<String>
    // ── Notificaciones de staff ───────────────────────────────────────────────
    suspend fun sendNotification(
        subject: String,
        message: String,
        userId:  Int? = null,
    ): Result<NotificationResult>
}