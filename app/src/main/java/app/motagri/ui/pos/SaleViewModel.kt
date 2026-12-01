package app.motagri.ui.pos
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.motagri.data.local.daos.PosDao
import app.motagri.data.local.entities.InvoiceEntity
import app.motagri.data.local.entities.ProductEntity
import app.motagri.data.repository.PosRepository
import app.motagri.data.repository.SettingsRepository
import app.motagri.domain.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SaleViewModel @Inject constructor(
    private val repo: PosRepository, private val dao: PosDao,
    private val settings: SettingsRepository
) : ViewModel() {
    private val _cart = MutableStateFlow(Cart(settings.storeId() ?: "", "default_wh"))
    val cart: StateFlow<Cart> = _cart.asStateFlow()
    private val _results = MutableStateFlow<List<ProductEntity>>(emptyList())
    val searchResults = _results.asStateFlow()
    private val _lastInvoice = MutableStateFlow<InvoiceEntity?>(null)
    val lastInvoice = _lastInvoice.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun search(q: String) = viewModelScope.launch {
        _results.value = if (q.isBlank()) emptyList() else dao.searchProducts("%$q%")
    }
    fun addProduct(p: ProductEntity, q: Double = 1.0) = _cart.update { c -> c.also { it.addProduct(p, q) } }
    fun addProductByBarcode(b: String) = viewModelScope.launch {
        dao.findByBarcode(b)?.let { addProduct(it) } ?: run { _error.value = "غير موجود" }
    }
    fun clearCart() { _cart.value = Cart(settings.storeId() ?: "", "default_wh") }
    fun confirmPayment(p: PaymentInfo, done: (Boolean) -> Unit) = viewModelScope.launch {
        when (val r = repo.processSale(_cart.value, p)) {
            is SaleResult.Success -> { _lastInvoice.value = r.invoice; clearCart(); done(true) }
            is SaleResult.Error -> { _error.value = r.message; done(false) }
        }
    }
}