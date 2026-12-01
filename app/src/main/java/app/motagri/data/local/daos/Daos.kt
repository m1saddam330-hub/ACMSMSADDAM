package app.motagri.data.local.daos
import androidx.room.*
import app.motagri.data.local.entities.*

@Dao
interface PosDao {
    @Query("SELECT * FROM products WHERE isActive = 1 AND deletedAt IS NULL AND (name LIKE :q OR barcode = :q) LIMIT 50")
    suspend fun searchProducts(q: String): List<ProductEntity>

    @Query("SELECT * FROM products WHERE barcode = :barcode AND deletedAt IS NULL LIMIT 1")
    suspend fun findByBarcode(barcode: String): ProductEntity?

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProduct(id: String): ProductEntity?

    @Query("SELECT COALESCE(SUM(quantity),0) FROM stock_movements WHERE productId=:productId AND warehouseId=:warehouseId")
    suspend fun getStock(productId: String, warehouseId: String): Double

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun getCustomer(id: String): CustomerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertInvoice(i: InvoiceEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertInvoiceItems(i: List<InvoiceItemEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertStockMovements(m: List<StockMovementEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertJournalEntry(e: JournalEntryEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertJournalLines(l: List<JournalLineEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertProduct(p: ProductEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertSyncQueue(s: SyncQueueEntity)

    @Query("UPDATE customers SET balance = balance + :amount WHERE id = :customerId")
    suspend fun updateCustomerBalance(customerId: String, amount: Double)

    @Query("SELECT * FROM invoice_items WHERE invoiceId = :invoiceId")
    suspend fun getInvoiceItems(invoiceId: String): List<InvoiceItemEntity>

    @Query("SELECT * FROM invoices WHERE id = :id")
    suspend fun getInvoice(id: String): InvoiceEntity?

    @Query("SELECT * FROM journal_entries ORDER BY createdAt DESC LIMIT 1")
    suspend fun lastJournalEntry(): JournalEntryEntity?

    @Query("SELECT * FROM journal_lines WHERE entryId = :entryId")
    suspend fun linesForEntry(entryId: String): List<JournalLineEntity>

    @Query("SELECT COALESCE(SUM(quantity),0) FROM invoice_items ii INNER JOIN invoices i ON i.id=ii.invoiceId WHERE i.type='sale_return' AND i.originalInvoiceId=:originalId AND ii.productId=:productId")
    suspend fun getReturnedQty(originalId: String, productId: String): Double
}

@Dao
interface SyncQueueDao {
    @Query("SELECT * FROM sync_queue ORDER BY createdAt ASC LIMIT :limit")
    suspend fun pending(limit: Int): List<SyncQueueEntity>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(entry: SyncQueueEntity)
    @Query("DELETE FROM sync_queue WHERE id = :id") suspend fun delete(id: String)
    @Query("UPDATE sync_queue SET lastError=:error, retryCount=retryCount+1 WHERE id=:id")
    suspend fun markError(id: String, error: String)
}