package com.kalend.app.data

import kotlinx.serialization.Serializable

@Serializable
enum class HabitCategory(val label: String) {
    HEALTH("Health"),
    FITNESS("Fitness"),
    STUDY("Study"),
    MIND("Mindfulness"),
    WATER("Hydration"),
    CUSTOM("Personal")
}

@Serializable
data class Habit(
    val id: String,
    val title: String,
    val detail: String = "",
    val category: HabitCategory = HabitCategory.CUSTOM,
    val isWaterLinked: Boolean = false,
    val createdDateIso: String
)

@Serializable
data class GoalCountdown(
    val id: String,
    val title: String,
    val targetDateIso: String,
    val createdDateIso: String,
    val note: String = "",
    val isCompleted: Boolean = false,
    val completedDateIso: String? = null
)

@Serializable
data class DailyRecord(
    val dateIso: String,
    val completedHabitIds: Set<String> = emptySet(),
    val waterGlasses: Int = 0,
    val waterGoal: Int = 5,
    val journalNote: String = ""
)

@Serializable
data class KalendState(
    val habits: List<Habit> = emptyList(),
    val goals: List<GoalCountdown> = emptyList(),
    val dailyRecords: Map<String, DailyRecord> = emptyMap(),
    val waterDailyGoal: Int = 5,
    val hasInitialized: Boolean = false
)

data class MonthlyStats(
    val totalCheckIns: Int,
    val activeDays: Int,
    val perfectDays: Int,
    val completionRatePercent: Int,
    val totalWaterGlasses: Int
)
