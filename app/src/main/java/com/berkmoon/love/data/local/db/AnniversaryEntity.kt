package com.berkmoon.love.data.local.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "anniversaries",
    indices = [Index(value = ["dateEpochDay"])]
)
data class AnniversaryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dateEpochDay: Long,
    val type: String,
    val isPrimaryMeet: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)
