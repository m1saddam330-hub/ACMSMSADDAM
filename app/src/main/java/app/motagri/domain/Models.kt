package app.motagri.domain
import app.motagri.data.local.entities.InvoiceEntity
import app.motagri.data.local.entities.ProductEntity

data class CartItem(
    val productId: String, val productName: String, val unitId: String,
    val quantity: Double, val unitPrice: Double, val discount: Double, val costPrice: Double
) { val total: Double get() = (quantity * unitPrice) - discount }

data class Cart(
    val storeId: String, val warehouseId: String,
    val items: MutableList<CartItem> = mutableListOf(),
    val globalDiscount: Double = 0.0
) {
    val subtotal: Double get() = items.sumOf { it.total }
    val total: Double get() = (subtotal - globalDiscount).coerceAtLeast(0.0)
    val costTotal: Double get() = items.sumOf { it.quantity * it.costPrice }
    fun addProduct(p: ProductEntity, qty: Double = 1.0) {
        val idx = items.indexOfFirst { it.productId == p.id }
        if (idx >= 0) items[idx] = items[idx].copy(quantity = items[idx].quantity + qty)
        else items.add(CartItem(p.id, p.name, p.baseUnitId ?: "", qty, p.salePrice, 0.0, p.costPrice))
    }
}

enum class PaymentMethod(val label: String) { CASH("نقدي"), CREDIT("آجل"), BANK("بنك"), CARD("بطاقة") }
data class PaymentInfo(val method: PaymentMethod, val paidAmount: Double, val customerId: String? = null)
sealed class SaleResult {
    data class Success(val invoice: InvoiceEntity) : SaleResult()
    data class Error(val message: String) : SaleResult()
}
data class ReturnItem(val productId: String, val quantity: Double)