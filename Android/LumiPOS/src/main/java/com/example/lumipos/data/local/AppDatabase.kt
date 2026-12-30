package com.example.lumipos.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.lumipos.data.local.dao.*
import com.example.lumipos.data.local.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

@Database(
    entities = [
        Product::class,
        Category::class,
        Customer::class,
        Supplier::class,
        Sale::class,
        SaleItem::class,
        Shift::class,
        Order::class,
        OrderItem::class,
        Purchase::class,
        PurchaseItem::class,
        StockMovement::class,
        ArPayment::class,
        AuditLog::class,
        Setting::class,
        ShopInfo::class,
        ReceiptCustomization::class,
        Expense::class,
        HeldCart::class,
        SalePayment::class,
        Return::class,
        ReturnItem::class,
        Promotion::class,
        ProductBundleItem::class,
        StockTake::class,
        StockTakeItem::class,
        StockTransfer::class,
        StockTransferItem::class,
        LoyaltyTransaction::class,
        SafeDrop::class,
        SyncOutbox::class
    ],
    version = 14,
    exportSchema = false
)
@TypeConverters(StringListConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun categoryDao(): CategoryDao
    abstract fun customerDao(): CustomerDao
    abstract fun supplierDao(): SupplierDao
    abstract fun saleDao(): SaleDao
    abstract fun saleItemDao(): SaleItemDao
    abstract fun shiftDao(): ShiftDao
    abstract fun orderDao(): OrderDao
    abstract fun orderItemDao(): OrderItemDao
    abstract fun purchaseDao(): PurchaseDao
    abstract fun purchaseItemDao(): PurchaseItemDao
    abstract fun stockMovementDao(): StockMovementDao
    abstract fun arPaymentDao(): ArPaymentDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun settingDao(): SettingDao
    abstract fun shopInfoDao(): ShopInfoDao
    abstract fun receiptCustomizationDao(): ReceiptCustomizationDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun heldCartDao(): HeldCartDao
    abstract fun salePaymentDao(): SalePaymentDao
    abstract fun returnDao(): ReturnDao
    abstract fun returnItemDao(): ReturnItemDao
    abstract fun promotionDao(): PromotionDao
    abstract fun productBundleDao(): ProductBundleDao
    abstract fun stockTakeDao(): StockTakeDao
    abstract fun stockTakeItemDao(): StockTakeItemDao
    abstract fun stockTransferDao(): StockTransferDao
    abstract fun stockTransferItemDao(): StockTransferItemDao
    abstract fun loyaltyTransactionDao(): LoyaltyTransactionDao
    abstract fun safeDropDao(): SafeDropDao
    abstract fun syncOutboxDao(): SyncOutboxDao

    companion object {
        const val DB_NAME = "lumipos_database"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                // SQLCipher: load the native core, convert any pre-encryption database, then open
                // Room through the encrypted factory.
                System.loadLibrary("sqlcipher")
                com.example.lumipos.util.DatabaseEncryption.migrateIfNeeded(context.applicationContext)
                val passphrase = com.example.lumipos.util.DatabaseEncryption
                    .getOrCreatePassphrase(context.applicationContext)
                val factory = net.zetetic.database.sqlcipher.SupportOpenHelperFactory(
                    passphrase.toByteArray(Charsets.UTF_8)
                )
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DB_NAME
                )
                    .addMigrations(*ALL_MIGRATIONS)
                    .addCallback(DatabaseCallback())
                    .openHelperFactory(factory)
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateDefaultData(database)
                    }
                }
            }

            suspend fun populateDefaultData(database: AppDatabase) {
                database.shopInfoDao().insertOrUpdate(ShopInfo())
                database.receiptCustomizationDao().insertOrUpdate(ReceiptCustomization())
            }
        }
    }
}
