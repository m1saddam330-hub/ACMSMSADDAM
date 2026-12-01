package app.motagri.ui.home
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(nav: NavController) {
    val items = listOf(
        Triple("بيع جديد", Icons.Default.ShoppingCart, "sale"),
        Triple("المنتجات", Icons.Default.Inventory, "products"),
        Triple("تسجيل الدخول", Icons.Default.Person, "login"))
    Scaffold(topBar = { TopAppBar(title = { Text("دفتر متجري") }) }) { p ->
        LazyVerticalGrid(columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(p)) {
            items(items) { (label, icon, route) ->
                Card(onClick = { nav.navigate(route) }, modifier = Modifier.aspectRatio(1f)) {
                    Column(Modifier.fillMaxSize().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center) {
                        Icon(icon, null, Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        Text(label, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}