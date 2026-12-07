package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String,
    val harga: Long,
    val status: String,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String,
    val harga: Long,
    val status: String
)

data class HewanListResponse(
    val success: Boolean,
    val message: String,
    val data: List<Hewan> = emptyList()
)

data class HewanSingleResponse(
    val success: Boolean,
    val message: String,
    val data: Hewan? = null
)

data class DeleteHewanResponse(
    val success: Boolean,
    val message: String
)