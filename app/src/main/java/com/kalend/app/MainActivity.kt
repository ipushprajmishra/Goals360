package com.kalend.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kalend.app.ui.KalendViewModel
import com.kalend.app.ui.screens.CalendarScreen
import com.kalend.app.ui.screens.GoalsScreen
import com.kalend.app.ui.screens.TodayScreen
import com.kalend.app.ui.screens.WaterScreen
import com.kalend.app.ui.theme.KalendColors
import com.kalend.app.ui.theme.KalendTheme

private enum class KalendTab(val label: String, val icon: ImageVector) {
    TODAY("Today", Icons.Default.CheckCircle),
    WATER("Water", Icons.Default.LocalDrink),
    GOALS("Goals", Icons.Default.Flag),
    CALENDAR("Calendar", Icons.Default.CalendarMonth)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KalendTheme {
                KalendAppRoot()
            }
        }
    }
}

@Composable
private fun KalendAppRoot(viewModel: KalendViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val selectedMonth by viewModel.selectedMonth.collectAsState()
    var currentTab by rememberSaveable { mutableStateOf(KalendTab.TODAY) }

    Scaffold(
        containerColor = KalendColors.PaperBackground,
        bottomBar = {
            NavigationBar(
                containerColor = KalendColors.PaperCard,
                contentColor = KalendColors.InkPrimary
            ) {
                KalendTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = KalendColors.Terracotta,
                            selectedTextColor = KalendColors.Terracotta,
                            indicatorColor = KalendColors.TerracottaSoft,
                            unselectedIconColor = KalendColors.InkSecondary,
                            unselectedTextColor = KalendColors.InkSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                KalendTab.TODAY -> TodayScreen(
                    state = state,
                    selectedDate = selectedDate,
                    onSelectDate = viewModel::selectDate,
                    onToggleHabit = { viewModel.toggleHabitForDate(it, selectedDate) },
                    onAddHabit = viewModel::addHabit,
                    onUpdateHabit = viewModel::updateHabit,
                    onDeleteHabit = viewModel::deleteHabit,
                    onAddWaterGlass = { viewModel.addWaterGlass(selectedDate) },
                    onUpdateJournalNote = { viewModel.updateJournalNote(it, selectedDate) }
                )

                KalendTab.WATER -> WaterScreen(
                    state = state,
                    selectedDate = selectedDate,
                    onAddGlass = { viewModel.addWaterGlass(selectedDate) },
                    onRemoveGlass = { viewModel.removeWaterGlass(selectedDate) },
                    onUpdateGoal = viewModel::updateWaterGoal
                )

                KalendTab.GOALS -> GoalsScreen(
                    state = state,
                    onAddGoal = viewModel::addGoal,
                    onUpdateGoal = viewModel::updateGoal,
                    onToggleGoalCompleted = viewModel::toggleGoalCompleted,
                    onDeleteGoal = viewModel::deleteGoal
                )

                KalendTab.CALENDAR -> CalendarScreen(
                    state = state,
                    selectedMonth = selectedMonth,
                    selectedDate = selectedDate,
                    onChangeMonth = viewModel::changeMonth,
                    onSelectDate = viewModel::selectDate
                )
            }
        }
    }
}
