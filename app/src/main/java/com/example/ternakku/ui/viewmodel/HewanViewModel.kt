package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.ApiResult
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HewanListUiState {
    data object Loading : HewanListUiState
    data class Success(val hewanList: List<Hewan>) : HewanListUiState
    data class Error(val message: String, val isUnauthorized: Boolean = false) : HewanListUiState
}

sealed interface HewanDetailUiState {
    data object Idle : HewanDetailUiState
    data object Loading : HewanDetailUiState
    data class Success(val hewan: Hewan) : HewanDetailUiState
    data class Error(val message: String, val isUnauthorized: Boolean = false) : HewanDetailUiState
}

sealed interface HewanActionUiState {
    data object Idle : HewanActionUiState
    data object Loading : HewanActionUiState
    data class Success(val message: String) : HewanActionUiState
    data class Error(val message: String, val isUnauthorized: Boolean = false) : HewanActionUiState
}

class HewanViewModel(private val repository: HewanRepository) : ViewModel() {

    private val _listState = MutableStateFlow<HewanListUiState>(HewanListUiState.Loading)
    val listState: StateFlow<HewanListUiState> = _listState.asStateFlow()

    private val _detailState = MutableStateFlow<HewanDetailUiState>(HewanDetailUiState.Idle)
    val detailState: StateFlow<HewanDetailUiState> = _detailState.asStateFlow()

    private val _actionState = MutableStateFlow<HewanActionUiState>(HewanActionUiState.Idle)
    val actionState: StateFlow<HewanActionUiState> = _actionState.asStateFlow()

    fun loadAllHewan() {
        viewModelScope.launch {
            _listState.value = HewanListUiState.Loading
            when (val result = repository.getAllHewan()) {
                is ApiResult.Success -> {
                    _listState.value = HewanListUiState.Success(result.data)
                }
                is ApiResult.Error -> {
                    val unauthorized = result.code == 401 || result.code == 403
                    _listState.value = HewanListUiState.Error(result.message, unauthorized)
                }
            }
        }
    }

    fun loadHewanById(id: Int) {
        viewModelScope.launch {
            _detailState.value = HewanDetailUiState.Loading
            when (val result = repository.getHewanById(id)) {
                is ApiResult.Success -> {
                    _detailState.value = HewanDetailUiState.Success(result.data)
                }
                is ApiResult.Error -> {
                    val unauthorized = result.code == 401 || result.code == 403
                    _detailState.value = HewanDetailUiState.Error(result.message, unauthorized)
                }
            }
        }
    }

    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val rawHarga = hargaText.filter { it.isDigit() }.toLongOrNull()
        if (nama.isBlank()) {
            _actionState.value = HewanActionUiState.Error("Nama hewan tidak boleh kosong.")
            return
        }
        if (nama.trim().length < 4) {
            _actionState.value = HewanActionUiState.Error("Nama hewan minimal 4 karakter.")
            return
        }
        if (jenis.isBlank()) {
            _actionState.value = HewanActionUiState.Error("Jenis hewan tidak boleh kosong.")
            return
        }
        if (tanggalLahir.isBlank()) {
            _actionState.value = HewanActionUiState.Error("Tanggal lahir wajib dipilih.")
            return
        }
        if (rawHarga == null || rawHarga < 1000) {
            _actionState.value = HewanActionUiState.Error("Harga minimal adalah Rp1.000.")
            return
        }

        viewModelScope.launch {
            _actionState.value = HewanActionUiState.Loading
            val request = HewanRequest(
                nama = nama.trim(),
                jenis = jenis.trim(),
                tanggalLahir = tanggalLahir.trim(),
                harga = rawHarga,
                status = status.trim()
            )
            when (val result = repository.createHewan(request)) {
                is ApiResult.Success -> {
                    _actionState.value = HewanActionUiState.Success("Data ternak berhasil ditambahkan!")
                    loadAllHewan()
                }
                is ApiResult.Error -> {
                    val unauthorized = result.code == 401 || result.code == 403
                    _actionState.value = HewanActionUiState.Error(result.message, unauthorized)
                }
            }
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val rawHarga = hargaText.filter { it.isDigit() }.toLongOrNull()
        if (nama.isBlank()) {
            _actionState.value = HewanActionUiState.Error("Nama hewan tidak boleh kosong.")
            return
        }
        if (nama.trim().length < 4) {
            _actionState.value = HewanActionUiState.Error("Nama hewan minimal 4 karakter.")
            return
        }
        if (jenis.isBlank()) {
            _actionState.value = HewanActionUiState.Error("Jenis hewan tidak boleh kosong.")
            return
        }
        if (tanggalLahir.isBlank()) {
            _actionState.value = HewanActionUiState.Error("Tanggal lahir wajib dipilih.")
            return
        }
        if (rawHarga == null || rawHarga < 1000) {
            _actionState.value = HewanActionUiState.Error("Harga minimal adalah Rp1.000.")
            return
        }

        viewModelScope.launch {
            _actionState.value = HewanActionUiState.Loading
            val request = HewanRequest(
                nama = nama.trim(),
                jenis = jenis.trim(),
                tanggalLahir = tanggalLahir.trim(),
                harga = rawHarga,
                status = status.trim()
            )
            when (val result = repository.updateHewan(id, request)) {
                is ApiResult.Success -> {
                    _actionState.value = HewanActionUiState.Success("Data ternak berhasil diperbarui!")
                    loadAllHewan()
                }
                is ApiResult.Error -> {
                    val unauthorized = result.code == 401 || result.code == 403
                    _actionState.value = HewanActionUiState.Error(result.message, unauthorized)
                }
            }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _actionState.value = HewanActionUiState.Loading
            when (val result = repository.deleteHewan(id)) {
                is ApiResult.Success -> {
                    _actionState.value = HewanActionUiState.Success(result.data)
                    loadAllHewan()
                }
                is ApiResult.Error -> {
                    val unauthorized = result.code == 401 || result.code == 403
                    _actionState.value = HewanActionUiState.Error(result.message, unauthorized)
                }
            }
        }
    }

    fun resetActionState() {
        _actionState.value = HewanActionUiState.Idle
    }

    fun resetDetailState() {
        _detailState.value = HewanDetailUiState.Idle
    }
}