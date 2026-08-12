package com.berkmoon.love.domain.usecase

import com.berkmoon.love.data.local.image.BackgroundImageStore
import com.berkmoon.love.data.repo.AnniversaryRepository
import com.berkmoon.love.data.repo.DeleteResult
import com.berkmoon.love.data.repo.SettingsRepository
import com.berkmoon.love.domain.calculator.DayCalculator
import com.berkmoon.love.domain.model.AnniversaryType
import com.berkmoon.love.domain.model.AnniversaryUiModel
import com.berkmoon.love.domain.model.AppSettings
import com.berkmoon.love.domain.model.HomeState
import com.berkmoon.love.widget.WidgetUpdater
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class ObserveHomeUseCase @Inject constructor(
    private val anniversaryRepository: AnniversaryRepository,
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): Flow<HomeState> = combine(
        anniversaryRepository.observeAll(),
        settingsRepository.observe()
    ) { list, settings ->
        val today = DayCalculator.today()
        val items = list.map { anniversary ->
            AnniversaryUiModel(
                anniversary = anniversary,
                dayCount = DayCalculator.dayCount(anniversary.date, today),
                daysToNextAnniversary = DayCalculator.daysToNextAnnual(anniversary.date, today)
            )
        }
        val primary = resolvePrimary(list, settings)
        val primaryCount = primary?.let { DayCalculator.dayCount(it.date, today) }
        HomeState(
            primaryTitle = primary?.title ?: "相识纪念日",
            primaryDayCount = primaryCount,
            items = items,
            backgroundPath = settings.backgroundImagePath,
            isLoading = false,
            isEmpty = items.isEmpty()
        )
    }

    private fun resolvePrimary(
        list: List<com.berkmoon.love.domain.model.Anniversary>,
        settings: AppSettings
    ): com.berkmoon.love.domain.model.Anniversary? {
        settings.widgetAnniversaryId?.let { id ->
            list.firstOrNull { it.id == id }?.let { return it }
        }
        list.firstOrNull { it.isPrimaryMeet }?.let { return it }
        list.firstOrNull { it.title == "相识纪念日" }?.let { return it }
        return list.minByOrNull { it.date }
    }
}

class AddAnniversaryUseCase @Inject constructor(
    private val repository: AnniversaryRepository,
    private val widgetUpdater: WidgetUpdater
) {
    suspend operator fun invoke(title: String, date: LocalDate): Result<Long> {
        val trimmed = title.trim()
        if (trimmed.isEmpty() || trimmed.length > 20) {
            return Result.failure(IllegalArgumentException("名称需为 1–20 字"))
        }
        return runCatching {
            val id = repository.add(trimmed, date, AnniversaryType.CUSTOM)
            widgetUpdater.refreshAll()
            id
        }
    }
}

class UpdateAnniversaryUseCase @Inject constructor(
    private val repository: AnniversaryRepository,
    private val widgetUpdater: WidgetUpdater
) {
    suspend operator fun invoke(id: Long, title: String, date: LocalDate): Result<Unit> {
        val trimmed = title.trim()
        if (trimmed.isEmpty() || trimmed.length > 20) {
            return Result.failure(IllegalArgumentException("名称需为 1–20 字"))
        }
        return runCatching {
            repository.update(id, trimmed, date)
            widgetUpdater.refreshAll()
        }
    }
}

class DeleteAnniversaryUseCase @Inject constructor(
    private val repository: AnniversaryRepository,
    private val widgetUpdater: WidgetUpdater
) {
    suspend operator fun invoke(id: Long): Result<DeleteResult> = runCatching {
        val result = repository.delete(id)
        widgetUpdater.refreshAll()
        result
    }
}

class SetBackgroundUseCase @Inject constructor(
    private val imageStore: BackgroundImageStore,
    private val settingsRepository: SettingsRepository,
    private val widgetUpdater: WidgetUpdater
) {
    suspend fun fromUri(uri: android.net.Uri): Result<String> = runCatching {
        val path = imageStore.importFromUri(uri)
        settingsRepository.setBackgroundPath(path)
        widgetUpdater.refreshAll()
        path
    }

    suspend fun clear(): Result<Unit> = runCatching {
        imageStore.clear()
        settingsRepository.setBackgroundPath(null)
        widgetUpdater.refreshAll()
    }
}

class CompleteOnboardingUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke() {
        settingsRepository.setOnboardingShown(true)
    }
}

class ObserveOnboardingUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): Flow<Boolean> =
        settingsRepository.observe().map { it.onboardingShown }
}
