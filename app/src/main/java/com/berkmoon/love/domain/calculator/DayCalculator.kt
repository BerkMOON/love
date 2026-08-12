package com.berkmoon.love.domain.calculator

import com.berkmoon.love.domain.model.DayCountResult
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

object DayCalculator {

    fun today(zoneId: ZoneId = ZoneId.systemDefault()): LocalDate = LocalDate.now(zoneId)

    fun dayCount(
        date: LocalDate,
        today: LocalDate = today()
    ): DayCountResult {
        return if (!today.isBefore(date)) {
            DayCountResult.Passed(ChronoUnit.DAYS.between(date, today))
        } else {
            DayCountResult.Upcoming(ChronoUnit.DAYS.between(today, date))
        }
    }

    /**
     * Days until the next annual anniversary.
     * Feb 29 on non-leap years maps to Feb 28.
     */
    fun daysToNextAnnual(
        date: LocalDate,
        today: LocalDate = today()
    ): Long {
        var next = safeDate(today.year, date.monthValue, date.dayOfMonth)
        if (!next.isAfter(today)) {
            next = safeDate(today.year + 1, date.monthValue, date.dayOfMonth)
        }
        return ChronoUnit.DAYS.between(today, next)
    }

    private fun safeDate(year: Int, month: Int, dayOfMonth: Int): LocalDate {
        val length = LocalDate.of(year, month, 1).lengthOfMonth()
        val day = dayOfMonth.coerceAtMost(length)
        return LocalDate.of(year, month, day)
    }
}
