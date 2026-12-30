package com.kalend.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kalend.app.data.DailyRecord
import com.kalend.app.data.GoalCountdown
import com.kalend.app.data.Habit
import com.kalend.app.data.HabitCategory
import com.kalend.app.data.KalendRepository
import com.kalend.app.data.KalendState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

class KalendViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = KalendRepository(application.applicationContext)

    val state: StateFlow<KalendState> = repository.stateFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = KalendRepository.defaultInitialState(LocalDate.now())
    )

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _selectedMonth = MutableStateFlow(YearMonth.now())
    val selectedMonth: StateFlow<YearMonth> = _selectedMonth.asStateFlow()

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        _selectedMonth.value = YearMonth.from(date)
    }

    fun changeMonth(deltaMonths: Long) {
        _selectedMonth.value = _selectedMonth.value.plusMonths(deltaMonths)
    }

    private fun updateState(transform: (KalendState) -> KalendState) {
        viewModelScope.launch {
            val next = transform(state.value)
            repository.saveState(next)
        }
    }

    // --- Habits CRUD & Daily Toggle ---

    fun toggleHabitForDate(habitId: String, date: LocalDate = _selectedDate.value) {
        val dateIso = date.toString()
        updateState { current ->
            val record = current.dailyRecords[dateIso] ?: DailyRecord(
                dateIso = dateIso,
                waterGoal = current.waterDailyGoal
            )
            val updatedSet = record.completedHabitIds.toMutableSet()
            if (habitId in updatedSet) {
                updatedSet.remove(habitId)
            } else {
                updatedSet.add(habitId)
            }
            val updatedRecord = record.copy(completedHabitIds = updatedSet)
            current.copy(dailyRecords = current.dailyRecords + (dateIso to updatedRecord))
        }
    }

    fun addHabit(title: String, detail: String, category: HabitCategory) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        updateState { current ->
            val newHabit = Habit(
                id = "habit_${UUID.randomUUID()}",
                title = trimmed,
                detail = detail.trim(),
                category = category,
                isWaterLinked = category == HabitCategory.WATER && current.habits.none { it.isWaterLinked },
                createdDateIso = LocalDate.now().toString()
            )
            current.copy(habits = current.habits + newHabit)
        }
    }

    fun updateHabit(habitId: String, title: String, detail: String, category: HabitCategory) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        updateState { current ->
            val updatedHabits = current.habits.map { habit ->
                if (habit.id == habitId) {
                    habit.copy(title = trimmed, detail = detail.trim(), category = category)
                } else {
                    habit
                }
            }
            current.copy(habits = updatedHabits)
        }
    }

    fun deleteHabit(habitId: String) {
        updateState { current ->
            val updatedHabits = current.habits.filterNot { it.id == habitId }
            val updatedRecords = current.dailyRecords.mapValues { (_, record) ->
                record.copy(completedHabitIds = record.completedHabitIds - habitId)
            }
            current.copy(habits = updatedHabits, dailyRecords = updatedRecords)
        }
    }

    // --- Water Tracker (1-click +1 glass, auto-completes linked Water habit) ---

    fun addWaterGlass(date: LocalDate = _selectedDate.value) {
        adjustWaterGlasses(delta = 1, date = date)
    }

    fun removeWaterGlass(date: LocalDate = _selectedDate.value) {
        adjustWaterGlasses(delta = -1, date = date)
    }

    private fun adjustWaterGlasses(delta: Int, date: LocalDate) {
        val dateIso = date.toString()
        updateState { current ->
            val record = current.dailyRecords[dateIso] ?: DailyRecord(
                dateIso = dateIso,
                waterGoal = current.waterDailyGoal
            )
            val goal = current.waterDailyGoal.coerceAtLeast(1)
            val nextGlasses = (record.waterGlasses + delta).coerceAtLeast(0)
            val waterHabitIds = current.habits.filter { it.isWaterLinked }.map { it.id }.toSet()

            val updatedCompleted = record.completedHabitIds.toMutableSet()
            if (nextGlasses >= goal) {
                updatedCompleted.addAll(waterHabitIds)
            } else {
                updatedCompleted.removeAll(waterHabitIds)
            }

            val updatedRecord = record.copy(
                waterGlasses = nextGlasses,
                waterGoal = goal,
                completedHabitIds = updatedCompleted
            )
            current.copy(dailyRecords = current.dailyRecords + (dateIso to updatedRecord))
        }
    }

    fun updateWaterGoal(newGoal: Int) {
        val clamped = newGoal.coerceIn(1, 20)
        val todayIso = LocalDate.now().toString()
        updateState { current ->
            val waterHabitIds = current.habits.filter { it.isWaterLinked }.map { it.id }.toSet()
            val updatedHabits = current.habits.map { habit ->
                if (habit.isWaterLinked) {
                    habit.copy(title = "Drink $clamped glasses of water")
                } else {
                    habit
                }
            }
            val todayRecord = current.dailyRecords[todayIso]
            val updatedRecords = if (todayRecord != null) {
                val updatedCompleted = todayRecord.completedHabitIds.toMutableSet()
                if (todayRecord.waterGlasses >= clamped) {
                    updatedCompleted.addAll(waterHabitIds)
                } else {
                    updatedCompleted.removeAll(waterHabitIds)
                }
                current.dailyRecords + (todayIso to todayRecord.copy(
                    waterGoal = clamped,
                    completedHabitIds = updatedCompleted
                ))
            } else {
                current.dailyRecords
            }
            current.copy(
                waterDailyGoal = clamped,
                habits = updatedHabits,
                dailyRecords = updatedRecords
            )
        }
    }

    // --- Goal Countdowns (Time Until) ---

    fun addGoal(title: String, targetDate: LocalDate, note: String) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        updateState { current ->
            val goal = GoalCountdown(
                id = "goal_${UUID.randomUUID()}",
                title = trimmed,
                targetDateIso = targetDate.toString(),
                createdDateIso = LocalDate.now().toString(),
                note = note.trim()
            )
            current.copy(goals = current.goals + goal)
        }
    }

    fun updateGoal(goalId: String, title: String, targetDate: LocalDate, note: String) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        updateState { current ->
            val updated = current.goals.map { goal ->
                if (goal.id == goalId) {
                    goal.copy(
                        title = trimmed,
                        targetDateIso = targetDate.toString(),
                        note = note.trim()
                    )
                } else {
                    goal
                }
            }
            current.copy(goals = updated)
        }
    }

    fun toggleGoalCompleted(goalId: String) {
        val todayIso = LocalDate.now().toString()
        updateState { current ->
            val updated = current.goals.map { goal ->
                if (goal.id == goalId) {
                    val nextCompleted = !goal.isCompleted
                    goal.copy(
                        isCompleted = nextCompleted,
                        completedDateIso = if (nextCompleted) todayIso else null
                    )
                } else {
                    goal
                }
            }
            current.copy(goals = updated)
        }
    }

    fun deleteGoal(goalId: String) {
        updateState { current ->
            current.copy(goals = current.goals.filterNot { it.id == goalId })
        }
    }

    // --- Daily Journal Note (Kalend diary touch) ---

    fun updateJournalNote(note: String, date: LocalDate = _selectedDate.value) {
        val dateIso = date.toString()
        updateState { current ->
            val record = current.dailyRecords[dateIso] ?: DailyRecord(
                dateIso = dateIso,
                waterGoal = current.waterDailyGoal
            )
            current.copy(dailyRecords = current.dailyRecords + (dateIso to record.copy(journalNote = note)))
        }
    }
}
