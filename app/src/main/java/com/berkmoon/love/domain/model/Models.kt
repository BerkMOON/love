package com.berkmoon.love.domain.model

import java.time.Instant
import java.time.LocalDate

enum class AnniversaryType {
    MEET,
    ENGAGE,
    MARRY,
    CUSTOM
}

data class Anniversary(
    val id: Long,
    val title: String,
    val date: LocalDate,
    val type: AnniversaryType = AnniversaryType.CUSTOM,
    val isPrimaryMeet: Boolean = false,
    val createdAt: Instant,
    val updatedAt: Instant
)

sealed class DayCountResult {
    data class Passed(val days: Long) : DayCountResult()
    data class Upcoming(val days: Long) : DayCountResult()
}

data class AnniversaryUiModel(
    val anniversary: Anniversary,
    val dayCount: DayCountResult,
    val daysToNextAnniversary: Long?
)

data class AppSettings(
    val backgroundImagePath: String? = null,
    val widgetAnniversaryId: Long? = null,
    val onboardingShown: Boolean = false
)

data class HomeState(
    val brandTitle: String = "夫妻纪念日",
    val primaryTitle: String = "相识纪念日",
    val primaryDayCount: DayCountResult? = null,
    val items: List<AnniversaryUiModel> = emptyList(),
    val backgroundPath: String? = null,
    val message: String? = null,
    val isLoading: Boolean = true,
    val isEmpty: Boolean = false
)
