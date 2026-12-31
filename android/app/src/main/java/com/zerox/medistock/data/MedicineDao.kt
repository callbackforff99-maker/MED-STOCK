package com.zerox.medistock.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineDao {
    @Query("SELECT * FROM medicines ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<MedicineEntity>>

    @Insert
    suspend fun insert(item: MedicineEntity)

    @Query("UPDATE medicines SET quantity=:qty WHERE id=:id")
    suspend fun setQty(id: Long, qty: Int)

    @Query("SELECT * FROM medicines WHERE id=:id LIMIT 1")
    suspend fun getMedicine(id: Long): MedicineEntity?

    @Insert
    suspend fun insertMovement(item: StockMovementEntity)

    @Transaction
    suspend fun saveMovementAndQty(item: StockMovementEntity, newQty: Int) {
        insertMovement(item)
        setQty(item.medicineId, newQty)
    }

    @Query("SELECT * FROM stock_movements WHERE occurredAt >= :fromInclusive AND occurredAt < :toExclusive ORDER BY occurredAt ASC")
    fun observeMovements(fromInclusive: Long, toExclusive: Long): Flow<List<StockMovementEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCatalog(item: MedicineCatalogEntity)

    @Query("UPDATE medicine_catalog SET name=:name, strength=:strength, company=:company, lastUsedAt=:usedAt WHERE normalizedName=:normalized")
    suspend fun refreshCatalog(normalized: String, name: String, strength: String, company: String, usedAt: Long)

    @Query("SELECT * FROM medicine_catalog WHERE normalizedName LIKE :prefix || '%' OR name LIKE '%' || :query || '%' ORDER BY lastUsedAt DESC LIMIT 12")
    fun searchCatalog(query: String, prefix: String): Flow<List<MedicineCatalogEntity>>

    @Query("SELECT * FROM daily_purchase_lists WHERE localDate=:date LIMIT 1")
    suspend fun getDailyList(date: String): DailyPurchaseListEntity?

    @Query("SELECT * FROM daily_purchase_lists ORDER BY localDate DESC")
    fun observeDailyLists(): Flow<List<DailyPurchaseListEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDailyList(list: DailyPurchaseListEntity): Long

    @Query("SELECT * FROM daily_purchase_lists WHERE localDate < :date ORDER BY localDate DESC LIMIT 1")
    suspend fun getPreviousDailyList(date: String): DailyPurchaseListEntity?

    @Query("SELECT * FROM daily_purchase_items WHERE listId=:listId AND purchaseStatus IN ('PENDING','PARTIAL') ORDER BY id")
    suspend fun getCarryForwardItems(listId: Long): List<DailyPurchaseItemEntity>

    @Query("SELECT * FROM daily_purchase_items WHERE listId=:listId ORDER BY id")
    fun observeDailyItems(listId: Long): Flow<List<DailyPurchaseItemEntity>>

    @Insert
    suspend fun insertDailyItem(item: DailyPurchaseItemEntity): Long

    @Query("UPDATE daily_purchase_items SET quantity=:quantity, estimatedUnitPrice=:price WHERE id=:id")
    suspend fun updateDailyItem(id: Long, quantity: Int, price: Double)

    @Transaction
    suspend fun addOrIncreaseDailyItem(item: DailyPurchaseItemEntity) {
        val existing = findOpenDailyItem(item.listId, item.medicineName)
        if (existing == null) insertDailyItem(item)
        else updateDailyItem(existing.id, existing.quantity + item.quantity, item.estimatedUnitPrice)
    }

    @Query("DELETE FROM daily_purchase_items WHERE id=:id AND purchaseStatus='PENDING'")
    suspend fun deletePendingItem(id: Long)

    @Query("UPDATE daily_purchase_lists SET status='CLOSED', closedAt=:closedAt WHERE id=:id AND status='OPEN'")
    suspend fun closeDailyList(id: Long, closedAt: Long)

    @Query("SELECT * FROM daily_purchase_items WHERE id=:id LIMIT 1")
    suspend fun getDailyItem(id: Long): DailyPurchaseItemEntity?

    @Query("SELECT * FROM daily_purchase_items WHERE listId=:listId AND LOWER(medicineName)=LOWER(:name) AND purchaseStatus IN ('PENDING','PARTIAL') LIMIT 1")
    suspend fun findOpenDailyItem(listId: Long, name: String): DailyPurchaseItemEntity?

    @Query("UPDATE daily_purchase_items SET purchasedQuantity=:purchasedQuantity, actualUnitPrice=:actualPrice, purchaseStatus=:status, stockSyncMode=:syncMode, inventorySynced=0 WHERE id=:id")
    suspend fun updatePurchase(id: Long, purchasedQuantity: Int, actualPrice: Double, status: String, syncMode: String)

    @Query("UPDATE daily_purchase_items SET inventorySyncedQuantity=:quantity, inventorySynced=:synced WHERE id=:id")
    suspend fun markInventorySynced(id: Long, quantity: Int, synced: Boolean)

    @Transaction
    suspend fun ensureDailyList(date: String, now: Long): DailyPurchaseListEntity {
        val existing = getDailyList(date)
        if (existing != null) return existing
        val newId = insertDailyList(DailyPurchaseListEntity(localDate = date, createdAt = now))
        val created = getDailyList(date) ?: DailyPurchaseListEntity(id = newId, localDate = date, createdAt = now)
        val previous = getPreviousDailyList(date)
        if (previous != null) {
            closeDailyList(previous.id, now)
            getCarryForwardItems(previous.id).forEach { old ->
                val remaining = (old.quantity - old.purchasedQuantity).coerceAtLeast(0)
                if (remaining > 0) insertDailyItem(
                    DailyPurchaseItemEntity(
                        listId = created.id,
                        medicineId = old.medicineId,
                        medicineName = old.medicineName,
                        strength = old.strength,
                        quantity = remaining,
                        estimatedUnitPrice = old.estimatedUnitPrice,
                        purchaseStatus = "PENDING",
                        stockSyncMode = old.stockSyncMode,
                        carriedFromItemId = old.id,
                        createdAt = now
                    )
                )
            }
        }
        return created
    }

    @Transaction
    suspend fun syncPurchaseToInventory(itemId: Long, now: Long) {
        val item = getDailyItem(itemId) ?: return
        if (item.inventorySynced || item.purchasedQuantity <= 0) return
        val unsynced = (item.purchasedQuantity - item.inventorySyncedQuantity).coerceAtLeast(0)
        if (unsynced <= 0) return
        val medicine = item.medicineId?.let { getMedicine(it) } ?: return
        setQty(medicine.id, medicine.quantity + unsynced)
        insertMovement(
            StockMovementEntity(
                medicineId = medicine.id,
                medicineName = medicine.name,
                movementType = "IN",
                quantity = unsynced,
                unitPrice = item.actualUnitPrice,
                totalAmount = unsynced * item.actualUnitPrice,
                occurredAt = now
            )
        )
        markInventorySynced(itemId, item.purchasedQuantity, true)
    }

    @Transaction
    suspend fun recordPurchase(itemId: Long, purchasedQuantity: Int, actualUnitPrice: Double, syncMode: String, now: Long) {
        val item = getDailyItem(itemId) ?: return
        val remainingBefore = (item.quantity - item.purchasedQuantity).coerceAtLeast(0)
        val purchased = purchasedQuantity.coerceIn(0, remainingBefore)
        val totalPurchased = item.purchasedQuantity + purchased
        val remaining = item.quantity - totalPurchased
        val totalCost = item.purchasedQuantity * item.actualUnitPrice + purchased * actualUnitPrice
        val blendedPrice = if (totalPurchased > 0) totalCost / totalPurchased else actualUnitPrice
        val effectiveSyncMode = if (item.purchasedQuantity > 0) item.stockSyncMode else syncMode
        val status = when {
            totalPurchased <= 0 -> "PENDING"
            remaining > 0 -> "PARTIAL"
            else -> "PURCHASED"
        }
        updatePurchase(itemId, totalPurchased, blendedPrice, status, effectiveSyncMode)
        if (effectiveSyncMode == "AUTO" && purchased > 0) {
            val medicine = item.medicineId?.let { getMedicine(it) }
            if (medicine != null) {
                setQty(medicine.id, medicine.quantity + purchased)
                insertMovement(
                    StockMovementEntity(
                        medicineId = medicine.id,
                        medicineName = medicine.name,
                        movementType = "IN",
                        quantity = purchased,
                        unitPrice = actualUnitPrice,
                        totalAmount = purchased * actualUnitPrice,
                        occurredAt = now
                    )
                )
                markInventorySynced(itemId, item.inventorySyncedQuantity + purchased, item.inventorySyncedQuantity + purchased >= totalPurchased)
            }
        }
    }
}
