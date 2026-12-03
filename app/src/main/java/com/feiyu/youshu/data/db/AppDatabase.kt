package com.feiyu.youshu.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.migration.Migration
import androidx.room.TypeConverters
import com.feiyu.youshu.domain.Entry
import com.feiyu.youshu.domain.Occasion

@Database(
    entities = [Entry::class, Occasion::class],
    version = 2,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun entryDao(): EntryDao
    abstract fun occasionDao(): OccasionDao

    companion object {
        /** v1 → v2：新增事由表，并补种内置事由 */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `occasions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `built_in` INTEGER NOT NULL DEFAULT 0,
                        `sort_order` INTEGER NOT NULL DEFAULT 100
                    )
                    """.trimIndent()
                )
                val presets = listOf("结婚", "满月", "乔迁", "寿宴", "升学", "白事", "压岁", "节日")
                presets.forEachIndexed { index, name ->
                    db.execSQL(
                        "INSERT INTO occasions (name, built_in, sort_order) VALUES (?, 1, ?)",
                        arrayOf<Any>(name, index),
                    )
                }
            }
        }
    }
}
