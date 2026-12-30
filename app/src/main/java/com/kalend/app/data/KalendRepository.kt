package com.kalend.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import java.util.UUID

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kalend_notebook")

class KalendRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val stateKey = stringPreferencesKey("kalend_state_json")

    val stateFlow: Flow<KalendState> = context.dataStore.data.map { prefs ->
        val raw = prefs[stateKey]
        if (raw.isNullOrBlank()) {
            defaultInitialState(LocalDate.now())
        } else {
            runCatching { json.decodeFromString<KalendState>(raw) }
                .getOrElse { defaultInitialState(LocalDate.now()) }
        }
    }

    suspend fun saveState(state: KalendState) {
        val encoded = json.encodeToString(state)
        context.dataStore.edit { prefs ->
            prefs[stateKey] = encoded
        }
    }

    companion object {
        fun defaultInitialState(today: LocalDate): KalendState {
            val todayIso = today.toString()
            val waterHabitId = "habit_water_daily"
            val nextJan31 = LocalDate.of(
                if (today.monthValue == 1 && today.dayOfMonth <= 31) today.year else today.year + 1,
                1,
                31
            )

            val defaultHabits = listOf(
                Habit(
                    id = "habit_read",
                    title = "Read 10 mins",
                    detail = "Non-fiction or technical book",
                    category = HabitCategory.MIND,
                    createdDateIso = todayIso
                ),
                Habit(
                    id = "habit_gym",
                    title = "Gym workout",
                    detail = "Strength & mobility",
                    category = HabitCategory.FITNESS,
                    createdDateIso = todayIso
                ),
                Habit(
                    id = "habit_walk",
                    title = "Evening walk",
                    detail = "20 mins outdoors",
                    category = HabitCategory.HEALTH,
                    createdDateIso = todayIso
                ),
                Habit(
                    id = "habit_study",
                    title = "Focused study",
                    detail = "Deep work block",
                    category = HabitCategory.STUDY,
                    createdDateIso = todayIso
                ),
                Habit(
                    id = waterHabitId,
                    title = "Drink 5 glasses of water",
                    detail = "Auto-completes with Water Tracker",
                    category = HabitCategory.WATER,
                    isWaterLinked = true,
                    createdDateIso = todayIso
                )
            )

            val defaultGoals = listOf(
                GoalCountdown(
                    id = UUID.randomUUID().toString(),
                    title = "Learn AWS",
                    targetDateIso = nextJan31.toString(),
                    createdDateIso = todayIso,
                    note = "Complete Solutions Architect prep & hands-on labs"
                )
            )

            return KalendState(
                habits = defaultHabits,
                goals = defaultGoals,
                dailyRecords = emptyMap(),
                waterDailyGoal = 5,
                hasInitialized = true
            )
        }
    }
}

object KalendAnalytics {

    fun calculateCurrentStreak(
        habitId: String,
        records: Map<String, DailyRecord>,
        today: LocalDate = LocalDate.now()
    ): Int {
        var streak = 0
        var cursor = today
        // Allow streak to continue if today isn't checked yet, as long as yesterday was checked
        val todayDone = records[cursor.toString()]?.completedHabitIds?.contains(habitId) == true
        if (!todayDone) {
            cursor = cursor.minusDays(1)
        }
        while (records[cursor.toString()]?.completedHabitIds?.contains(habitId) == true) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    fun calculateBestStreak(
        habitId: String,
        records: Map<String, DailyRecord>
    ): Int {
        val doneDates = records.values
            .filter { habitId in it.completedHabitIds }
            .mapNotNull { runCatching { LocalDate.parse(it.dateIso) }.getOrNull() }
            .sorted()

        if (doneDates.isEmpty()) return 0

        var best = 1
        var current = 1
        for (i in 1 until doneDates.size) {
            if (doneDates[i] == doneDates[i - 1].plusDays(1)) {
                current++
                if (current > best) best = current
            } else if (doneDates[i] != doneDates[i - 1]) {
                current = 1
            }
        }
        return best
    }

    fun daysRemaining(targetDateIso: String, today: LocalDate = LocalDate.now()): Long {
        val target = runCatching { LocalDate.parse(targetDateIso) }.getOrNull() ?: return 0L
        return ChronoUnit.DAYS.between(today, target)
    }

    fun goalProgressFraction(
        createdDateIso: String,
        targetDateIso: String,
        today: LocalDate = LocalDate.now()
    ): Float {
        val start = runCatching { LocalDate.parse(createdDateIso) }.getOrNull() ?: return 0f
        val end = runCatching { LocalDate.parse(targetDateIso) }.getOrNull() ?: return 1f
        val totalDays = ChronoUnit.DAYS.between(start, end).coerceAtLeast(1L)
        val elapsed = ChronoUnit.DAYS.between(start, today).coerceIn(0L, totalDays)
        return (elapsed.toFloat() / totalDays.toFloat()).coerceIn(0f, 1f)
    }

    fun monthlyStats(
        month: YearMonth,
        habits: List<Habit>,
        records: Map<String, DailyRecord>,
        today: LocalDate = LocalDate.now()
    ): MonthlyStats {
        if (habits.isEmpty()) {
            return MonthlyStats(0, 0, 0, 0, 0)
        }
        val habitIds = habits.map { it.id }.toSet()
        val daysInMonth = month.lengthOfMonth()
        var totalCheckIns = 0
        var activeDays = 0
        var perfectDays = 0
        var totalWater = 0

        for (day in 1..daysInMonth) {
            val date = month.atDay(day)
            val record = records[date.toString()] ?: continue
            val validCompleted = record.completedHabitIds.count { it in habitIds }
            totalCheckIns += validCompleted
            totalWater += record.waterGlasses
            if (validCompleted > 0) activeDays++
            if (validCompleted >= habitIds.size) perfectDays++
        }

        val elapsedDaysInMonth = when {
            month.isBefore(YearMonth.from(today)) -> daysInMonth
            month == YearMonth.from(today) -> today.dayOfMonth
            else -> 0
        }
        val possibleCheckIns = (elapsedDaysInMonth * habitIds.size).coerceAtLeast(1)
        val rate = if (elapsedDaysInMonth == 0) 0 else ((totalCheckIns * 100f) / possibleCheckIns).toInt().coerceIn(0, 100)

        return MonthlyStats(
            totalCheckIns = totalCheckIns,
            activeDays = activeDays,
            perfectDays = perfectDays,
            completionRatePercent = rate,
            totalWaterGlasses = totalWater
        )
    }
}
