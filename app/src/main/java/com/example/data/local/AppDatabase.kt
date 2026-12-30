package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [CustomPlaceEntity::class, PlaceOverrideEntity::class],
  version = 3,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun customPlaceDao(): CustomPlaceDao

  abstract fun placeOverrideDao(): PlaceOverrideDao

  companion object {
    @Volatile private var instance: AppDatabase? = null

    private val MIGRATION_1_2 =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `place_overrides` (
              `placeId` TEXT NOT NULL,
              `name` TEXT NOT NULL,
              `nameThai` TEXT NOT NULL,
              `category` TEXT NOT NULL,
              `description` TEXT NOT NULL,
              `latitude` REAL,
              `longitude` REAL,
              `primaryImageUrl` TEXT NOT NULL,
              `contactNo` TEXT NOT NULL,
              `socialMediaUrl` TEXT NOT NULL,
              `updatedAtMillis` INTEGER NOT NULL,
              PRIMARY KEY(`placeId`)
            )
            """.trimIndent()
          )
        }
      }

    private val MIGRATION_2_3 =
      object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE `custom_places` ADD COLUMN `galleryImageUrls` TEXT NOT NULL DEFAULT ''"
          )
          db.execSQL(
            "ALTER TABLE `place_overrides` ADD COLUMN `galleryImageUrls` TEXT NOT NULL DEFAULT ''"
          )
        }
      }

    fun getInstance(context: Context): AppDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "koh_yao_noi_guide.db",
              )
              .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
              .build()
              .also { instance = it }
        }
    }
  }
}
