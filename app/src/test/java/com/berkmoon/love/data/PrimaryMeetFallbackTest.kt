package com.berkmoon.love.data

import com.berkmoon.love.domain.model.Anniversary
import com.berkmoon.love.domain.model.AnniversaryType
import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Pure-logic coverage for primary-meet fallback rules used by repository.
 */
class PrimaryMeetFallbackTest {

    private fun item(
        id: Long,
        title: String,
        date: LocalDate,
        primary: Boolean = false
    ) = Anniversary(
        id = id,
        title = title,
        date = date,
        type = AnniversaryType.CUSTOM,
        isPrimaryMeet = primary,
        createdAt = Instant.EPOCH,
        updatedAt = Instant.EPOCH
    )

    private fun resolve(
        list: List<Anniversary>,
        widgetId: Long?
    ): Anniversary? {
        widgetId?.let { id -> list.firstOrNull { it.id == id }?.let { return it } }
        list.firstOrNull { it.isPrimaryMeet }?.let { return it }
        list.firstOrNull { it.title == "相识纪念日" }?.let { return it }
        return list.minByOrNull { it.date }
    }

    @Test
    fun prefersWidgetId() {
        val list = listOf(
            item(1, "相识纪念日", LocalDate.of(2024, 6, 8), true),
            item(2, "自定义", LocalDate.of(2023, 1, 1))
        )
        assertEquals(2L, resolve(list, 2L)?.id)
    }

    @Test
    fun fallsBackToPrimaryFlag() {
        val list = listOf(
            item(1, "相识纪念日", LocalDate.of(2024, 6, 8), true),
            item(2, "自定义", LocalDate.of(2023, 1, 1))
        )
        assertEquals(1L, resolve(list, null)?.id)
    }

    @Test
    fun fallsBackToTitleThenEarliest() {
        val list = listOf(
            item(2, "自定义早", LocalDate.of(2020, 1, 1)),
            item(3, "相识纪念日", LocalDate.of(2024, 6, 8))
        )
        assertEquals(3L, resolve(list, 99L)?.id)

        val withoutTitle = listOf(
            item(2, "自定义早", LocalDate.of(2020, 1, 1)),
            item(4, "另一天", LocalDate.of(2021, 1, 1))
        )
        assertEquals(2L, resolve(withoutTitle, null)?.id)
    }

    @Test
    fun emptyList_returnsNull() {
        assertNull(resolve(emptyList(), null))
    }
}
