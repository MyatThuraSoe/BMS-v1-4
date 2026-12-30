package com.example.lumipos.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS held_carts (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "customerId INTEGER, " +
                "customerName TEXT NOT NULL, " +
                "heldAt INTEGER NOT NULL, " +
                "cartJson TEXT NOT NULL)"
        )
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS sale_payments (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "saleId INTEGER NOT NULL, " +
                "method TEXT NOT NULL, " +
                "amount REAL NOT NULL, " +
                "createdAt INTEGER NOT NULL, " +
                "FOREIGN KEY(saleId) REFERENCES sales(id) ON DELETE CASCADE)"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS index_sale_payments_saleId ON sale_payments(saleId)")
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS returns (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "returnNumber TEXT NOT NULL, " +
                "saleId INTEGER NOT NULL, " +
                "invoiceNumber TEXT NOT NULL, " +
                "customerId INTEGER, " +
                "customerName TEXT NOT NULL, " +
                "reason TEXT NOT NULL, " +
                "refundMethod TEXT NOT NULL, " +
                "totalRefund REAL NOT NULL, " +
                "createdAt INTEGER NOT NULL, " +
                "shiftId INTEGER, " +
                "FOREIGN KEY(saleId) REFERENCES sales(id) ON DELETE CASCADE)"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS index_returns_saleId ON returns(saleId)")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS return_items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "returnId INTEGER NOT NULL, " +
                "saleItemId INTEGER NOT NULL, " +
                "productId INTEGER NOT NULL, " +
                "productName TEXT NOT NULL, " +
                "sku TEXT NOT NULL, " +
                "quantity INTEGER NOT NULL, " +
                "unitPrice REAL NOT NULL, " +
                "totalPrice REAL NOT NULL, " +
                "restocked INTEGER NOT NULL, " +
                "FOREIGN KEY(returnId) REFERENCES returns(id) ON DELETE CASCADE)"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS index_return_items_returnId ON return_items(returnId)")
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS promotions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "name TEXT NOT NULL, " +
                "type TEXT NOT NULL, " +
                "scope TEXT NOT NULL, " +
                "productId INTEGER, " +
                "categoryId INTEGER, " +
                "percentOff REAL NOT NULL, " +
                "amountOff REAL NOT NULL, " +
                "buyQty INTEGER NOT NULL, " +
                "getQty INTEGER NOT NULL, " +
                "bundleQty INTEGER NOT NULL, " +
                "bundlePrice REAL NOT NULL, " +
                "startMinute INTEGER NOT NULL, " +
                "endMinute INTEGER NOT NULL, " +
                "active INTEGER NOT NULL, " +
                "createdAt INTEGER NOT NULL)"
        )
        // Line-item discounts are recorded per sale line so the receipt and reports can show them.
        db.execSQL("ALTER TABLE sale_items ADD COLUMN discountAmount REAL NOT NULL DEFAULT 0.0")
    }
}

val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE products ADD COLUMN isBundle INTEGER NOT NULL DEFAULT 0")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS product_bundle_items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "bundleProductId INTEGER NOT NULL, " +
                "componentProductId INTEGER NOT NULL, " +
                "componentName TEXT NOT NULL, " +
                "quantity INTEGER NOT NULL)"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS index_product_bundle_items_bundleProductId ON product_bundle_items(bundleProductId)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_product_bundle_items_componentProductId ON product_bundle_items(componentProductId)")
    }
}

val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE products ADD COLUMN batchNumber TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE products ADD COLUMN expiryDate INTEGER")
    }
}

val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS stock_takes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "countNumber TEXT NOT NULL, " +
                "status TEXT NOT NULL, " +
                "notes TEXT NOT NULL, " +
                "startedBy TEXT NOT NULL, " +
                "startedAt INTEGER NOT NULL, " +
                "completedBy TEXT NOT NULL, " +
                "completedAt INTEGER)"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS stock_take_items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "stockTakeId INTEGER NOT NULL, " +
                "productId INTEGER NOT NULL, " +
                "productName TEXT NOT NULL, " +
                "sku TEXT NOT NULL, " +
                "systemQuantity INTEGER NOT NULL, " +
                "countedQuantity INTEGER)"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS index_stock_take_items_stockTakeId ON stock_take_items(stockTakeId)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_stock_take_items_productId ON stock_take_items(productId)")
    }
}

val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS stock_transfers (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "transferNumber TEXT NOT NULL, " +
                "fromLocation TEXT NOT NULL, " +
                "toLocation TEXT NOT NULL, " +
                "status TEXT NOT NULL, " +
                "notes TEXT NOT NULL, " +
                "createdBy TEXT NOT NULL, " +
                "createdAt INTEGER NOT NULL, " +
                "sentAt INTEGER, " +
                "receivedAt INTEGER)"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS stock_transfer_items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "transferId INTEGER NOT NULL, " +
                "productId INTEGER NOT NULL, " +
                "productName TEXT NOT NULL, " +
                "sku TEXT NOT NULL, " +
                "quantity INTEGER NOT NULL)"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS index_stock_transfer_items_transferId ON stock_transfer_items(transferId)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_stock_transfer_items_productId ON stock_transfer_items(productId)")
    }
}

val MIGRATION_9_10 = object : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE customers ADD COLUMN loyaltyPoints INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE customers ADD COLUMN storeCredit REAL NOT NULL DEFAULT 0.0")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS loyalty_transactions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "customerId INTEGER NOT NULL, " +
                "type TEXT NOT NULL, " +
                "pointsDelta INTEGER NOT NULL, " +
                "creditDelta REAL NOT NULL, " +
                "balancePoints INTEGER NOT NULL, " +
                "balanceCredit REAL NOT NULL, " +
                "referenceType TEXT NOT NULL, " +
                "referenceId INTEGER NOT NULL, " +
                "description TEXT NOT NULL, " +
                "createdAt INTEGER NOT NULL)"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS index_loyalty_transactions_customerId ON loyalty_transactions(customerId)")
    }
}

val MIGRATION_10_11 = object : Migration(10, 11) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE customers ADD COLUMN tier TEXT NOT NULL DEFAULT 'RETAIL'")
        db.execSQL("ALTER TABLE products ADD COLUMN wholesalePrice REAL")
        db.execSQL("ALTER TABLE products ADD COLUMN vipPrice REAL")
    }
}

val MIGRATION_11_12 = object : Migration(11, 12) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS safe_drops (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "shiftId INTEGER NOT NULL, " +
                "amount REAL NOT NULL, " +
                "reason TEXT NOT NULL, " +
                "createdByName TEXT NOT NULL, " +
                "createdAt INTEGER NOT NULL)"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS index_safe_drops_shiftId ON safe_drops(shiftId)")
    }
}

val MIGRATION_12_13 = object : Migration(12, 13) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE purchases ADD COLUMN taxAmount REAL NOT NULL DEFAULT 0.0")
        db.execSQL("ALTER TABLE expenses ADD COLUMN taxAmount REAL NOT NULL DEFAULT 0.0")
    }
}

val MIGRATION_13_14 = object : Migration(13, 14) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS sync_outbox (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "payload TEXT NOT NULL, " +
                "createdAt INTEGER NOT NULL, " +
                "attempts INTEGER NOT NULL)"
        )
    }
}

val ALL_MIGRATIONS: Array<Migration> =
    arrayOf(
        MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5,
        MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10,
        MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13, MIGRATION_13_14
    )
