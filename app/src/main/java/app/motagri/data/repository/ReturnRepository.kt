package app.motagri.data.repository
import androidx.room.withTransaction
import app.motagri.data.local.Accounts
import app.motagri.data.local.AppDatabase
import app.motagri.data.local.daos.PosDao
import app.motagri.data.local.entities.*
import app.motagri.domain.ReturnItem
import java.time.Instant
import java.util.UUID

class ReturnRepository(private val dao: PosDao, private val db: AppDatabase) {
    suspend fun returnSale(storeId: String, originalInvoiceId: String,
                           items: List<ReturnItem>, reason: String?): Result<InvoiceEntity> =
        runCatching {
            db.withTransaction {
                val original = dao.getInvoice(originalInvoiceId) ?: error("الفاتورة غير موجودة")
                require(original.type == "sale") { "يجب أن تكون فاتورة بيع" }
                val origItems = dao.getInvoiceItems(originalInvoiceId)
                val now = Instant.now().toString()
                val retId = UUID.randomUUID().toString()
                val retItems = items.map { r ->
                    val orig = origItems.firstOrNull { it.productId == r.productId }
                        ?: error("المنتج غير موجود")
                    val already = dao.getReturnedQty(originalInvoiceId, r.productId)
                    require(r.quantity <= orig.quantity - already) { "الكمية كبيرة" }
                    InvoiceItemEntity(UUID.randomUUID().toString(), retId, r.productId,
                        orig.unitId, r.quantity, orig.unitPrice, 0.0,
                        r.quantity * orig.unitPrice, orig.costAtSale)
                }
                val retInvoice = InvoiceEntity(
                    id = retId, storeId = storeId,
                    invoiceNo = "RET-${System.currentTimeMillis()}", type = "sale_return",
                    customerId = original.customerId, supplierId = null,
                    warehouseId = original.warehouseId, originalInvoiceId = originalInvoiceId,
                    date = now, subtotal = retItems.sumOf { it.total }, discount = 0.0, tax = 0.0,
                    total = retItems.sumOf { it.total }, totalInBase = retItems.sumOf { it.total },
                    paid = retItems.sumOf { it.total }, remaining = 0.0, status = "posted",
                    notes = reason, createdBy = null, createdAt = now, updatedAt = now
                )
                dao.insertInvoice(retInvoice)
                dao.insertInvoiceItems(retItems)
                dao.insertStockMovements(retItems.map {
                    StockMovementEntity(UUID.randomUUID().toString(), storeId, it.productId,
                        original.warehouseId, "return_in", it.quantity, it.costAtSale,
                        "invoice", retId, now)
                })
                val entryId = UUID.randomUUID().toString()
                dao.insertJournalEntry(JournalEntryEntity(entryId, storeId,
                    "JE-${System.currentTimeMillis()}", now,
                    "مرتجع ${retInvoice.invoiceNo}", "invoice", retId, true, now))
                val lines = mutableListOf<JournalLineEntity>()
                val total = retItems.sumOf { it.total }
                val cost = retItems.sumOf { it.quantity * it.costAtSale }
                val debitAcc = if (original.customerId != null) Accounts.AR else Accounts.CASH
                lines += JournalLineEntity(UUID.randomUUID().toString(), storeId, entryId,
                    Accounts.SALES_RETURN, total, 0.0, "مرتجع مبيعات")
                lines += JournalLineEntity(UUID.randomUUID().toString(), storeId, entryId,
                    debitAcc, 0.0, total, "إرجاع للعميل")
                if (cost > 0) {
                    lines += JournalLineEntity(UUID.randomUUID().toString(), storeId, entryId,
                        Accounts.INVENTORY, cost, 0.0, "إرجاع مخزون")
                    lines += JournalLineEntity(UUID.randomUUID().toString(), storeId, entryId,
                        Accounts.COGS, 0.0, cost, "عكس تكلفة")
                }
                dao.insertJournalLines(lines)
                if (original.customerId != null && original.remaining > 0)
                    dao.updateCustomerBalance(original.customerId, -retInvoice.total)
                retInvoice
            }
        }
}