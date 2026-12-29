package com.jurado.shopapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val username: String,
    val password: String,
)

data class RegisterRequest(
    val username:  String,
    val email:     String,
    val password:  String,
    @SerializedName("password2") val password2: String,
)

data class TokenRefreshRequest(
    val refresh: String,
)

data class LogoutRequest(
    val refresh: String,
)

data class AuthResponseDto(
    val access:   String,
    val refresh:  String,
    @SerializedName("user_id")  val userId:  Int,
    val username: String,
    val email:    String,
    @SerializedName("is_staff") val isStaff: Boolean,
)

data class TokenRefreshResponseDto(
    val access:  String,
    // ShopAPI SIEMPRE rota el refresh token: `RefreshTokenUseCase` invalida el
    // que enviaste (lo agrega a la blacklist) y devuelve uno nuevo. No es
    // opcional ni configurable — el token viejo deja de servir en cuanto lo
    // canjeas. Lo dejamos nullable solo por defensa ante un backend distinto.
    val refresh: String?,
)

/** Cuerpo del POST /api/auth/password-reset/ */
data class PasswordResetRequestDto(
    @SerializedName("email") val email: String,
)

/** Cuerpo del POST /api/auth/password-reset/confirm/ */
data class PasswordResetConfirmDto(
    @SerializedName("uid")           val uid:          String,
    @SerializedName("token")         val token:        String,
    @SerializedName("new_password")  val newPassword:  String,
    @SerializedName("new_password2") val newPassword2: String,
)

/**
 * Respuesta genérica { "detail": "..." }
 * Usada por ambos endpoints de recuperación de contraseña.
 */
data class MessageDto(
    @SerializedName("detail") val detail: String,
)