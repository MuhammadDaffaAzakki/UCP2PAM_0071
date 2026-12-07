package com.example.ternakku.ui.screen.hewan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.ui.components.LoadingStateView
import com.example.ternakku.ui.components.TernakTopAppBar
import com.example.ternakku.ui.viewmodel.HewanActionUiState
import com.example.ternakku.ui.viewmodel.HewanDetailUiState
import com.example.ternakku.ui.viewmodel.HewanViewModel

@Composable
fun FormHewanScreen(
    hewanId: Int? = null,
    hewanViewModel: HewanViewModel,
    onNavigateBack: () -> Unit,
    onUnauthorized: () -> Unit
) {
    val isEditMode = hewanId != null
    val detailState by hewanViewModel.detailState.collectAsState()
    val actionState by hewanViewModel.actionState.collectAsState()

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var hargaText by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }
    var isFormInitialized by remember { mutableStateOf(!isEditMode) }

    LaunchedEffect(hewanId) {
        hewanViewModel.resetActionState()
        if (hewanId != null) {
            hewanViewModel.loadHewanById(hewanId)
        } else {
            hewanViewModel.resetDetailState()
        }
    }

    LaunchedEffect(detailState) {
        if (isEditMode && !isFormInitialized && detailState is HewanDetailUiState.Success) {
            val hewan = (detailState as HewanDetailUiState.Success).hewan
            nama = hewan.nama
            jenis = hewan.jenis
            tanggalLahir = hewan.tanggalLahir
            hargaText = hewan.harga.toString()
            status = hewan.status
            isFormInitialized = true
        }
    }

    LaunchedEffect(actionState) {
        val actionErr = actionState as? HewanActionUiState.Error
        if (actionErr?.isUnauthorized == true) {
            onUnauthorized()
        }
        if (actionState is HewanActionUiState.Success) {
            hewanViewModel.resetActionState()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TernakTopAppBar(
                title = if (isEditMode) "Edit Data Hewan" else "Tambah Data Hewan",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        if (isEditMode && !isFormInitialized && detailState is HewanDetailUiState.Loading) {
            LoadingStateView(message = "Memuat data hewan...")
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (actionState is HewanActionUiState.Error) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = (actionState as HewanActionUiState.Error).message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Hewan") },
                    placeholder = { Text("Contoh: Sapi Limousin") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = jenis,
                    onValueChange = { jenis = it },
                    label = { Text("Jenis Hewan") },
                    placeholder = { Text("Contoh: Sapi / Kambing / Domba") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tanggalLahir,
                    onValueChange = { tanggalLahir = it },
                    label = { Text("Tanggal Lahir (YYYY-MM-DD)") },
                    placeholder = { Text("Contoh: 2024-05-20") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = hargaText,
                    onValueChange = { hargaText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Harga (Rp)") },
                    placeholder = { Text("Contoh: 25000000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Status Ketersediaan",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf("tersedia", "terjual").forEach { option ->
                            FilterChip(
                                selected = status.equals(option, ignoreCase = true),
                                onClick = { status = option },
                                label = { Text(option.replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (hewanId != null) {
                            hewanViewModel.updateHewan(
                                id = hewanId,
                                nama = nama,
                                jenis = jenis,
                                tanggalLahir = tanggalLahir,
                                hargaText = hargaText,
                                status = status
                            )
                        } else {
                            hewanViewModel.createHewan(
                                nama = nama,
                                jenis = jenis,
                                tanggalLahir = tanggalLahir,
                                hargaText = hargaText,
                                status = status
                            )
                        }
                    },
                    enabled = actionState !is HewanActionUiState.Loading,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (actionState is HewanActionUiState.Loading) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Text(
                            text = if (isEditMode) "Simpan Perubahan" else "Tambah Hewan",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}