package com.example.ternakku.ui.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(value: Int): String {
    val f = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    f.maximumFractionDigits = 0
    return f.format(value)
}

@Composable
fun StatusText(status: String) {
    val color = if (status == "tersedia") Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
    Text(
        text = status.replaceFirstChar { it.uppercase() },
        color = color,
        style = MaterialTheme.typography.labelLarge
    )
}

@Composable
fun ConfirmDialog(title: String, text: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Ya") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
