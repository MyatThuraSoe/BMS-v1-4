package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "receipt_customization")
data class ReceiptCustomization(
    @PrimaryKey val id: Int = 1,
    val headerText: String = "",
    val mainMessage: String = "Thank you!",
    val footerText: String = "",
    val paperSize: String = "58",
    val timeFormat: String = "12",
    val logoSize: Int = 80,
    val showLogo: Boolean = true,
    val showShopName: Boolean = true,
    val showAddress: Boolean = true,
    val showPhone: Boolean = true,
    val headerAlign: String = "center",
    val fontSize: String = "normal",
    val dividerStyle: String = "dashed",
    val boldShopName: Boolean = true,
    val showQRCode: Boolean = true,
    val showCreditInfo: Boolean = true,
    val showTax: Boolean = true,
    val showDiscount: Boolean = true
)
