package com.example.dailyzen.core.database

import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.dailyzen.domain.model.FocusTag

/**
 * Migration registry and database initialization callbacks for [DailyZenDatabase].
 *
 * Migration policy:
 * - Schema JSON files are exported to `app/schemas/` for every database version.
 * - All future schema changes (v1 -> v2, etc.) MUST provide an explicit forward [Migration]
 *   registered in [ALL_MIGRATIONS]; `fallbackToDestructiveMigration()` is intentionally NOT used
 *   so user records are preserved across app upgrades.
 */
object DatabaseMigrations {
    val ALL_MIGRATIONS: Array<Migration> = emptyArray()

    /**
     * Seeds only the default focus category tags on initial database creation.
     * Never seeds prototype/sample activity history.
     */
    class DefaultFocusTagsCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            val now = System.currentTimeMillis()
            FocusTag.DEFAULT_TAG_NAMES.forEachIndexed { index, name ->
                val orderOffset = FocusTag.DEFAULT_TAG_NAMES.size - index
                db.execSQL(
                    "INSERT OR IGNORE INTO focus_tags " +
                        "(name, color_token, is_default, last_used_at_millis, created_at_millis) " +
                        "VALUES (?, 'focus', 1, ?, ?)",
                    arrayOf<Any>(name, orderOffset.toLong(), now)
                )
            }
        }
    }
}
