package com.jurado.shopapp.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.jurado.shopapp.domain.model.User
import com.jurado.shopapp.domain.model.UserPayload

data class UserDto(
    val id: Int,
    val username: String,
    val email: String,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    @SerializedName("is_staff") val isStaff: Boolean,
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("date_joined") val dateJoined: String,
    @SerializedName("num_orders") val numOrders: Int,
    @SerializedName("avatar_url")
    val avatarUrl:  String? = null,
)

data class UserRequestDto(
    val username: String,
    val email: String,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    @SerializedName("is_staff") val isStaff: Boolean,
    @SerializedName("is_active") val isActive: Boolean,
    val password: String? = null,
)

data class ToggleActiveResponseDto(
    val id: Int,
    @SerializedName("is_active") val isActive: Boolean,
    val detail: String?,
)

data class UserStatsDto(
    val total: Int,
    val active: Int,
    val staff: Int,
)

/** Cuerpo del POST /api/emails/send/ */
data class SendNotificationDto(
    @SerializedName("subject") val subject: String,
    @SerializedName("message") val message: String,
    @SerializedName("user_id") val userId:  Int? = null,  // null → envío masivo
)

/**
 * Respuesta { "detail": "Correo enviado a N usuario(s).", "sent": N, "failed": M }
 */
data class NotificationResultDto(
    @SerializedName("detail") val detail: String,
    @SerializedName("sent")   val sent:   Int,
    @SerializedName("failed") val failed: Int,
)

fun UserDto.toDomain() = User(
    id = id,
    username = username,
    email = email,
    firstName = firstName,
    lastName = lastName,
    isStaff = isStaff,
    isActive = isActive,
    dateJoined = dateJoined,
    numOrders = numOrders,
)

fun UserPayload.toRequest() = UserRequestDto(
    username = username,
    email = email,
    firstName = firstName,
    lastName = lastName,
    isStaff = isStaff,
    isActive = isActive,
    password = password,
)
