package com.berkmoon.love.data.repo

import com.berkmoon.love.data.local.db.AnniversaryDao
import com.berkmoon.love.data.local.db.AnniversaryEntity
import com.berkmoon.love.data.local.datastore.SettingsDataSource
import com.berkmoon.love.domain.model.Anniversary
import com.berkmoon.love.domain.model.AnniversaryType
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

interface AnniversaryRepository {
    fun observeAll(): Flow<List<Anniversary>>
    suspend fun getById(id: Long): Anniversary?
    suspend fun add(title: String, date: LocalDate, type: AnniversaryType = AnniversaryType.CUSTOM): Long
    suspend fun update(id: Long, title: String, date: LocalDate)
    suspend fun delete(id: Long): DeleteResult
    suspend fun setPrimaryMeet(id: Long)
    suspend fun resolveWidgetSource(): Anniversary?
}

data class DeleteResult(
    val deletedTitle: String,
    val newPrimary: Anniversary?,
    val fallbackMessage: String?
)

@Singleton
class AnniversaryRepositoryImpl @Inject constructor(
    private val dao: AnniversaryDao,
    private val settings: SettingsDataSource
) : AnniversaryRepository {

    override fun observeAll(): Flow<List<Anniversary>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: Long): Anniversary? =
        dao.getById(id)?.toDomain()

    override suspend fun add(title: String, date: LocalDate, type: AnniversaryType): Long {
        val now = System.currentTimeMillis()
        val isFirst = dao.count() == 0
        val id = dao.insert(
            AnniversaryEntity(
                title = title.trim(),
                dateEpochDay = date.toEpochDay(),
                type = type.name,
                isPrimaryMeet = isFirst,
                createdAt = now,
                updatedAt = now
            )
        )
        if (isFirst) {
            settings.setWidgetAnniversaryId(id)
        }
        return id
    }

    override suspend fun update(id: Long, title: String, date: LocalDate) {
        val existing = dao.getById(id) ?: return
        dao.update(
            existing.copy(
                title = title.trim(),
                dateEpochDay = date.toEpochDay(),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun delete(id: Long): DeleteResult {
        val existing = dao.getById(id) ?: return DeleteResult("", null, null)
        val wasPrimary = existing.isPrimaryMeet
        val settingsSnapshot = settings.settings.first()
        val wasWidgetSource = settingsSnapshot.widgetAnniversaryId == id

        dao.deleteById(id)

        var fallbackMessage: String? = null
        var newPrimary: Anniversary? = null

        if (wasPrimary || wasWidgetSource) {
            newPrimary = resolveAndPersistPrimary()
            if (newPrimary != null) {
                fallbackMessage = "已改用「${newPrimary.title}」作为天数来源"
            }
        }

        return DeleteResult(
            deletedTitle = existing.title,
            newPrimary = newPrimary,
            fallbackMessage = fallbackMessage
        )
    }

    override suspend fun setPrimaryMeet(id: Long) {
        dao.setPrimaryMeet(id, System.currentTimeMillis())
        settings.setWidgetAnniversaryId(id)
    }

    override suspend fun resolveWidgetSource(): Anniversary? {
        val widgetId = settings.settings.first().widgetAnniversaryId
        if (widgetId != null) {
            dao.getById(widgetId)?.let { return it.toDomain() }
        }
        return resolveAndPersistPrimary()
    }

    private suspend fun resolveAndPersistPrimary(): Anniversary? {
        dao.getPrimaryMeet()?.let {
            settings.setWidgetAnniversaryId(it.id)
            return it.toDomain()
        }

        dao.getByTitle("相识纪念日")?.let {
            dao.setPrimaryMeet(it.id, System.currentTimeMillis())
            settings.setWidgetAnniversaryId(it.id)
            return it.toDomain().copy(isPrimaryMeet = true)
        }

        dao.getEarliest()?.let {
            dao.setPrimaryMeet(it.id, System.currentTimeMillis())
            settings.setWidgetAnniversaryId(it.id)
            return it.toDomain().copy(isPrimaryMeet = true)
        }

        settings.setWidgetAnniversaryId(null)
        return null
    }
}

fun AnniversaryEntity.toDomain(): Anniversary = Anniversary(
    id = id,
    title = title,
    date = LocalDate.ofEpochDay(dateEpochDay),
    type = runCatching { AnniversaryType.valueOf(type) }.getOrDefault(AnniversaryType.CUSTOM),
    isPrimaryMeet = isPrimaryMeet,
    createdAt = Instant.ofEpochMilli(createdAt),
    updatedAt = Instant.ofEpochMilli(updatedAt)
)
