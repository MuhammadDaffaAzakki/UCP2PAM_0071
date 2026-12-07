package com.example.ternakku.data.repository

import com.example.ternakku.data.model.ErrorResponse
import com.google.gson.Gson
import retrofit2.Response

sealed class ApiResult<out T> {
    data class Success<out T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
}

fun <T> parseHttpError(response: Response<T>): ApiResult.Error {
    val errorMessage = try {
        val rawError = response.errorBody()?.string()
        if (!rawError.isNullOrBlank()) {
            Gson().fromJson(rawError, ErrorResponse::class.java)?.message
        } else {
            null
        }
    } catch (e: Exception) {
        null
    }

    val fallbackMessage = when (response.code()) {
        400 -> "Data yang dikirim tidak valid."
        401 -> "Sesi berakhir atau tidak terautentikasi. Silakan login kembali."
        403 -> "Akses ditolak. Anda tidak memiliki otorisasi."
        404 -> "Data tidak ditemukan."
        else -> "Terjadi kesalahan server (${response.code()})."
    }

    return ApiResult.Error(
        message = errorMessage ?: fallbackMessage,
        code = response.code()
    )
}