package com.example.atelier.modeldata

import kotlinx.serialization.Serializable

// Format response sukses dari backend: { success, message, data }
@Serializable
data class ResponseApi<T>(
    val success: Boolean = true,
    val message: String = "",
    val data: T? = null
)

// Format response error dari backend: { success: false, message, errors: [{ path, msg }] }
@Serializable
data class ResponseError(
    val success: Boolean = false,
    val message: String? = null,
    val errors: List<DetailError> = emptyList()
)

// Detail satu kesalahan validasi: nama field (path) dan pesannya (msg)
@Serializable
data class DetailError(
    val path: String? = null,
    val msg: String = ""
)
