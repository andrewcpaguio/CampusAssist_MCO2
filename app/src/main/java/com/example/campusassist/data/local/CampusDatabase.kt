package com.example.campusassist.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Migration from version 1 to 2 (maintains schema compatibility).
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Version 1 to 2 migration
    }
}

/**
 * Migration from version 2 to 3 adding tables for staff overrides and audit logs.
 */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `office_hours_override` (`officeId` TEXT NOT NULL, `opensAt` TEXT, `closesAt` TEXT, `note` TEXT, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`officeId`))")
        db.execSQL("CREATE TABLE IF NOT EXISTS `hotline_number_override` (`hotlineId` TEXT NOT NULL, `numbers` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`hotlineId`))")
        db.execSQL("CREATE TABLE IF NOT EXISTS `audit_log` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `timestamp` INTEGER NOT NULL, `action` TEXT NOT NULL, `target` TEXT NOT NULL, `oldValue` TEXT NOT NULL, `newValue` TEXT NOT NULL)")
    }
}

/**
 * Room database abstract class defining entities, version number (3), and singleton instance creation.
 */
@Database(
    entities = [
        PinnedOfficeEntity::class,
        CheckedRequirementEntity::class,
        RecentSearchEntity::class,
        OfficeHoursOverrideEntity::class,
        HotlineOverrideEntity::class,
        AuditLogEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class CampusDatabase : RoomDatabase() {

    abstract fun campusDao(): CampusDao

    companion object {
        @Volatile
        private var instance: CampusDatabase? = null

        // [LOGIC] Thread-safe singleton database builder with migrations.
        fun getDatabase(context: Context): CampusDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context.applicationContext, CampusDatabase::class.java, "campus_assist.db")
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { instance = it }
            }
    }
}
