package com.kalend.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kalend.app.data.DailyRecord
import com.kalend.app.data.KalendState
import com.kalend.app.ui.components.PaperCard
import com.kalend.app.ui.components.PaperSectionHeader
import com.kalend.app.ui.theme.KalendColors
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WaterScreen(
    state: KalendState,
    selectedDate: LocalDate,
    onAddGlass: () -> Unit,
    onRemoveGlass: () -> Unit,
    onUpdateGoal: (Int) -> Unit
) {
    val dateIso = selectedDate.toString()
    val record = state.dailyRecords[dateIso] ?: DailyRecord(
        dateIso = dateIso,
        waterGoal = state.waterDailyGoal
    )
    val goal = state.waterDailyGoal.coerceAtLeast(1)
    val glasses = record.waterGlasses
    val progress = (glasses.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
    val isComplete = glasses >= goal

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "HYDRATION LOG",
                style = MaterialTheme.typography.labelMedium,
                color = KalendColors.WaterBlue
            )
            Text(
                text = "Water Tracker",
                style = MaterialTheme.typography.headlineLarge
            )
            Text(
                text = "1-click glass logging • Synced with Habit Tracker",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        PaperCard(
            containerColor = if (isComplete) KalendColors.SageSoft else KalendColors.WaterSoft,
            borderColor = if (isComplete) KalendColors.SageGreen.copy(alpha = 0.4f) else KalendColors.WaterBlue.copy(alpha = 0.35f)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$glasses / $goal",
                    style = MaterialTheme.typography.headlineLarge,
                    color = if (isComplete) KalendColors.SageGreen else KalendColors.WaterBlue
                )
                Text(
                    text = if (isComplete) "Daily Goal Complete!" else "${goal - glasses} glasses remaining",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isComplete) KalendColors.SageGreen else KalendColors.InkPrimary
                )

                Spacer(modifier = Modifier.height(14.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = if (isComplete) KalendColors.SageGreen else KalendColors.WaterBlue,
                    trackColor = Color.White.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(18.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val displayCount = maxOf(goal, glasses)
                    for (index in 1..displayCount) {
                        val filled = index <= glasses
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (filled) {
                                if (isComplete) KalendColors.SageGreen else KalendColors.WaterBlue
                            } else {
                                Color.White
                            },
                            border = BorderStroke(
                                1.dp,
                                if (filled) Color.Transparent else KalendColors.WaterBlue.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .clickable {
                                    if (!filled) onAddGlass() else onRemoveGlass()
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.LocalDrink,
                                    contentDescription = "Glass $index",
                                    tint = if (filled) Color.White else KalendColors.WaterBlue.copy(alpha = 0.4f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onRemoveGlass,
                        enabled = glasses > 0,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 14.dp)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Undo")
                    }
                    Button(
                        onClick = onAddGlass,
                        modifier = Modifier.weight(2f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isComplete) KalendColors.SageGreen else KalendColors.WaterBlue
                        ),
                        contentPadding = PaddingValues(vertical = 14.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Drank 1 Glass")
                    }
                }
            }
        }

        PaperSectionHeader(title = "Habit Sync & Daily Goal")

        PaperCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = if (isComplete) KalendColors.SageGreen else KalendColors.InkMuted
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isComplete) "Habit Tracker Marked Complete" else "Auto-Sync Enabled",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Reaching $goal glasses automatically checks off your daily water habit.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        PaperCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Daily Glass Target",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Default is 5 glasses per day",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onUpdateGoal(goal - 1) },
                        enabled = goal > 1
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease goal")
                    }
                    Text(
                        text = "$goal",
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    IconButton(
                        onClick = { onUpdateGoal(goal + 1) },
                        enabled = goal < 20
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase goal")
                    }
                }
            }
        }
    }
}
