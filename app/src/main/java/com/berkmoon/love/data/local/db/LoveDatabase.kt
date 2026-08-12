package com.berkmoon.love.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.berkmoon.love.domain.model.AnniversaryType
import java.time.LocalDate

@Database(
    entities = [AnniversaryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LoveDatabase : RoomDatabase() {
    abstract fun anniversaryDao(): AnniversaryDao

    companion object {
        const val NAME = "love.db"

        fun seedCallback(): Callback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                val now = System.currentTimeMillis()
                val seeds = listOf(
                    Seed("相识纪念日", LocalDate.of(2024, 6, 8), AnniversaryType.MEET, true),
                    Seed("订婚纪念日", LocalDate.of(2025, 5, 2), AnniversaryType.ENGAGE, false),
                    Seed("结婚纪念日", LocalDate.of(2026, 2, 14), AnniversaryType.MARRY, false)
                )
                seeds.forEach { seed ->
                    db.execSQL(
                        """
                        INSERT INTO anniversaries (title, dateEpochDay, type, isPrimaryMeet, createdAt, updatedAt)
                        VALUES (?, ?, ?, ?, ?, ?)
                        """.trimIndent(),
                        arrayOf(
                            seed.title,
                            seed.date.toEpochDay(),
                            seed.type.name,
                            if (seed.primary) 1 else 0,
                            now,
                            now
                        )
                    )
                }
            }
        }

        private data class Seed(
            val title: String,
            val date: LocalDate,
            val type: AnniversaryType,
            val primary: Boolean
        )
    }
}
