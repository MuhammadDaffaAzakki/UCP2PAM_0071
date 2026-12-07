package com.example.ternakku.ui.screen.hewan

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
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

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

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
            hargaText = NumberFormat.getInstance(Locale.forLanguageTag("id-ID")).format(hewan.harga)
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
                    label = { Text("Nama Hewan (Minimal 4 karakter)") },
                    placeholder = { Text("Contoh: Sapi Limousin") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                var jenisExpanded by remember { mutableStateOf(false) }
                val jenisOptions = listOf("Sapi", "Kambing", "Domba", "Ayam")

                ExposedDropdownMenuBox(
                    expanded = jenisExpanded,
                    onExpandedChange = { jenisExpanded = !jenisExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = jenis,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Jenis Hewan") },
                        placeholder = { Text("Pilih jenis hewan") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = jenisExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = jenisExpanded,
                        onDismissRequest = { jenisExpanded = false }
                    ) {
                        jenisOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    jenis = option
                                    jenisExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = tanggalLahir,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tanggal Lahir") },
                    placeholder = { Text("Pilih tanggal lahir hewan") },
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Pilih Tanggal")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true }
                )

                if (showDatePicker) {
                    DatePickerDialog(
                        onDismissRequest = { showDatePicker = false },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    datePickerState.selectedDateMillis?.let { millis ->
                                        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                        tanggalLahir = formatter.format(Date(millis))
                                    }
                                    showDatePicker = false
                                }
                            ) { Text("OK") }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
                        }
                    ) {
                        DatePicker(state = datePickerState)
                    }
                }

                OutlinedTextField(
                    value = hargaText,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }
                        hargaText = if (digits.isNotEmpty()) {
                            val num = digits.toLongOrNull() ?: 0L
                            NumberFormat.getInstance(Locale.forLanguageTag("id-ID")).format(num)
                        } else {
                            ""
                        }
                    },
                    label = { Text("Harga (Rp) - Minimal Rp1.000") },
                    placeholder = { Text("Contoh: 25.000.000") },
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
