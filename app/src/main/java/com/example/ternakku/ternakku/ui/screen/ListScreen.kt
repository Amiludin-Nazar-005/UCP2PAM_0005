package com.example.ternakku.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.component.StatusText
import com.example.ternakku.ui.component.formatRupiah
import com.example.ternakku.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    vm: HewanViewModel,
    onAdd: () -> Unit,
    onDetail: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val state by vm.list.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { vm.loadList() }
    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            vm.consumeMessage()
        }
    }

    // SEARCH dilakukan di sisi aplikasi (backend tidak menyediakan endpoint search)
    val filtered = remember(state.items, state.query) {
        val q = state.query.trim()
        if (q.isEmpty()) state.items
        else state.items.filter {
            it.nama.contains(q, true) || it.jenis.contains(q, true) || it.status.contains(q, true)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Katalog TernakKU") },
                actions = {
                    IconButton(onClick = { vm.loadList() }) { Icon(Icons.Default.Refresh, "Refresh") }
                    TextButton(onClick = onLogout) { Text("Logout") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, "Tambah hewan") }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = state.query,
                onValueChange = vm::onQueryChange,
                placeholder = { Text("Cari nama / jenis / status") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { vm.onQueryChange("") }) { Icon(Icons.Default.Close, "Hapus") }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )

            if (state.loading && state.items.isNotEmpty()) LinearProgressIndicator(Modifier.fillMaxWidth())

            when {
                state.loading && state.items.isEmpty() -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.error != null && state.items.isEmpty() -> Column(
                    Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(state.error ?: "", color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { vm.loadList() }) { Text("Coba lagi") }
                }
                filtered.isEmpty() -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Text(if (state.query.isBlank()) "Belum ada data hewan" else "Tidak ada hasil untuk \"${state.query}\"")
                }
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { h -> HewanCard(h) { onDetail(h.id) } }
                }
            }
        }
    }
}

@Composable
private fun HewanCard(h: Hewan, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(h.nama, style = MaterialTheme.typography.titleMedium)
                StatusText(h.status)
            }
            Text(h.jenis, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(4.dp))
            Text(formatRupiah(h.harga), style = MaterialTheme.typography.titleSmall)
        }
    }
}
