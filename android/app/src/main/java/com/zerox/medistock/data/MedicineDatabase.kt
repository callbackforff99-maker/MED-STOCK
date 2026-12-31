package com.zerox.medistock.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [MedicineEntity::class, StockMovementEntity::class, MedicineCatalogEntity::class, DailyPurchaseListEntity::class, DailyPurchaseItemEntity::class],
    version = 3,
    exportSchema = false
)
abstract class MedicineDatabase : RoomDatabase() {
    abstract fun dao(): MedicineDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS stock_movements (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        medicineId INTEGER NOT NULL,
                        medicineName TEXT NOT NULL,
                        movementType TEXT NOT NULL,
                        quantity INTEGER NOT NULL,
                        unitPrice REAL NOT NULL,
                        totalAmount REAL NOT NULL,
                        occurredAt INTEGER NOT NULL
                    )"""
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_stock_movements_occurredAt ON stock_movements(occurredAt)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_stock_movements_medicineId ON stock_movements(medicineId)")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS medicine_catalog (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, normalizedName TEXT NOT NULL, name TEXT NOT NULL, strength TEXT NOT NULL, company TEXT NOT NULL, lastUsedAt INTEGER NOT NULL)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_medicine_catalog_normalizedName ON medicine_catalog(normalizedName)")
                db.execSQL("CREATE TABLE IF NOT EXISTS daily_purchase_lists (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, localDate TEXT NOT NULL, status TEXT NOT NULL, createdAt INTEGER NOT NULL, closedAt INTEGER)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_daily_purchase_lists_localDate ON daily_purchase_lists(localDate)")
                db.execSQL("CREATE TABLE IF NOT EXISTS daily_purchase_items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, listId INTEGER NOT NULL, medicineId INTEGER, medicineName TEXT NOT NULL, strength TEXT NOT NULL, quantity INTEGER NOT NULL, purchasedQuantity INTEGER NOT NULL, estimatedUnitPrice REAL NOT NULL, actualUnitPrice REAL NOT NULL, purchaseStatus TEXT NOT NULL, stockSyncMode TEXT NOT NULL, inventorySynced INTEGER NOT NULL, createdAt INTEGER NOT NULL, carriedFromItemId INTEGER)")
                db.execSQL("ALTER TABLE daily_purchase_items ADD COLUMN inventorySyncedQuantity INTEGER NOT NULL DEFAULT 0")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_daily_purchase_items_listId ON daily_purchase_items(listId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_daily_purchase_items_medicineId ON daily_purchase_items(medicineId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_daily_purchase_items_listId_medicineName ON daily_purchase_items(listId, medicineName)")
            }
        }

        @Volatile private var instance: MedicineDatabase? = null

        fun get(context: Context): MedicineDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MedicineDatabase::class.java,
                    "medi_stock.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { instance = it }
            }
    }
}