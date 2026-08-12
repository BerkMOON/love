package com.berkmoon.love.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AnniversaryDao {

    @Query("SELECT * FROM anniversaries ORDER BY dateEpochDay ASC, id ASC")
    fun observeAll(): Flow<List<AnniversaryEntity>>

    @Query("SELECT * FROM anniversaries ORDER BY dateEpochDay ASC, id ASC")
    suspend fun getAll(): List<AnniversaryEntity>

    @Query("SELECT * FROM anniversaries WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): AnniversaryEntity?

    @Query("SELECT * FROM anniversaries WHERE isPrimaryMeet = 1 LIMIT 1")
    suspend fun getPrimaryMeet(): AnniversaryEntity?

    @Query("SELECT * FROM anniversaries WHERE title = :title LIMIT 1")
    suspend fun getByTitle(title: String): AnniversaryEntity?

    @Query("SELECT * FROM anniversaries ORDER BY dateEpochDay ASC, id ASC LIMIT 1")
    suspend fun getEarliest(): AnniversaryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AnniversaryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<AnniversaryEntity>)

    @Update
    suspend fun update(entity: AnniversaryEntity)

    @Query("DELETE FROM anniversaries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE anniversaries SET isPrimaryMeet = 0 WHERE isPrimaryMeet = 1")
    suspend fun clearPrimaryMeet()

    @Query("UPDATE anniversaries SET isPrimaryMeet = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun markPrimary(id: Long, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM anniversaries")
    suspend fun count(): Int

    @Transaction
    suspend fun setPrimaryMeet(id: Long, updatedAt: Long) {
        clearPrimaryMeet()
        markPrimary(id, updatedAt)
    }
}
