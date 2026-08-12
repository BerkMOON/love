package com.berkmoon.love.data.repo

import com.berkmoon.love.data.local.datastore.SettingsDataSource
import com.berkmoon.love.domain.model.AppSettings
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

interface SettingsRepository {
    fun observe(): Flow<AppSettings>
    suspend fun get(): AppSettings
    suspend fun setBackgroundPath(path: String?)
    suspend fun setWidgetAnniversaryId(id: Long?)
    suspend fun setOnboardingShown(shown: Boolean)
}

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataSource: SettingsDataSource
) : SettingsRepository {
    override fun observe(): Flow<AppSettings> = dataSource.settings
    override suspend fun get(): AppSettings = dataSource.settings.first()
    override suspend fun setBackgroundPath(path: String?) = dataSource.setBackgroundPath(path)
    override suspend fun setWidgetAnniversaryId(id: Long?) = dataSource.setWidgetAnniversaryId(id)
    override suspend fun setOnboardingShown(shown: Boolean) = dataSource.setOnboardingShown(shown)
}
