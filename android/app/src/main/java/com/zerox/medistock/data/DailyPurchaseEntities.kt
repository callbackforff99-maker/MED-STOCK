package com.zerox.medistock.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "medicine_catalog", indices = [Index(value = ["normalizedName"], unique = true)])
data class MedicineCatalogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val normalizedName: String,
    val name: String,
    val strength: String = "",
    val company: String = "",
    val lastUsedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_purchase_lists", indices = [Index(value = ["localDate"], unique = true)])
data class DailyPurchaseListEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val localDate: String,
    val status: String = "OPEN",
    val createdAt: Long = System.currentTimeMillis(),
    val closedAt: Long? = null
)

@Entity(tableName = "daily_purchase_items", indices = [Index(value = ["listId"]), Index(value = ["medicineId"]), Index(value = ["listId", "medicineName"])])
data class DailyPurchaseItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val listId: Long,
    val medicineId: Long? = null,
    val medicineName: String,
    val strength: String = "",
    val quantity: Int,
    val purchasedQuantity: Int = 0,
    val estimatedUnitPrice: Double = 0.0,
    val actualUnitPrice: Double = 0.0,
    val purchaseStatus: String = "PENDING",
    val stockSyncMode: String = "MANUAL",
    val inventorySynced: Boolean = false,
    @ColumnInfo(defaultValue = "0") val inventorySyncedQuantity: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val carriedFromItemId: Long? = null
)
