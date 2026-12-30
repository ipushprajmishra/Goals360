package com.kalend.app

import com.kalend.app.data.DailyRecord
import com.kalend.app.data.Habit
import com.kalend.app.data.HabitCategory
import com.kalend.app.data.KalendAnalytics
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class KalendAnalyticsTest {

    @Test
    fun streakCalculationCountsConsecutiveDays() {
        val today = LocalDate.of(2026, 12, 30)
        val habitId = "habit_read"
        val records = mapOf(
            "2026-12-28" to DailyRecord("2026-12-28", setOf(habitId)),
            "2026-12-29" to DailyRecord("2026-12-29", setOf(habitId)),
            "2026-12-30" to DailyRecord("2026-12-30", setOf(habitId))
        )

        assertEquals(3, KalendAnalytics.calculateCurrentStreak(habitId, records, today))
        assertEquals(3, KalendAnalytics.calculateBestStreak(habitId, records))
    }

    @Test
    fun daysRemainingCalculatesBackwardCountdown() {
        val today = LocalDate.of(2026, 12, 30)
        assertEquals(32L, KalendAnalytics.daysRemaining("2027-01-31", today))
        assertEquals(0L, KalendAnalytics.daysRemaining("2026-12-30", today))
        assertEquals(-2L, KalendAnalytics.daysRemaining("2026-12-28", today))
    }

    @Test
    fun monthlyStatsSummarizesCheckInsAndPerfectDays() {
        val month = YearMonth.of(2026, 12)
        val today = LocalDate.of(2026, 12, 2)
        val habits = listOf(
            Habit("h1", "Read", category = HabitCategory.MIND, createdDateIso = "2026-12-01"),
            Habit("h2", "Gym", category = HabitCategory.FITNESS, createdDateIso = "2026-12-01")
        )
        val records = mapOf(
            "2026-12-01" to DailyRecord("2026-12-01", setOf("h1", "h2"), waterGlasses = 5),
            "2026-12-02" to DailyRecord("2026-12-02", setOf("h1"), waterGlasses = 3)
        )

        val stats = KalendAnalytics.monthlyStats(month, habits, records, today)
        assertEquals(3, stats.totalCheckIns)
        assertEquals(2, stats.activeDays)
        assertEquals(1, stats.perfectDays)
        assertEquals(75, stats.completionRatePercent)
        assertEquals(8, stats.totalWaterGlasses)
    }
}
