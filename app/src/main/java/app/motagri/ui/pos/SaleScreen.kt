package app.motagri.ui.pos
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import app.motagri.ui.scanner.BarcodeScannerScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaleScreen(vm: SaleViewModel = hiltViewModel()) {
    val cart by vm.cart.collectAsState()
    val results by vm.searchResults.collectAsState()
    var query by remember { mutableStateOf("") }
    var showPay by remember { mutableStateOf(false) }
    var showScan by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { vm.search("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("نقطة البيع") },
            actions = { IconButton(onClick = { vm.clearCart() }) {
                Icon(Icons.Default.Delete, "مسح") } }) },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Row(Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("${cart.items.size} بند", style = MaterialTheme.typography.bodySmall)
                        Text("${cart.total} ر.س", style = MaterialTheme.typography.titleMedium)
                    }
                    Button(onClick = { showPay = true }, enabled = cart.items.isNotEmpty()) {
                        Icon(Icons.Default.ShoppingCart, null); Text(" الدفع")
                    }
                }
            }
        }
    ) { p ->
        Column(Modifier.padding(p).fillMaxSize()) {
            OutlinedTextField(query, { query = it; vm.search(it) },
                placeholder = { Text("ابحث أو امسح الباركود") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = { IconButton(onClick = { showScan = true }) {
                    Icon(Icons.Default.QrCodeScanner, null) } },
                modifier = Modifier.fillMaxWidth().padding(8.dp), singleLine = true)
            LazyVerticalGrid(columns = GridCells.Adaptive(120.dp),
                contentPadding = PaddingValues(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)) {
                items(results, key = { it.id }) { p ->
                    Card(onClick = { vm.addProduct(p) }, modifier = Modifier.aspectRatio(1f)) {
                        Column(Modifier.fillMaxSize().padding(8.dp),
                            Arrangement.SpaceBetween) {
                            Text(p.name, style = MaterialTheme.typography.bodyMedium,
                                maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text("${p.salePrice}", style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
    if (showPay) PaymentDialog(cart, onDismiss = { showPay = false }) { pay ->
        vm.confirmPayment(pay) { ok -> if (ok) showPay = false } }
    if (showScan) BarcodeScannerScreen(
        onResult = { vm.addProductByBarcode(it); showScan = false },
        onCancel = { showScan = false })
}