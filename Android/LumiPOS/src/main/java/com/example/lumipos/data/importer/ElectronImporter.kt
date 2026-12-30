package com.example.lumipos.data.importer

import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.example.lumipos.data.local.AppDatabase
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * One-way migration from the Web/Electron desktop database (`%LOCALAPPDATA%\LumiPOS\data\lumipos.db`,
 * written by the Spring Boot backend) into the Android Room database.
 *
 * The desktop schema comes from Hibernate and evolves over releases, so every column read here is
 * optional: missing tables are skipped, missing columns fall back to defaults. Inserts preserve the
 * original primary keys so foreign-key relationships (sale -> sale_items, ...) stay intact.
 *
 * Run with the desktop app closed - a live WAL may not be included in a plain file copy.
 */
class ElectronImporter(private val db: AppDatabase) {

    data class Summary(val counts: Map<String, Int>) {
        val total: Int get() = counts.values.sum()
    }

    suspend fun import(sourceFile: File, replaceExisting: Boolean): Summary {
        val source = SQLiteDatabase.openDatabase(
            sourceFile.absolutePath,
            null,
            SQLiteDatabase.OPEN_READONLY
        )
        try {
            validate(source)

            val users = readUsers(source)
            val categories = readCategories(source)
            val categoryNames = categories.associate { it.id to it.name }
            val products = readProducts(source)
            val productNames = products.associate { it.id to (it.name to it.sku) }
            val customers = readCustomers(source)
            val customerNames = customers.associate {
                it.id to listOf(it.firstName, it.lastName)
                    .filter { name -> name.isNotBlank() }
                    .joinToString(" ")
            }
            val suppliers = readSuppliers(source)
            val supplierNames = suppliers.associate { it.id to it.name }
            val sales = readSales(source, customerNames, users)
            val saleItemRows = readSaleItems(source, productNames)
            val saleRefunds = readRefundTotals(source)
            val purchases = readPurchases(source, supplierNames)
            val purchaseItems = readPurchaseItems(source, productNames)
            val movements = readStockMovements(source, productNames, users)
            val expenses = readExpenses(source)
            val returns = readReturns(source, sales)
            val returnItems = readReturnItems(source, saleItemRows)
            val arPayments = readArPayments(source, sales, users)
            val auditLogs = readAuditLogs(source, users)
            val shopInfo = readShopInfo(source)

            val counts = linkedMapOf<String, Int>()

            db.runInTransaction {
                val writable = db.openHelper.writableDatabase
                if (replaceExisting) {
                    // Children before parents so FK constraints never trip.
                    listOf(
                        "return_items", "returns", "ar_payments", "sale_items", "sales",
                        "purchase_items", "purchases", "stock_movements", "expenses",
                        "products", "customers", "suppliers", "categories", "audit_logs"
                    ).forEach { table ->
                        runCatching { writable.execSQL("DELETE FROM $table") }
                    }
                }

                categories.forEach { (id, name, description, createdAt) ->
                    writable.execSQL(
                        "INSERT OR REPLACE INTO categories (id, name, description, createdAt) VALUES (?,?,?,?)",
                        arrayOf<Any?>(id, name, description, createdAt)
                    )
                }
                counts["categories"] = categories.size

                suppliers.forEach { row ->
                    writable.execSQL(
                        "INSERT OR REPLACE INTO suppliers (id, name, contactPerson, phone, phones, email, address, createdAt) VALUES (?,?,?,?,?,?,?,?)",
                        arrayOf<Any?>(row.id, row.name, row.contactPerson, row.phone, row.phones, row.email, row.address, row.createdAt)
                    )
                }
                counts["suppliers"] = suppliers.size

                customers.forEach { row ->
                    writable.execSQL(
                        "INSERT OR REPLACE INTO customers (id, firstName, lastName, phone, phones, email, address, city, creditLimit, currentBalance, loyaltyPoints, storeCredit, tier, isQuickAdd, createdAt) VALUES (?,?,?,?,?,?,?,?,?,?,0,0,'RETAIL',0,?)",
                        arrayOf<Any?>(
                            row.id, row.firstName, row.lastName, row.phone, row.phones, row.email,
                            row.address, row.city, row.creditLimit, row.currentBalance, row.createdAt
                        )
                    )
                }
                counts["customers"] = customers.size

                products.forEach { row ->
                    writable.execSQL(
                        "INSERT OR REPLACE INTO products (id, name, sku, unit, description, unitPrice, costPrice, stockQuantity, minStockLevel, categoryId, categoryName, imageBytes, thumbnailBytes, isActive, isBundle, batchNumber, expiryDate, wholesalePrice, vipPrice, createdAt, updatedAt) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,NULL,?,0,'',NULL,NULL,NULL,?,?)",
                        arrayOf<Any?>(
                            row.id, row.name, row.sku, row.unit, row.description, row.unitPrice,
                            row.costPrice, row.stockQuantity, row.minStockLevel, row.categoryId,
                            categoryNames[row.categoryId] ?: "", row.imageBytes, if (row.isActive) 1 else 0,
                            row.createdAt, row.updatedAt
                        )
                    )
                }
                counts["products"] = products.size

                sales.forEach { row ->
                    writable.execSQL(
                        "INSERT OR REPLACE INTO sales (id, invoiceNumber, customerId, customerName, cashierName, cashierId, saleType, paymentMethod, paymentStatus, saleDate, dueDate, subtotal, taxAmount, discountAmount, discountType, totalAmount, amountPaid, amountRefunded, isVoided, voidReason, voidedAt, notes, shiftId) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,NULL)",
                        arrayOf<Any?>(
                            row.id, row.invoiceNumber, row.customerId, row.customerName, row.cashierName,
                            row.cashierId, row.saleType, row.paymentMethod, row.paymentStatus, row.saleDate,
                            row.dueDate, row.subtotal, row.taxAmount, row.discountAmount, row.discountType,
                            row.totalAmount, row.amountPaid, saleRefunds[row.id] ?: 0.0,
                            if (row.isVoided) 1 else 0, row.voidReason, row.voidedAt, row.notes
                        )
                    )
                }
                counts["sales"] = sales.size

                saleItemRows.forEach { row ->
                    writable.execSQL(
                        "INSERT OR REPLACE INTO sale_items (id, saleId, productId, productName, sku, quantity, unitPrice, costPrice, taxAmount, totalPrice, discountAmount, quantityRefunded) VALUES (?,?,?,?,?,?,?,?,?,?,0,?)",
                        arrayOf<Any?>(
                            row.id, row.saleId, row.productId, row.productName, row.sku, row.quantity,
                            row.unitPrice, row.costPrice, row.taxAmount, row.totalPrice, row.quantityRefunded
                        )
                    )
                }
                counts["sale_items"] = saleItemRows.size

                purchases.forEach { row ->
                    writable.execSQL(
                        "INSERT OR REPLACE INTO purchases (id, purchaseNumber, supplierId, supplierName, totalAmount, taxAmount, paymentStatus, purchaseDate, notes) VALUES (?,?,?,?,?,?,?,?,?)",
                        arrayOf<Any?>(
                            row.id, row.purchaseNumber, row.supplierId, row.supplierName, row.totalAmount,
                            row.taxAmount, row.paymentStatus, row.purchaseDate, row.notes
                        )
                    )
                }
                counts["purchases"] = purchases.size

                purchaseItems.forEach { row ->
                    writable.execSQL(
                        "INSERT OR REPLACE INTO purchase_items (id, purchaseId, productId, productName, quantity, unitPrice, totalPrice) VALUES (?,?,?,?,?,?,?)",
                        arrayOf<Any?>(row.id, row.purchaseId, row.productId, row.productName, row.quantity, row.unitPrice, row.totalPrice)
                    )
                }
                counts["purchase_items"] = purchaseItems.size

                movements.forEach { row ->
                    writable.execSQL(
                        "INSERT OR REPLACE INTO stock_movements (id, productId, productName, sku, movementType, quantity, referenceType, referenceId, createdByName, description, movementDate) VALUES (?,?,?,?,?,?,?,?,?,?,?)",
                        arrayOf<Any?>(
                            row.id, row.productId, row.productName, row.sku, row.movementType, row.quantity,
                            row.referenceType, row.referenceId, row.createdByName, row.description, row.movementDate
                        )
                    )
                }
                counts["stock_movements"] = movements.size

                expenses.forEach { row ->
                    writable.execSQL(
                        "INSERT OR REPLACE INTO expenses (id, description, amount, taxAmount, category, receiptImageBytes, expenseDate, createdAt) VALUES (?,?,?,0,?,?,?,?)",
                        arrayOf<Any?>(row.id, row.description, row.amount, row.category, row.receiptImageBytes, row.expenseDate, row.createdAt)
                    )
                }
                counts["expenses"] = expenses.size

                returns.forEach { row ->
                    writable.execSQL(
                        "INSERT OR REPLACE INTO returns (id, returnNumber, saleId, invoiceNumber, customerId, customerName, reason, refundMethod, totalRefund, createdAt, shiftId) VALUES (?,?,?,?,?,?,?,?,?,?,NULL)",
                        arrayOf<Any?>(
                            row.id, row.returnNumber, row.saleId, row.invoiceNumber, row.customerId,
                            row.customerName, row.reason, row.refundMethod, row.totalRefund, row.createdAt
                        )
                    )
                }
                counts["returns"] = returns.size

                returnItems.forEach { row ->
                    writable.execSQL(
                        "INSERT OR REPLACE INTO return_items (id, returnId, saleItemId, productId, productName, sku, quantity, unitPrice, totalPrice, restocked) VALUES (?,?,?,?,?,?,?,?,?,1)",
                        arrayOf<Any?>(
                            row.id, row.returnId, row.saleItemId, row.productId, row.productName, row.sku,
                            row.quantity, row.unitPrice, row.totalPrice
                        )
                    )
                }
                counts["return_items"] = returnItems.size

                arPayments.forEach { row ->
                    writable.execSQL(
                        "INSERT OR REPLACE INTO ar_payments (id, saleId, invoiceNumber, customerId, customerName, amount, notes, recordedByName, paymentDate) VALUES (?,?,?,?,?,?,?,?,?)",
                        arrayOf<Any?>(
                            row.id, row.saleId, row.invoiceNumber, row.customerId, row.customerName,
                            row.amount, row.notes, row.recordedByName, row.paymentDate
                        )
                    )
                }
                if (arPayments.isNotEmpty()) counts["ar_payments"] = arPayments.size

                auditLogs.forEach { row ->
                    writable.execSQL(
                        "INSERT OR REPLACE INTO audit_logs (id, timestamp, username, action, entityType, entityId, description) VALUES (?,?,?,?,?,?,?)",
                        arrayOf<Any?>(row.id, row.timestamp, row.username, row.action, row.entityType, row.entityId, row.description)
                    )
                }
                if (auditLogs.isNotEmpty()) counts["audit_logs"] = auditLogs.size

                shopInfo?.let { row ->
                    writable.execSQL(
                        "INSERT OR REPLACE INTO shop_info (id, shopName, address, phone, email, taxPercentage, currency, logoBytes) VALUES (1,?,?,?,?,?,?,?)",
                        arrayOf<Any?>(row.shopName, row.address, row.phone, row.email, row.taxPercentage, row.currency, row.logoBytes)
                    )
                    counts["shop_info"] = 1
                }
            }

            return Summary(counts)
        } finally {
            source.close()
        }
    }

    /** The picked file must look like a LumiPOS desktop database, not any random .db. */
    private fun validate(source: SQLiteDatabase) {
        val required = listOf("products", "sales", "customers")
        val missing = required.filter { !hasTable(source, it) }
        if (missing.isNotEmpty()) {
            throw IllegalArgumentException("Not a LumiPOS desktop database (missing: ${missing.joinToString()})")
        }
    }

    // ------------------------------------------------------------------ readers

    private data class UserRow(val id: Long, val name: String)

    private fun readUsers(source: SQLiteDatabase): Map<Long, String> {
        if (!hasTable(source, "users")) return emptyMap()
        val users = mutableListOf<UserRow>()
        source.rawQuery("SELECT * FROM users", null).use { c ->
            while (c.moveToNext()) {
                val first = str(c, "first_name")
                val last = str(c, "last_name")
                val username = str(c, "username")
                val name = listOf(first, last).filter { it.isNotBlank() }.joinToString(" ")
                    .ifBlank { username }
                users.add(UserRow(lng(c, "id"), name))
            }
        }
        return users.associate { it.id to it.name }
    }

    private data class CategoryRow(val id: Long, val name: String, val description: String, val createdAt: Long)

    private fun readCategories(source: SQLiteDatabase): List<CategoryRow> {
        if (!hasTable(source, "categories")) return emptyList()
        val rows = mutableListOf<CategoryRow>()
        source.rawQuery("SELECT * FROM categories", null).use { c ->
            while (c.moveToNext()) {
                rows.add(
                    CategoryRow(
                        id = lng(c, "id"),
                        name = str(c, "name"),
                        description = str(c, "description"),
                        createdAt = timestamp(c, "created_at") ?: System.currentTimeMillis()
                    )
                )
            }
        }
        return rows
    }

    private data class ProductRow(
        val id: Long, val name: String, val sku: String, val unit: String, val description: String,
        val unitPrice: Double, val costPrice: Double, val stockQuantity: Int, val minStockLevel: Int,
        val categoryId: Long, val imageBytes: ByteArray?, val isActive: Boolean,
        val createdAt: Long, val updatedAt: Long
    )

    private fun readProducts(source: SQLiteDatabase): List<ProductRow> {
        val images = readProductImages(source)
        val rows = mutableListOf<ProductRow>()
        source.rawQuery("SELECT * FROM products", null).use { c ->
            while (c.moveToNext()) {
                val id = lng(c, "id")
                rows.add(
                    ProductRow(
                        id = id,
                        name = str(c, "name"),
                        sku = str(c, "sku"),
                        unit = str(c, "unit"),
                        description = str(c, "description"),
                        unitPrice = dbl(c, "unit_price"),
                        costPrice = dbl(c, "cost_price"),
                        stockQuantity = int(c, "stock_quantity"),
                        minStockLevel = int(c, "min_stock_level"),
                        categoryId = lng(c, "category_id"),
                        imageBytes = images[id],
                        isActive = bool(c, "is_active", default = true),
                        createdAt = timestamp(c, "created_at") ?: System.currentTimeMillis(),
                        updatedAt = timestamp(c, "updated_at") ?: System.currentTimeMillis()
                    )
                )
            }
        }
        return rows
    }

    /** First image per product, primary images winning over others. */
    private fun readProductImages(source: SQLiteDatabase): Map<Long, ByteArray> {
        if (!hasTable(source, "product_images")) return emptyMap()
        val result = mutableMapOf<Long, ByteArray>()
        source.rawQuery(
            "SELECT product_id, image_data FROM product_images ORDER BY is_primary DESC, display_order ASC, id ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                val productId = c.getLong(0)
                if (!result.containsKey(productId)) {
                    val blob = c.getBlob(1)
                    if (blob != null && blob.isNotEmpty()) result[productId] = blob
                }
            }
        }
        return result
    }

    private data class CustomerRow(
        val id: Long, val firstName: String, val lastName: String, val phone: String, val phones: String,
        val email: String, val address: String, val city: String, val creditLimit: Double?,
        val currentBalance: Double, val createdAt: Long
    )

    private fun readCustomers(source: SQLiteDatabase): List<CustomerRow> {
        val extraPhones = readChildPhones(source, "customer_phones", "customer_id")
        val rows = mutableListOf<CustomerRow>()
        source.rawQuery("SELECT * FROM customers", null).use { c ->
            while (c.moveToNext()) {
                val id = lng(c, "id")
                val primaryPhone = str(c, "phone")
                val phones = extraPhones[id].orEmpty()
                rows.add(
                    CustomerRow(
                        id = id,
                        firstName = str(c, "first_name"),
                        lastName = str(c, "last_name"),
                        phone = primaryPhone.ifBlank { phones.firstOrNull() ?: "" },
                        phones = phones.joinToString(", "),
                        email = str(c, "email"),
                        address = str(c, "address"),
                        city = str(c, "city"),
                        creditLimit = dblOrNull(c, "credit_limit"),
                        currentBalance = dbl(c, "current_balance"),
                        createdAt = timestamp(c, "created_at") ?: System.currentTimeMillis()
                    )
                )
            }
        }
        return rows
    }

    private data class SupplierRow(
        val id: Long, val name: String, val contactPerson: String, val phone: String, val phones: String,
        val email: String, val address: String, val createdAt: Long
    )

    private fun readSuppliers(source: SQLiteDatabase): List<SupplierRow> {
        val extraPhones = readChildPhones(source, "supplier_phones", "supplier_id")
        val rows = mutableListOf<SupplierRow>()
        source.rawQuery("SELECT * FROM suppliers", null).use { c ->
            while (c.moveToNext()) {
                val id = lng(c, "id")
                val primaryPhone = str(c, "phone")
                val phones = extraPhones[id].orEmpty()
                rows.add(
                    SupplierRow(
                        id = id,
                        name = str(c, "name"),
                        contactPerson = str(c, "contact_person"),
                        phone = primaryPhone.ifBlank { phones.firstOrNull() ?: "" },
                        phones = phones.joinToString(", "),
                        email = str(c, "email"),
                        address = str(c, "address"),
                        createdAt = timestamp(c, "created_at") ?: System.currentTimeMillis()
                    )
                )
            }
        }
        return rows
    }

    private fun readChildPhones(source: SQLiteDatabase, table: String, fk: String): Map<Long, List<String>> {
        if (!hasTable(source, table)) return emptyMap()
        val result = mutableMapOf<Long, MutableList<String>>()
        source.rawQuery("SELECT $fk, phone FROM $table ORDER BY id", null).use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(0)
                val phone = if (c.isNull(1)) "" else c.getString(1)
                if (phone.isNotBlank()) result.getOrPut(id) { mutableListOf() }.add(phone)
            }
        }
        return result
    }

    private data class SaleRow(
        val id: Long, val invoiceNumber: String, val customerId: Long?, val customerName: String,
        val cashierName: String, val cashierId: Long, val saleType: String, val paymentMethod: String,
        val paymentStatus: String, val saleDate: Long, val dueDate: Long?, val subtotal: Double,
        val taxAmount: Double, val discountAmount: Double, val discountType: String, val totalAmount: Double,
        val amountPaid: Double, val isVoided: Boolean, val voidReason: String?, val voidedAt: Long?,
        val notes: String
    )

    private fun readSales(
        source: SQLiteDatabase,
        customerNames: Map<Long, String>,
        users: Map<Long, String>
    ): List<SaleRow> {
        val rows = mutableListOf<SaleRow>()
        source.rawQuery("SELECT * FROM sales", null).use { c ->
            while (c.moveToNext()) {
                val customerId = lngOrNull(c, "customer_id")
                val display = str(c, "customer_display_name")
                val discount = dbl(c, "discount_amount")
                rows.add(
                    SaleRow(
                        id = lng(c, "id"),
                        invoiceNumber = str(c, "invoice_number"),
                        customerId = customerId,
                        customerName = display.ifBlank {
                            customerId?.let { customerNames[it] } ?: "Walk-in"
                        },
                        cashierName = users[lng(c, "cashier_id")] ?: "",
                        cashierId = lng(c, "cashier_id"),
                        saleType = str(c, "sale_type").ifBlank { "CASH" },
                        paymentMethod = str(c, "payment_method").ifBlank { "CASH" },
                        paymentStatus = str(c, "payment_status").ifBlank { "PAID" },
                        saleDate = timestamp(c, "sale_date") ?: System.currentTimeMillis(),
                        dueDate = date(c, "due_date"),
                        subtotal = dbl(c, "subtotal"),
                        taxAmount = dbl(c, "tax_amount"),
                        discountAmount = discount,
                        discountType = if (discount > 0.0) "FIXED" else "NONE",
                        totalAmount = dbl(c, "total_amount"),
                        amountPaid = dbl(c, "amount_paid"),
                        isVoided = bool(c, "is_voided"),
                        voidReason = strOrNull(c, "voided_reason"),
                        voidedAt = timestamp(c, "voided_at"),
                        notes = str(c, "notes")
                    )
                )
            }
        }
        return rows
    }

    private data class SaleItemRow(
        val id: Long, val saleId: Long, val productId: Long, val productName: String, val sku: String,
        val quantity: Int, val unitPrice: Double, val costPrice: Double, val taxAmount: Double,
        val totalPrice: Double, val quantityRefunded: Int
    )

    private fun readSaleItems(
        source: SQLiteDatabase,
        products: Map<Long, Pair<String, String>>
    ): List<SaleItemRow> {
        val rows = mutableListOf<SaleItemRow>()
        source.rawQuery("SELECT * FROM sale_items", null).use { c ->
            while (c.moveToNext()) {
                val productId = lng(c, "product_id")
                val names = products[productId]
                rows.add(
                    SaleItemRow(
                        id = lng(c, "id"),
                        saleId = lng(c, "sale_id"),
                        productId = productId,
                        productName = names?.first ?: "",
                        sku = names?.second ?: "",
                        quantity = int(c, "quantity"),
                        unitPrice = dbl(c, "unit_price"),
                        costPrice = dbl(c, "cost_price_at_sale"),
                        taxAmount = dbl(c, "tax_amount"),
                        totalPrice = dbl(c, "total_price"),
                        quantityRefunded = int(c, "quantity_refunded")
                    )
                )
            }
        }
        return rows
    }

    /** sale id -> total refunded amount, summed from the return history. */
    private fun readRefundTotals(source: SQLiteDatabase): Map<Long, Double> {
        if (!hasTable(source, "sale_returns") || !hasTable(source, "sale_return_items")) return emptyMap()
        val result = mutableMapOf<Long, Double>()
        source.rawQuery(
            "SELECT sr.sale_id, SUM(sri.return_amount) FROM sale_returns sr " +
                "JOIN sale_return_items sri ON sri.sale_return_id = sr.id GROUP BY sr.sale_id",
            null
        ).use { c ->
            while (c.moveToNext()) {
                result[c.getLong(0)] = c.getDouble(1)
            }
        }
        return result
    }

    private data class PurchaseRow(
        val id: Long, val purchaseNumber: String, val supplierId: Long, val supplierName: String,
        val totalAmount: Double, val taxAmount: Double, val paymentStatus: String,
        val purchaseDate: Long, val notes: String
    )

    private fun readPurchases(source: SQLiteDatabase, suppliers: Map<Long, String>): List<PurchaseRow> {
        if (!hasTable(source, "purchases")) return emptyList()
        val rows = mutableListOf<PurchaseRow>()
        source.rawQuery("SELECT * FROM purchases", null).use { c ->
            while (c.moveToNext()) {
                val supplierId = lng(c, "supplier_id")
                rows.add(
                    PurchaseRow(
                        id = lng(c, "id"),
                        purchaseNumber = str(c, "purchase_number"),
                        supplierId = supplierId,
                        supplierName = suppliers[supplierId] ?: "",
                        totalAmount = dbl(c, "total_amount"),
                        taxAmount = dbl(c, "tax_amount"),
                        paymentStatus = str(c, "payment_status").ifBlank { "PENDING" },
                        purchaseDate = date(c, "purchase_date") ?: System.currentTimeMillis(),
                        notes = str(c, "notes")
                    )
                )
            }
        }
        return rows
    }

    private data class PurchaseItemRow(
        val id: Long, val purchaseId: Long, val productId: Long, val productName: String,
        val quantity: Int, val unitPrice: Double, val totalPrice: Double
    )

    private fun readPurchaseItems(
        source: SQLiteDatabase,
        products: Map<Long, Pair<String, String>>
    ): List<PurchaseItemRow> {
        if (!hasTable(source, "purchase_items")) return emptyList()
        val rows = mutableListOf<PurchaseItemRow>()
        source.rawQuery("SELECT * FROM purchase_items", null).use { c ->
            while (c.moveToNext()) {
                val productId = lng(c, "product_id")
                rows.add(
                    PurchaseItemRow(
                        id = lng(c, "id"),
                        purchaseId = lng(c, "purchase_id"),
                        productId = productId,
                        productName = products[productId]?.first ?: "",
                        quantity = int(c, "quantity"),
                        unitPrice = dbl(c, "unit_cost"),
                        totalPrice = dbl(c, "total_cost")
                    )
                )
            }
        }
        return rows
    }

    private data class MovementRow(
        val id: Long, val productId: Long, val productName: String, val sku: String,
        val movementType: String, val quantity: Int, val referenceType: String, val referenceId: Long,
        val createdByName: String, val description: String, val movementDate: Long
    )

    private fun readStockMovements(
        source: SQLiteDatabase,
        products: Map<Long, Pair<String, String>>,
        users: Map<Long, String>
    ): List<MovementRow> {
        if (!hasTable(source, "stock_movements")) return emptyList()
        val rows = mutableListOf<MovementRow>()
        source.rawQuery("SELECT * FROM stock_movements", null).use { c ->
            while (c.moveToNext()) {
                val productId = lng(c, "product_id")
                val names = products[productId]
                rows.add(
                    MovementRow(
                        id = lng(c, "id"),
                        productId = productId,
                        productName = names?.first ?: "",
                        sku = names?.second ?: "",
                        movementType = str(c, "movement_type"),
                        quantity = int(c, "quantity"),
                        referenceType = str(c, "reference_type"),
                        referenceId = lng(c, "reference_id"),
                        createdByName = users[lng(c, "created_by")] ?: "",
                        description = str(c, "description"),
                        movementDate = timestamp(c, "movement_date")
                            ?: timestamp(c, "created_at")
                            ?: System.currentTimeMillis()
                    )
                )
            }
        }
        return rows
    }

    private data class ExpenseRow(
        val id: Long, val description: String, val amount: Double, val category: String,
        val receiptImageBytes: ByteArray?, val expenseDate: Long, val createdAt: Long
    )

    private fun readExpenses(source: SQLiteDatabase): List<ExpenseRow> {
        if (!hasTable(source, "expenses")) return emptyList()
        val rows = mutableListOf<ExpenseRow>()
        source.rawQuery("SELECT * FROM expenses", null).use { c ->
            while (c.moveToNext()) {
                rows.add(
                    ExpenseRow(
                        id = lng(c, "id"),
                        description = str(c, "description"),
                        amount = dbl(c, "amount"),
                        category = str(c, "category"),
                        receiptImageBytes = blob(c, "receipt_image"),
                        expenseDate = date(c, "expense_date") ?: System.currentTimeMillis(),
                        createdAt = timestamp(c, "created_at") ?: System.currentTimeMillis()
                    )
                )
            }
        }
        return rows
    }

    private data class ReturnRow(
        val id: Long, val returnNumber: String, val saleId: Long, val invoiceNumber: String,
        val customerId: Long?, val customerName: String, val reason: String, val refundMethod: String,
        val totalRefund: Double, val createdAt: Long
    )

    private fun readReturns(source: SQLiteDatabase, sales: List<SaleRow>): List<ReturnRow> {
        if (!hasTable(source, "sale_returns")) return emptyList()
        val saleLookup = sales.associateBy { it.id }
        val rows = mutableListOf<ReturnRow>()
        source.rawQuery("SELECT * FROM sale_returns", null).use { c ->
            while (c.moveToNext()) {
                val id = lng(c, "id")
                val saleId = lng(c, "sale_id")
                val sale = saleLookup[saleId]
                rows.add(
                    ReturnRow(
                        id = id,
                        returnNumber = "RET-%05d".format(id),
                        saleId = saleId,
                        invoiceNumber = sale?.invoiceNumber ?: "",
                        customerId = sale?.customerId,
                        customerName = sale?.customerName ?: "Walk-in",
                        reason = str(c, "reason"),
                        refundMethod = "CASH",
                        totalRefund = dbl(c, "total_return_amount"),
                        createdAt = timestamp(c, "return_date") ?: System.currentTimeMillis()
                    )
                )
            }
        }
        return rows
    }

    private data class ReturnItemRow(
        val id: Long, val returnId: Long, val saleItemId: Long, val productId: Long,
        val productName: String, val sku: String, val quantity: Int, val unitPrice: Double,
        val totalPrice: Double
    )

    private fun readReturnItems(source: SQLiteDatabase, saleItems: List<SaleItemRow>): List<ReturnItemRow> {
        if (!hasTable(source, "sale_return_items")) return emptyList()
        val itemLookup = saleItems.associateBy { it.id }
        val rows = mutableListOf<ReturnItemRow>()
        source.rawQuery("SELECT * FROM sale_return_items", null).use { c ->
            while (c.moveToNext()) {
                val saleItemId = lng(c, "sale_item_id")
                val item = itemLookup[saleItemId]
                val quantity = int(c, "quantity_returned")
                val amount = dbl(c, "return_amount")
                rows.add(
                    ReturnItemRow(
                        id = lng(c, "id"),
                        returnId = lng(c, "sale_return_id"),
                        saleItemId = saleItemId,
                        productId = item?.productId ?: 0,
                        productName = item?.productName ?: "",
                        sku = item?.sku ?: "",
                        quantity = quantity,
                        unitPrice = if (quantity > 0) amount / quantity else amount,
                        totalPrice = amount
                    )
                )
            }
        }
        return rows
    }

    private data class ArPaymentRow(
        val id: Long, val saleId: Long, val invoiceNumber: String, val customerId: Long,
        val customerName: String, val amount: Double, val notes: String,
        val recordedByName: String, val paymentDate: Long
    )

    private fun readArPayments(
        source: SQLiteDatabase,
        sales: List<SaleRow>,
        users: Map<Long, String>
    ): List<ArPaymentRow> {
        if (!hasTable(source, "ar_payments")) return emptyList()
        val saleLookup = sales.associateBy { it.id }
        val rows = mutableListOf<ArPaymentRow>()
        source.rawQuery("SELECT * FROM ar_payments", null).use { c ->
            while (c.moveToNext()) {
                val saleId = lng(c, "invoice_id")
                val sale = saleLookup[saleId]
                rows.add(
                    ArPaymentRow(
                        id = lng(c, "id"),
                        saleId = saleId,
                        invoiceNumber = sale?.invoiceNumber ?: "",
                        customerId = sale?.customerId ?: 0,
                        customerName = sale?.customerName ?: "",
                        amount = dbl(c, "amount"),
                        notes = str(c, "notes"),
                        recordedByName = users[lng(c, "recorded_by_id")] ?: "",
                        paymentDate = timestamp(c, "payment_date") ?: System.currentTimeMillis()
                    )
                )
            }
        }
        return rows
    }

    private data class AuditLogRow(
        val id: Long, val timestamp: Long, val username: String, val action: String,
        val entityType: String, val entityId: Long, val description: String
    )

    private fun readAuditLogs(source: SQLiteDatabase, users: Map<Long, String>): List<AuditLogRow> {
        if (!hasTable(source, "audit_logs")) return emptyList()
        val rows = mutableListOf<AuditLogRow>()
        source.rawQuery("SELECT * FROM audit_logs", null).use { c ->
            while (c.moveToNext()) {
                rows.add(
                    AuditLogRow(
                        id = lng(c, "id"),
                        timestamp = timestamp(c, "timestamp")
                            ?: timestamp(c, "created_at")
                            ?: System.currentTimeMillis(),
                        username = users[lng(c, "user_id")] ?: "system",
                        action = str(c, "action"),
                        entityType = str(c, "entity_type"),
                        entityId = lng(c, "entity_id"),
                        description = str(c, "description")
                    )
                )
            }
        }
        return rows
    }

    private data class ShopInfoRow(
        val shopName: String, val address: String, val phone: String, val email: String,
        val taxPercentage: Double, val currency: String, val logoBytes: ByteArray?
    )

    private fun readShopInfo(source: SQLiteDatabase): ShopInfoRow? {
        if (!hasTable(source, "shop_info")) return null
        source.rawQuery("SELECT * FROM shop_info ORDER BY id LIMIT 1", null).use { c ->
            if (c.moveToFirst()) {
                return ShopInfoRow(
                    shopName = str(c, "shop_name").ifBlank { "My Shop" },
                    address = str(c, "address"),
                    phone = str(c, "phone"),
                    email = str(c, "email"),
                    taxPercentage = dbl(c, "tax_percentage"),
                    currency = str(c, "currency").ifBlank { "Ks" },
                    logoBytes = blob(c, "logo_data")
                )
            }
        }
        return null
    }

    // ------------------------------------------------------------- cursor helpers

    private fun hasTable(source: SQLiteDatabase, table: String): Boolean {
        source.rawQuery(
            "SELECT name FROM sqlite_master WHERE type='table' AND name=?",
            arrayOf(table)
        ).use { c ->
            return c.moveToFirst()
        }
    }

    private fun str(c: Cursor, column: String, default: String = ""): String {
        val idx = c.getColumnIndex(column)
        if (idx < 0 || c.isNull(idx)) return default
        return c.getString(idx) ?: default
    }

    private fun strOrNull(c: Cursor, column: String): String? {
        val idx = c.getColumnIndex(column)
        if (idx < 0 || c.isNull(idx)) return null
        return c.getString(idx)
    }

    private fun dbl(c: Cursor, column: String, default: Double = 0.0): Double {
        val idx = c.getColumnIndex(column)
        if (idx < 0 || c.isNull(idx)) return default
        return when (c.getType(idx)) {
            Cursor.FIELD_TYPE_INTEGER -> c.getLong(idx).toDouble()
            Cursor.FIELD_TYPE_FLOAT -> c.getDouble(idx)
            Cursor.FIELD_TYPE_STRING -> c.getString(idx)?.toDoubleOrNull() ?: default
            else -> default
        }
    }

    private fun dblOrNull(c: Cursor, column: String): Double? {
        val idx = c.getColumnIndex(column)
        if (idx < 0 || c.isNull(idx)) return null
        return dbl(c, column, 0.0)
    }

    private fun lng(c: Cursor, column: String, default: Long = 0): Long {
        val idx = c.getColumnIndex(column)
        if (idx < 0 || c.isNull(idx)) return default
        return when (c.getType(idx)) {
            Cursor.FIELD_TYPE_INTEGER -> c.getLong(idx)
            Cursor.FIELD_TYPE_FLOAT -> c.getDouble(idx).toLong()
            Cursor.FIELD_TYPE_STRING -> c.getString(idx)?.toLongOrNull() ?: default
            else -> default
        }
    }

    private fun lngOrNull(c: Cursor, column: String): Long? {
        val idx = c.getColumnIndex(column)
        if (idx < 0 || c.isNull(idx)) return null
        return lng(c, column)
    }

    private fun int(c: Cursor, column: String, default: Int = 0): Int = lng(c, column, default.toLong()).toInt()

    private fun bool(c: Cursor, column: String, default: Boolean = false): Boolean {
        val idx = c.getColumnIndex(column)
        if (idx < 0 || c.isNull(idx)) return default
        return when (c.getType(idx)) {
            Cursor.FIELD_TYPE_INTEGER -> c.getLong(idx) != 0L
            Cursor.FIELD_TYPE_STRING -> c.getString(idx)?.equals("true", true) ?: default
            else -> default
        }
    }

    private fun blob(c: Cursor, column: String): ByteArray? {
        val idx = c.getColumnIndex(column)
        if (idx < 0 || c.isNull(idx)) return null
        return c.getBlob(idx)
    }

    /**
     * xerial sqlite-jdbc (what the desktop backend uses) may store timestamps as epoch millis
     * (INTEGER), epoch seconds, or ISO/plain text depending on the Hibernate version, so accept
     * all of them.
     */
    private fun timestamp(c: Cursor, column: String): Long? {
        val idx = c.getColumnIndex(column)
        if (idx < 0 || c.isNull(idx)) return null
        return when (c.getType(idx)) {
            Cursor.FIELD_TYPE_INTEGER -> normalizeEpoch(c.getLong(idx))
            Cursor.FIELD_TYPE_FLOAT -> normalizeEpoch(c.getDouble(idx).toLong())
            Cursor.FIELD_TYPE_STRING -> parseDateTime(c.getString(idx))
            else -> null
        }
    }

    private fun date(c: Cursor, column: String): Long? {
        val idx = c.getColumnIndex(column)
        if (idx < 0 || c.isNull(idx)) return null
        return when (c.getType(idx)) {
            Cursor.FIELD_TYPE_INTEGER -> normalizeEpoch(c.getLong(idx))
            Cursor.FIELD_TYPE_FLOAT -> normalizeEpoch(c.getDouble(idx).toLong())
            Cursor.FIELD_TYPE_STRING -> {
                val text = c.getString(idx)?.trim().orEmpty()
                if (text.isEmpty()) return null
                // A date-only value lands at local midnight.
                runCatching {
                    LocalDate.parse(text).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                }.getOrElse { parseDateTime(text) }
            }
            else -> null
        }
    }

    /** Treats anything below ~1973 (in seconds) as epoch seconds rather than millis. */
    private fun normalizeEpoch(value: Long): Long =
        if (value in 1 until 100_000_000_000L) value * 1000L else value

    private fun parseDateTime(text: String?): Long? {
        if (text.isNullOrBlank()) return null
        val trimmed = text.trim()
        runCatching { return Instant.parse(trimmed).toEpochMilli() }
        runCatching {
            return LocalDateTime.parse(trimmed.replace(' ', 'T'))
                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }
        runCatching {
            return LocalDateTime.parse(trimmed, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"))
                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }
        runCatching {
            return LocalDate.parse(trimmed)
                .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }
        return null
    }
}
