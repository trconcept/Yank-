package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [PlayerProgressEntity::class],
    version = 2,
    exportSchema = false
)
abstract class YankiDatabase : RoomDatabase() {
    abstract fun playerProgressDao(): PlayerProgressDao

    companion object {
        @Volatile
        private var INSTANCE: YankiDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_progress ADD COLUMN inventoryItemsCsv TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE player_progress ADD COLUMN equippedWeaponId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE player_progress ADD COLUMN equippedArmorId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE player_progress ADD COLUMN equippedRelicId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE player_progress ADD COLUMN dungeonBestFloorsCsv TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE player_progress ADD COLUMN totalMonstersDefeated INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_progress ADD COLUMN totalBossesDefeated INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): YankiDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    YankiDatabase::class.java,
                    "yanki_local_backend.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
