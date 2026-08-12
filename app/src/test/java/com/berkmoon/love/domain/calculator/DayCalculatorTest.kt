package com.berkmoon.love.domain.calculator

import com.berkmoon.love.domain.model.DayCountResult
import com.google.common.truth.Truth.assertThat
import java.time.LocalDate
import org.junit.Test

class DayCalculatorTest {

    @Test
    fun passedDays_sameDay_isZero() {
        val date = LocalDate.of(2024, 6, 8)
        val result = DayCalculator.dayCount(date, date)
        assertThat(result).isEqualTo(DayCountResult.Passed(0))
    }

    @Test
    fun passedDays_knownMeetDate() {
        val meet = LocalDate.of(2024, 6, 8)
        val today = LocalDate.of(2026, 8, 12)
        val result = DayCalculator.dayCount(meet, today)
        assertThat(result).isEqualTo(DayCountResult.Passed(795))
    }

    @Test
    fun upcomingFutureDate_noNegative() {
        val future = LocalDate.of(2026, 2, 14)
        val today = LocalDate.of(2025, 12, 1)
        val result = DayCalculator.dayCount(future, today)
        assertThat(result).isInstanceOf(DayCountResult.Upcoming::class.java)
        val days = (result as DayCountResult.Upcoming).days
        assertThat(days).isEqualTo(75)
        assertThat(days).isAtLeast(0)
    }

    @Test
    fun nextAnnual_afterBirthdayThisYear() {
        val date = LocalDate.of(2024, 6, 8)
        val today = LocalDate.of(2026, 8, 12)
        val days = DayCalculator.daysToNextAnnual(date, today)
        // next is 2027-06-08
        assertThat(days).isEqualTo(
            java.time.temporal.ChronoUnit.DAYS.between(
                today,
                LocalDate.of(2027, 6, 8)
            )
        )
    }

    @Test
    fun nextAnnual_beforeBirthdayThisYear() {
        val date = LocalDate.of(2024, 6, 8)
        val today = LocalDate.of(2026, 3, 1)
        val days = DayCalculator.daysToNextAnnual(date, today)
        assertThat(days).isEqualTo(
            java.time.temporal.ChronoUnit.DAYS.between(
                today,
                LocalDate.of(2026, 6, 8)
            )
        )
    }

    @Test
    fun leapDay_mapsToFeb28OnNonLeapYear() {
        val leap = LocalDate.of(2020, 2, 29)
        val today = LocalDate.of(2023, 2, 28)
        val days = DayCalculator.daysToNextAnnual(leap, today)
        // next annual from 2023-02-28 when already on mapped day -> 2024-02-29
        assertThat(days).isEqualTo(
            java.time.temporal.ChronoUnit.DAYS.between(
                today,
                LocalDate.of(2024, 2, 29)
            )
        )
    }
}
