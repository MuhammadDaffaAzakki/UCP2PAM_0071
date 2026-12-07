package com.example.ternakku.data.repository

import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.RegisterResponse
import com.example.ternakku.data.remote.ApiService

class AuthRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {

    suspend fun register(
        username: String,
        email: String,
        password: String
    ): ApiResult<RegisterResponse> {
        return try {
            val response = apiService.register(RegisterRequest(username, email, password))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                ApiResult.Success(body)
            } else {
                parseHttpError(response)
            }
        } catch (e: Exception) {
            ApiResult.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi backend"}")
        }
    }

    suspend fun login(
        email: String,
        password: String
    ): ApiResult<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                sessionManager.saveSession(
                    token = body.token,
                    userId = body.user.id,
                    username = body.user.username
                )
                ApiResult.Success(body)
            } else {
                parseHttpError(response)
            }
        } catch (e: Exception) {
            ApiResult.Error("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi backend"}")
        }
    }

    fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

    fun getUsername(): String = sessionManager.getUsername() ?: "Pengguna"

    fun logout() {
        sessionManager.clearSession()
    }
}