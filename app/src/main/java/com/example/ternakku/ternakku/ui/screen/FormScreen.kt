package com.example.ternakku.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.viewmodel.HewanViewModel

/** id == null -> mode Tambah, id != null -> mode Edit */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(id: Int?, vm: HewanViewModel, onBack: () -> Unit, onSaved: () -> Unit) {
    val form by vm.form.collectAsStateWithLifecycle()

    LaunchedEffect(id) { vm.prepareForm(id) }
    LaunchedEffect(form.saved) {
        if (form.saved) {
            vm.resetForm()
            onSaved()
        }
    }

    // key = id hewan yang dimuat, agar field terisi ulang setelah data edit selesai diambil
    val key = form.hewan?.id
    var nama by rememberSaveable(key) { mutableStateOf(form.hewan?.nama ?: "") }
    var jenis by rememberSaveable(key) { mutableStateOf(form.hewan?.jenis ?: "") }
    var tanggal by rememberSaveable(key) { mutableStateOf(form.hewan?.tanggal_lahir ?: "") }
    var harga by rememberSaveable(key) { mutableStateOf(form.hewan?.harga?.toString() ?: "") }
    var status by rememberSaveable(key) { mutableStateOf(form.hewan?.status ?: "tersedia") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (id == null) "Tambah Hewan" else "Edit Hewan") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali") }
                }
            )
        }
    ) { padding ->
        if (form.loading) {
            Box(Modifier.padding(padding).fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        } else {
            Column(
                Modifier.padding(padding).padding(16.dp).fillMaxSize().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = nama, onValueChange = { nama = it },
                    label = { Text("Nama hewan") }, singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = jenis, onValueChange = { jenis = it },
                    label = { Text("Jenis (mis. Sapi, Domba)") }, singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tanggal, onValueChange = { tanggal = it },
                    label = { Text("Tanggal lahir (YYYY-MM-DD, opsional)") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = harga, onValueChange = { v -> harga = v.filter { it.isDigit() } },
                    label = { Text("Harga (Rp)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Status", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = status == "tersedia", onClick = { status = "tersedia" },
                        label = { Text("Tersedia") }
                    )
                    FilterChip(
                        selected = status == "terjual", onClick = { status = "terjual" },
                        label = { Text("Terjual") }
                    )
                }

                form.error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    onClick = { vm.save(id, nama, jenis, tanggal, harga, status) },
                    enabled = !form.saving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (form.saving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    else Text("Simpan")
                }
            }
        }
    }
}
