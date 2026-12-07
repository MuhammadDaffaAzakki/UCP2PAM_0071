package com.example.ternakku.data.repository

import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiService

class HewanRepository(private val apiService: ApiService) {

    suspend fun getAllHewan(): ApiResult<List<Hewan>> {
        return try {
            val response = apiService.getAllHewan()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                ApiResult.Success(body.data)
            } else {
                parseHttpError(response)
            }
        } catch (e: Exception) {
            ApiResult.Error("Gagal memuat katalog hewan: ${e.localizedMessage ?: "Koneksi terputus"}")
        }
    }

    suspend fun getHewanById(id: Int): ApiResult<Hewan> {
        return try {
            val response = apiService.getHewanById(id)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                ApiResult.Success(body.data)
            } else {
                parseHttpError(response)
            }
        } catch (e: Exception) {
            ApiResult.Error("Gagal memuat detail hewan: ${e.localizedMessage ?: "Koneksi terputus"}")
        }
    }

    suspend fun createHewan(request: HewanRequest): ApiResult<Hewan> {
        return try {
            val response = apiService.createHewan(request)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                ApiResult.Success(body.data)
            } else {
                parseHttpError(response)
            }
        } catch (e: Exception) {
            ApiResult.Error("Gagal menambahkan hewan: ${e.localizedMessage ?: "Koneksi terputus"}")
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): ApiResult<Hewan> {
        return try {
            val response = apiService.updateHewan(id, request)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                ApiResult.Success(body.data)
            } else {
                parseHttpError(response)
            }
        } catch (e: Exception) {
            ApiResult.Error("Gagal memperbarui data hewan: ${e.localizedMessage ?: "Koneksi terputus"}")
        }
    }

    suspend fun deleteHewan(id: Int): ApiResult<String> {
        return try {
            val response = apiService.deleteHewan(id)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                ApiResult.Success(body.message)
            } else {
                parseHttpError(response)
            }
        } catch (e: Exception) {
            ApiResult.Error("Gagal menghapus data hewan: ${e.localizedMessage ?: "Koneksi terputus"}")
        }
    }
}