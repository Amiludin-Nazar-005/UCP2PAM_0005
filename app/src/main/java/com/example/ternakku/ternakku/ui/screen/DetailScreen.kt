package com.example.ternakku.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material.   icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.ui.component.ConfirmDialog
import com.example.ternakku.ui.component.StatusText
import com.example.ternakku.ui.component.formatRupiah
import com.example.ternakku.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(id: Int, vm: HewanViewModel, onBack: () -> Unit, onEdit: (Int) -> Unit) {
    val state by vm.detail.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var showDelete by remember { mutableStateOf(false) }

    LaunchedEffect(id) { vm.loadDetail(id) }
    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            vm.consumeMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali") }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            val h = state.hewan
            when {
                state.loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                state.error != null -> Column(
                    Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(state.error ?: "", color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { vm.loadDetail(id) }) { Text("Coba lagi") }
                }
                h != null -> Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(h.nama, style = MaterialTheme.typography.headlineSmall)
                            DetailRow("Jenis", h.jenis)
                            DetailRow("Tanggal lahir", h.tanggal_lahir ?: "-")
                            DetailRow("Harga", formatRupiah(h.harga))
                            Row {
                                Text("Status", Modifier.width(120.dp), style = MaterialTheme.typography.bodyMedium)
                                StatusText(h.status)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = { onEdit(h.id) }, modifier = Modifier.weight(1f)) { Text("Edit") }
                        OutlinedButton(
                            onClick = { showDelete = true },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) { Text("Hapus") }
                    }
                }
            }
        }
    }

    if (showDelete) {
        ConfirmDialog(
            title = "Hapus data?",
            text = "Data hewan ini akan dihapus permanen.",
            onConfirm = {
                showDelete = false
                vm.delete(id) { onBack() }
            },
            onDismiss = { showDelete = false }
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row {
        Text(label, Modifier.width(120.dp), style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
