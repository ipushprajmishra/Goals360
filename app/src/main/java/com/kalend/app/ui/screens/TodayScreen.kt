package com.kalend.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.kalend.app.data.DailyRecord
import com.kalend.app.data.Habit
import com.kalend.app.data.HabitCategory
import com.kalend.app.data.KalendAnalytics
import com.kalend.app.data.KalendState
import com.kalend.app.ui.components.PaperCard
import com.kalend.app.ui.components.PaperSectionHeader
import com.kalend.app.ui.theme.KalendColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun TodayScreen(
    state: KalendState,
    selectedDate: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
    onToggleHabit: (String) -> Unit,
    onAddHabit: (String, String, HabitCategory) -> Unit,
    onUpdateHabit: (String, String, String, HabitCategory) -> Unit,
    onDeleteHabit: (String) -> Unit,
    onAddWaterGlass: () -> Unit,
    onUpdateJournalNote: (String) -> Unit
) {
    val dateIso = selectedDate.toString()
    val record = state.dailyRecords[dateIso] ?: DailyRecord(
        dateIso = dateIso,
        waterGoal = state.waterDailyGoal
    )
    val completedCount = state.habits.count { it.id in record.completedHabitIds }
    val totalHabits = state.habits.size
    val waterGoal = state.waterDailyGoal.coerceAtLeast(1)
    val waterCompleted = record.waterGlasses >= waterGoal

    var showHabitDialog by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }
    var deletingHabit by remember { mutableStateOf<Habit?>(null) }

    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEEE, MMM d") }
    val isToday = selectedDate == LocalDate.now()

    Scaffold(
        containerColor = KalendColors.PaperBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingHabit = null
                    showHabitDialog = true
                },
                containerColor = KalendColors.Terracotta,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Habit")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isToday) "TODAY'S DIARY" else "PLANNER ENTRY",
                                style = MaterialTheme.typography.labelMedium,
                                color = KalendColors.Terracotta
                            )
                            Text(
                                text = selectedDate.format(dateFormatter),
                                style = MaterialTheme.typography.headlineLarge
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onSelectDate(selectedDate.minusDays(1)) }) {
                                Icon(Icons.Default.ChevronLeft, contentDescription = "Previous day")
                            }
                            if (!isToday) {
                                TextButton(onClick = { onSelectDate(LocalDate.now()) }) {
                                    Text("Today", color = KalendColors.Terracotta)
                                }
                            }
                            IconButton(onClick = { onSelectDate(selectedDate.plusDays(1)) }) {
                                Icon(Icons.Default.ChevronRight, contentDescription = "Next day")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val progress = if (totalHabits == 0) 0f else completedCount.toFloat() / totalHabits.toFloat()
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = KalendColors.SageGreen,
                        trackColor = KalendColors.PaperSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$completedCount of $totalHabits habits completed",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Quick 1-Click Water Tracker Card
            item {
                PaperCard(
                    containerColor = if (waterCompleted) KalendColors.SageSoft else KalendColors.WaterSoft,
                    borderColor = if (waterCompleted) KalendColors.SageGreen.copy(alpha = 0.4f) else KalendColors.WaterBlue.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.LocalDrink,
                                    contentDescription = null,
                                    tint = if (waterCompleted) KalendColors.SageGreen else KalendColors.WaterBlue
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Water Tracker",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (waterCompleted) {
                                    "${record.waterGlasses}/$waterGoal glasses • Habit marked!"
                                } else {
                                    "${record.waterGlasses} of $waterGoal glasses today"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (waterCompleted) KalendColors.SageGreen else KalendColors.InkSecondary
                            )
                        }
                        Button(
                            onClick = onAddWaterGlass,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (waterCompleted) KalendColors.SageGreen else KalendColors.WaterBlue
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("+1 Glass")
                        }
                    }
                }
            }

            // Habits Section
            item {
                PaperSectionHeader(
                    title = "Daily Habits",
                    trailing = "$completedCount/$totalHabits"
                )
            }

            if (state.habits.isEmpty()) {
                item {
                    PaperCard {
                        Text(
                            text = "No habits yet. Tap + to add your first daily habit.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                items(state.habits, key = { it.id }) { habit ->
                    val isDone = habit.id in record.completedHabitIds
                    val streak = KalendAnalytics.calculateCurrentStreak(habit.id, state.dailyRecords, selectedDate)
                    HabitRowCard(
                        habit = habit,
                        isCompleted = isDone,
                        streakDays = streak,
                        onToggle = { onToggleHabit(habit.id) },
                        onEdit = {
                            editingHabit = habit
                            showHabitDialog = true
                        },
                        onDelete = { deletingHabit = habit }
                    )
                }
            }

            // Daily Diary Note
            item {
                Spacer(modifier = Modifier.height(4.dp))
                PaperSectionHeader(title = "Daily Reflection")
                Spacer(modifier = Modifier.height(8.dp))
                PaperCard {
                    OutlinedTextField(
                        value = record.journalNote,
                        onValueChange = onUpdateJournalNote,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Write a quick note about your day...") },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
        }
    }

    if (showHabitDialog) {
        HabitEditorDialog(
            initialHabit = editingHabit,
            onDismiss = { showHabitDialog = false },
            onSave = { title, detail, category ->
                val target = editingHabit
                if (target == null) {
                    onAddHabit(title, detail, category)
                } else {
                    onUpdateHabit(target.id, title, detail, category)
                }
                showHabitDialog = false
            }
        )
    }

    deletingHabit?.let { habit ->
        AlertDialog(
            onDismissRequest = { deletingHabit = null },
            title = { Text("Delete Habit?") },
            text = { Text("Remove \"${habit.title}\" from your daily habits?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteHabit(habit.id)
                        deletingHabit = null
                    }
                ) {
                    Text("Delete", color = KalendColors.Terracotta)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingHabit = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun HabitRowCard(
    habit: Habit,
    isCompleted: Boolean,
    streakDays: Int,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    PaperCard(
        containerColor = if (isCompleted) KalendColors.SageSoft.copy(alpha = 0.55f) else KalendColors.PaperCard,
        borderColor = if (isCompleted) KalendColors.SageGreen.copy(alpha = 0.45f) else KalendColors.PaperBorder
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (isCompleted) KalendColors.SageGreen else Color.Transparent,
                border = BorderStroke(
                    width = 2.dp,
                    color = if (isCompleted) KalendColors.SageGreen else KalendColors.InkMuted
                ),
                modifier = Modifier.size(28.dp)
            ) {
                if (isCompleted) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Completed",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (isCompleted) KalendColors.InkSecondary else KalendColors.InkPrimary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = habit.category.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = KalendColors.Terracotta
                    )
                    if (habit.detail.isNotBlank()) {
                        Text(
                            text = "• ${habit.detail}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            if (streakDays > 0) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = KalendColors.AmberSoft,
                    modifier = Modifier.padding(end = 4.dp)
                ) {
                    Text(
                        text = "${streakDays}d",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = KalendColors.AmberGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit habit",
                    tint = KalendColors.InkSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete habit",
                    tint = KalendColors.InkMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun HabitEditorDialog(
    initialHabit: Habit?,
    onDismiss: () -> Unit,
    onSave: (String, String, HabitCategory) -> Unit
) {
    var title by remember { mutableStateOf(initialHabit?.title ?: "") }
    var detail by remember { mutableStateOf(initialHabit?.detail ?: "") }
    var category by remember { mutableStateOf(initialHabit?.category ?: HabitCategory.CUSTOM) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialHabit == null) "New Daily Habit" else "Edit Habit",
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Habit name") },
                    placeholder = { Text("e.g., Read 10 mins") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = detail,
                    onValueChange = { detail = it },
                    label = { Text("Details (optional)") },
                    placeholder = { Text("e.g., Before sleep") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelMedium
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HabitCategory.entries.forEach { item ->
                        FilterChip(
                            selected = category == item,
                            onClick = { category = item },
                            label = { Text(item.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = KalendColors.TerracottaSoft,
                                selectedLabelColor = KalendColors.Terracotta
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, detail, category) },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = KalendColors.Terracotta)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
