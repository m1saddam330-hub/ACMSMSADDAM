package app.motagri.data.repository
import androidx.room.withTransaction
import app.motagri.data.local.Accounts
import app.motagri.data.local.AppDatabase
import app.motagri.data.local.daos.PosDao
import app.motagri.data.local.entities.*
import app.motagri.domain.*
import java.time.Instant
import java.util.UUID

class PosRepository(private val dao: PosDao, private val db: AppDatabase) {
    suspend fun processSale(cart: Cart, payment: PaymentInfo): SaleResult = try {
        db.withTransaction {
            if (cart.items.isEmpty()) return@withTransaction SaleResult.Error("السلة فارغة")
            val remaining = cart.total - payment.paidAmount
            if (remaining > 0 && payment.customerId == null)
                return@withTransaction SaleResult.Error("البيع الآجل يتطلب عميلاً")
            val now = Instant.now().toString()
            val invId = UUID.randomUUID().toString()
            val invoice = InvoiceEntity(
                id = invId, storeId = cart.storeId,
                invoiceNo = "S-${System.currentTimeMillis()}", type = "sale",
                customerId = payment.customerId, supplierId = null,
                warehouseId = cart.warehouseId, date = now,
                subtotal = cart.subtotal, discount = cart.globalDiscount, tax = 0.0,
                total = cart.total, totalInBase = cart.total,
                paid = payment.paidAmount, remaining = remaining,
                status = "posted", notes = null, createdBy = null,
                createdAt = now, updatedAt = now
            )
            dao.insertInvoice(invoice)
            dao.insertInvoiceItems(cart.items.map {
                InvoiceItemEntity(UUID.randomUUID().toString(), invId, it.productId,
                    it.unitId, it.quantity, it.unitPrice, it.discount, it.total, it.costPrice)
            })
            dao.insertStockMovements(cart.items.map {
                StockMovementEntity(UUID.randomUUID().toString(), cart.storeId, it.productId,
                    cart.warehouseId, "sale", -it.quantity, it.costPrice,
                    "invoice", invId, now)
            })
            val entryId = UUID.randomUUID().toString()
            dao.insertJournalEntry(JournalEntryEntity(
                entryId, cart.storeId, "JE-${System.currentTimeMillis()}",
                now, "بيع ${invoice.invoiceNo}", "invoice", invId, true, now))
            val lines = mutableListOf<JournalLineEntity>()
            val debitAcc = if (remaining > 0) Accounts.AR else Accounts.CASH
            lines += jl(entryId, cart.storeId, debitAcc, invoice.total, 0.0, "قيمة الفاتورة")
            lines += jl(entryId, cart.storeId, Accounts.SALES, 0.0, invoice.subtotal, "إيراد")
            val cost = cart.costTotal
            if (cost > 0) {
                lines += jl(entryId, cart.storeId, Accounts.COGS, cost, 0.0, "تكلفة")
                lines += jl(entryId, cart.storeId, Accounts.INVENTORY, 0.0, cost, "مخزون")
            }
            require(kotlin.math.abs(lines.sumOf { it.debit } - lines.sumOf { it.credit }) < 0.01)
            dao.insertJournalLines(lines)
            payment.customerId?.takeIf { remaining > 0 }?.let { dao.updateCustomerBalance(it, remaining) }
            SaleResult.Success(invoice)
        }
    } catch (e: Exception) { SaleResult.Error(e.message ?: "خطأ") }

    private fun jl(e: String, s: String, a: String, d: Double, c: Double, desc: String) =
        JournalLineEntity(UUID.randomUUID().toString(), s, e, a, d, c, desc)
}