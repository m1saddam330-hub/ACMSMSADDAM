package app.motagri.ui.pos
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.motagri.domain.*

@Composable
fun PaymentDialog(cart: Cart, onDismiss: () -> Unit, onConfirm: (PaymentInfo) -> Unit) {
    var method by remember { mutableStateOf(PaymentMethod.CASH) }
    var paidText by remember { mutableStateOf(cart.total.toString()) }
    val paid = paidText.toDoubleOrNull() ?: 0.0
    val remaining = (cart.total - paid).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("الدفع") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Text("الإجمالي", style = MaterialTheme.typography.titleMedium)
                    Text("${cart.total} ر.س", color = MaterialTheme.colorScheme.primary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    PaymentMethod.values().forEach { m ->
                        FilterChip(selected = method == m, onClick = { method = m },
                            label = { Text(m.label) })
                    }
                }
                OutlinedTextField(paidText, { paidText = it }, label = { Text("المدفوع") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth())
                if (remaining > 0) Text("متبقٍ: $remaining",
                    color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(PaymentInfo(
                method = if (remaining > 0) PaymentMethod.CREDIT else method,
                paidAmount = paid, customerId = null)) },
                enabled = remaining == 0.0) { Text("تأكيد") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}