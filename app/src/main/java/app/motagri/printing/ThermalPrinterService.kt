package app.motagri.printing
data class PrinterInfo(val type: String, val address: String)
data class ReceiptItem(val name: String, val qty: Double, val price: Double, val total: Double)
data class ReceiptData(
    val storeName: String, val storePhone: String, val invoiceNo: String,
    val date: String, val cashier: String, val customerName: String?,
    val items: List<ReceiptItem>, val subtotal: Double, val discount: Double,
    val total: Double, val paid: Double, val remaining: Double
)

class ThermalPrinterService {
    fun buildReceipt(r: ReceiptData): String = buildString {
        appendLine("[C]<b><font size='big'>${r.storeName}</font></b>")
        appendLine("[L]فاتورة: ${r.invoiceNo}")
        appendLine("[L]التاريخ: ${r.date}")
        r.items.forEach {
            appendLine("[L]${it.name}")
            appendLine("[L]${it.qty} × ${it.price} = ${it.total}")
        }
        appendLine("[R]الإجمالي: ${r.total}")
        appendLine("[C]شكراً لتعاملكم معنا")
    }
}