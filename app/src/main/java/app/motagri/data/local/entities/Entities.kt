package app.motagri.data.local.entities
import androidx.room.*

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String, val storeId: String, val name: String,
    val barcode: String?, val categoryId: String?, val baseUnitId: String?,
    val costPrice: Double, val salePrice: Double,
    val wholesalePrice: Double = 0.0, val minStock: Double = 0.0,
    val isWeighted: Boolean = false, val isActive: Boolean = true, val notes: String?,
    val createdAt: String, val updatedAt: String, val deletedAt: String? = null
)

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey val id: String, val storeId: String, val invoiceNo: String,
    val type: String, val customerId: String?, val supplierId: String?,
    val warehouseId: String, val originalInvoiceId: String? = null,
    val currencyCode: String = "SAR", val exchangeRate: Double = 1.0,
    val date: String, val subtotal: Double, val discount: Double, val tax: Double,
    val total: Double, val totalInBase: Double = 0.0,
    val paid: Double, val remaining: Double, val status: String = "posted",
    val notes: String?, val createdBy: String?,
    val createdAt: String, val updatedAt: String, val deletedAt: String? = null
)

@Entity(tableName = "invoice_items",
    foreignKeys = [ForeignKey(InvoiceEntity::class, ["id"], ["invoiceId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("invoiceId"), Index("productId")])
data class InvoiceItemEntity(
    @PrimaryKey val id: String, val invoiceId: String, val productId: String,
    val unitId: String?, val quantity: Double, val unitPrice: Double,
    val discount: Double, val total: Double, val costAtSale: Double
)

@Entity(tableName = "stock_movements", indices = [Index("productId","warehouseId"), Index("referenceType","referenceId")])
data class StockMovementEntity(
    @PrimaryKey val id: String, val storeId: String,
    val productId: String, val warehouseId: String, val movementType: String,
    val quantity: Double, val unitCost: Double,
    val referenceType: String?, val referenceId: String?, val createdAt: String
)

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey val id: String, val storeId: String, val entryNo: String,
    val date: String, val description: String,
    val referenceType: String?, val referenceId: String?,
    val isPosted: Boolean = true, val createdAt: String
)

@Entity(tableName = "journal_lines", indices = [Index("entryId"), Index("accountId")])
data class JournalLineEntity(
    @PrimaryKey val id: String, val storeId: String, val entryId: String,
    val accountId: String, val debit: Double, val credit: Double, val description: String?
)

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey val id: String, val storeId: String, val name: String,
    val phone: String?, val address: String?,
    val openingBalance: Double = 0.0, val balance: Double = 0.0,
    val notes: String?, val createdAt: String, val updatedAt: String,
    val deletedAt: String? = null
)

@Entity(tableName = "suppliers")
data class SupplierEntity(
    @PrimaryKey val id: String, val storeId: String, val name: String,
    val phone: String?, val address: String?,
    val openingBalance: Double = 0.0, val balance: Double = 0.0,
    val notes: String?, val createdAt: String, val updatedAt: String,
    val deletedAt: String? = null
)

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey val id: String, val entityType: String, val entityId: String,
    val operation: String, val payload: String, val createdAt: String,
    val retryCount: Int = 0, val lastError: String? = null
)