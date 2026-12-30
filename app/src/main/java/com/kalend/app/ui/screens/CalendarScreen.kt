package com.kalend.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kalend.app.data.DailyRecord
import com.kalend.app.data.KalendAnalytics
import com.kalend.app.data.KalendState
import com.kalend.app.ui.components.PaperCard
import com.kalend.app.ui.components.PaperSectionHeader
import com.kalend.app.ui.theme.KalendColors
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun CalendarScreen(
    state: KalendState,
    selectedMonth: YearMonth,
    selectedDate: LocalDate,
    onChangeMonth: (Long) -> Unit,
    onSelectDate: (LocalDate) -> Unit
) {
    val stats = KalendAnalytics.monthlyStats(
        month = selectedMonth,
        habits = state.habits,
        records = state.dailyRecords
    )
    val monthFormatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy") }
    val dayFormatter = remember { DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy") }

    val selectedIso = selectedDate.toString()
    val selectedRecord = state.dailyRecords[selectedIso] ?: DailyRecord(
        dateIso = selectedIso,
        waterGoal = state.waterDailyGoal
    )
    val completedHabitsOnDay = state.habits.filter { it.id in selectedRecord.completedHabitIds }
    val goalsCompletedOnDay = state.goals.filter { it.isCompleted && it.completedDateIso == selectedIso }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "MONTHLY REVIEW",
                style = MaterialTheme.typography.labelMedium,
                color = KalendColors.Terracotta
            )
            Text(
                text = "Calendar & Analysis",
                style = MaterialTheme.typography.headlineLarge
            )
        }

        // Monthly KPI Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatTile(
                label = "RATE",
                value = "${stats.completionRatePercent}%",
                accent = KalendColors.SageGreen,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "CHECK-INS",
                value = "${stats.totalCheckIns}",
                accent = KalendColors.Terracotta,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "PERFECT DAYS",
                value = "${stats.perfectDays}",
                accent = KalendColors.AmberGold,
                modifier = Modifier.weight(1f)
            )
        }

        // Calendar Grid Card
        PaperCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onChangeMonth(-1) }) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Previous month")
                }
                Text(
                    text = selectedMonth.format(monthFormatter),
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { onChangeMonth(1) }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next month")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val dayHeaders = listOf("M", "T", "W", "T", "F", "S", "S")
            Row(modifier = Modifier.fillMaxWidth()) {
                dayHeaders.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val firstOfMonth = selectedMonth.atDay(1)
            val leadingEmptyCells = firstOfMonth.dayOfWeek.value - 1 // Mon=0..Sun=6
            val daysInMonth = selectedMonth.lengthOfMonth()
            val totalCells = leadingEmptyCells + daysInMonth
            val rows = (totalCells + 6) / 7
            val habitCount = state.habits.size.coerceAtLeast(1)

            for (row in 0 until rows) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (col in 0 until 7) {
                        val cellIndex = row * 7 + col
                        val dayNum = cellIndex - leadingEmptyCells + 1
                        if (dayNum in 1..daysInMonth) {
                            val date = selectedMonth.atDay(dayNum)
                            val record = state.dailyRecords[date.toString()]
                            val doneCount = record?.completedHabitIds?.count { id ->
                                state.habits.any { it.id == id }
                            } ?: 0
                            val ratio = if (state.habits.isEmpty()) 0f else doneCount.toFloat() / habitCount.toFloat()
                            val isSelected = date == selectedDate
                            val isToday = date == LocalDate.now()

                            val cellBg = when {
                                ratio >= 1f -> KalendColors.SageGreen
                                ratio >= 0.5f -> KalendColors.SageSoft
                                doneCount > 0 -> KalendColors.AmberSoft
                                else -> KalendColors.PaperSurface.copy(alpha = 0.6f)
                            }
                            val cellText = if (ratio >= 1f) Color.White else KalendColors.InkPrimary

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clickable { onSelectDate(date) },
                                shape = RoundedCornerShape(8.dp),
                                color = cellBg,
                                border = when {
                                    isSelected -> BorderStroke(2.dp, KalendColors.Terracotta)
                                    isToday -> BorderStroke(1.5.dp, KalendColors.InkPrimary)
                                    else -> null
                                }
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "$dayNum",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                        color = cellText
                                    )
                                    if (doneCount > 0) {
                                        Text(
                                            text = "$doneCount",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (ratio >= 1f) Color.White.copy(alpha = 0.9f) else KalendColors.SageGreen
                                        )
                                    }
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                LegendItem(color = KalendColors.AmberSoft, label = "Started")
                LegendItem(color = KalendColors.SageSoft, label = "50%+")
                LegendItem(color = KalendColors.SageGreen, label = "All Done")
            }
        }

        // Day Breakdown
        PaperSectionHeader(
            title = selectedDate.format(dayFormatter),
            trailing = "${completedHabitsOnDay.size}/${state.habits.size}"
        )

        PaperCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocalDrink,
                    contentDescription = null,
                    tint = KalendColors.WaterBlue,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Water logged: ${selectedRecord.waterGlasses} / ${selectedRecord.waterGoal} glasses",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (completedHabitsOnDay.isEmpty() && goalsCompletedOnDay.isEmpty()) {
                Text(
                    text = "No habits or goals completed on this date.",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                completedHabitsOnDay.forEach { habit ->
                    Row(
                        modifier = Modifier.padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = KalendColors.SageGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = habit.title, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                goalsCompletedOnDay.forEach { goal ->
                    Row(
                        modifier = Modifier.padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = KalendColors.Terracotta,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Goal achieved: ${goal.title}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (selectedRecord.journalNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Note: \"${selectedRecord.journalNote}\"",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    PaperCard(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = accent
        )
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
    }
}
