package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository

class AppViewModelFactory(
    private val authRepository: AuthRepository,
    private val hewanRepository: HewanRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(authRepository) as T
            }
            modelClass.isAssignableFrom(HewanViewModel::class.java) -> {
                HewanViewModel(hewanRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}