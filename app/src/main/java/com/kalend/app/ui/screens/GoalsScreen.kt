package com.kalend.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import com.kalend.app.data.GoalCountdown
import com.kalend.app.data.KalendAnalytics
import com.kalend.app.data.KalendState
import com.kalend.app.ui.components.PaperCard
import com.kalend.app.ui.components.PaperSectionHeader
import com.kalend.app.ui.theme.KalendColors
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Composable
fun GoalsScreen(
    state: KalendState,
    onAddGoal: (String, LocalDate, String) -> Unit,
    onUpdateGoal: (String, String, LocalDate, String) -> Unit,
    onToggleGoalCompleted: (String) -> Unit,
    onDeleteGoal: (String) -> Unit
) {
    var showEditor by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<GoalCountdown?>(null) }
    var deletingGoal by remember { mutableStateOf<GoalCountdown?>(null) }

    val today = LocalDate.now()
    val activeGoals = state.goals.filter { !it.isCompleted }
        .sortedBy { KalendAnalytics.daysRemaining(it.targetDateIso, today) }
    val completedGoals = state.goals.filter { it.isCompleted }

    Scaffold(
        containerColor = KalendColors.PaperBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingGoal = null
                    showEditor = true
                },
                containerColor = KalendColors.Terracotta,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Goal Countdown")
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
            item {
                Column {
                    Text(
                        text = "TIME UNTIL",
                        style = MaterialTheme.typography.labelMedium,
                        color = KalendColors.Terracotta
                    )
                    Text(
                        text = "Goal Countdowns",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = "Track remaining days to your key milestones",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            item {
                PaperSectionHeader(
                    title = "Active Deadlines",
                    trailing = "${activeGoals.size}"
                )
            }

            if (activeGoals.isEmpty()) {
                item {
                    PaperCard {
                        Text(
                            text = "No active goal countdowns. Tap + to add one (e.g., Learn AWS by Jan 31).",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                items(activeGoals, key = { it.id }) { goal ->
                    GoalCountdownCard(
                        goal = goal,
                        today = today,
                        onToggleComplete = { onToggleGoalCompleted(goal.id) },
                        onEdit = {
                            editingGoal = goal
                            showEditor = true
                        },
                        onDelete = { deletingGoal = goal }
                    )
                }
            }

            if (completedGoals.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    PaperSectionHeader(
                        title = "Achieved Goals",
                        trailing = "${completedGoals.size}"
                    )
                }
                items(completedGoals, key = { it.id }) { goal ->
                    GoalCountdownCard(
                        goal = goal,
                        today = today,
                        onToggleComplete = { onToggleGoalCompleted(goal.id) },
                        onEdit = {
                            editingGoal = goal
                            showEditor = true
                        },
                        onDelete = { deletingGoal = goal }
                    )
                }
            }
        }
    }

    if (showEditor) {
        GoalEditorDialog(
            initialGoal = editingGoal,
            onDismiss = { showEditor = false },
            onSave = { title, targetDate, note ->
                val target = editingGoal
                if (target == null) {
                    onAddGoal(title, targetDate, note)
                } else {
                    onUpdateGoal(target.id, title, targetDate, note)
                }
                showEditor = false
            }
        )
    }

    deletingGoal?.let { goal ->
        AlertDialog(
            onDismissRequest = { deletingGoal = null },
            title = { Text("Delete Goal?") },
            text = { Text("Remove \"${goal.title}\" countdown?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteGoal(goal.id)
                        deletingGoal = null
                    }
                ) {
                    Text("Delete", color = KalendColors.Terracotta)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingGoal = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun GoalCountdownCard(
    goal: GoalCountdown,
    today: LocalDate,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val daysLeft = KalendAnalytics.daysRemaining(goal.targetDateIso, today)
    val progress = KalendAnalytics.goalProgressFraction(goal.createdDateIso, goal.targetDateIso, today)
    val targetDate = runCatching { LocalDate.parse(goal.targetDateIso) }.getOrNull()
    val formattedDate = targetDate?.format(DateTimeFormatter.ofPattern("MMM d, yyyy")) ?: goal.targetDateIso

    val badgeColor = when {
        goal.isCompleted -> KalendColors.SageSoft
        daysLeft < 0 -> KalendColors.TerracottaSoft
        daysLeft <= 7 -> KalendColors.AmberSoft
        else -> KalendColors.PaperSurface
    }
    val badgeTextColor = when {
        goal.isCompleted -> KalendColors.SageGreen
        daysLeft < 0 -> KalendColors.Terracotta
        daysLeft <= 7 -> KalendColors.AmberGold
        else -> KalendColors.InkPrimary
    }
    val countdownLabel = when {
        goal.isCompleted -> "DONE"
        daysLeft == 0L -> "TODAY"
        daysLeft == 1L -> "1 DAY LEFT"
        daysLeft > 1L -> "$daysLeft DAYS LEFT"
        else -> "${-daysLeft}D OVERDUE"
    }

    PaperCard(
        containerColor = if (goal.isCompleted) KalendColors.SageSoft.copy(alpha = 0.45f) else KalendColors.PaperCard
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            IconButton(onClick = onToggleComplete, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = if (goal.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = "Toggle completed",
                    tint = if (goal.isCompleted) KalendColors.SageGreen else KalendColors.InkMuted
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = goal.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            textDecoration = if (goal.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = badgeColor
                    ) {
                        Text(
                            text = countdownLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = badgeTextColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Target: $formattedDate",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KalendColors.Terracotta
                )

                if (goal.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = goal.note,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                if (!goal.isCompleted) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (daysLeft <= 7) KalendColors.Terracotta else KalendColors.SageGreen,
                        trackColor = KalendColors.PaperSurface
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit goal",
                    tint = KalendColors.InkSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete goal",
                    tint = KalendColors.InkMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoalEditorDialog(
    initialGoal: GoalCountdown?,
    onDismiss: () -> Unit,
    onSave: (String, LocalDate, String) -> Unit
) {
    var title by remember { mutableStateOf(initialGoal?.title ?: "") }
    var note by remember { mutableStateOf(initialGoal?.note ?: "") }
    var targetDate by remember {
        mutableStateOf(
            initialGoal?.let { runCatching { LocalDate.parse(it.targetDateIso) }.getOrNull() }
                ?: LocalDate.now().plusDays(30)
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialGoal == null) "New Goal Countdown" else "Edit Goal",
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Goal title") },
                    placeholder = { Text("e.g., Learn AWS") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Target Date: ${targetDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))}")
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Notes / Milestones (optional)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, targetDate, note) },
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

    if (showDatePicker) {
        val initialMillis = targetDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            targetDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
