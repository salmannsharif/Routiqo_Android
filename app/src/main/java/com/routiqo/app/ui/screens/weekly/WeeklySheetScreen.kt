package com.routiqo.app.ui.screens.weekly

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.routiqo.app.data.model.Task
import com.routiqo.app.ui.components.AnalyticsCard
import com.routiqo.app.ui.components.TaskRow
import com.routiqo.app.ui.components.WeekHeaderRow
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.*

/**
 * Main screen showing the weekly habit tracking sheet with week navigation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklySheetScreen(
    viewModel: WeeklySheetViewModel,
    onAddTaskClick: () -> Unit,
    onEditTaskClick: (Task) -> Unit,
    onSettingsClick: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var showDeleteDialog by remember { mutableStateOf<Task?>(null) }
    
    // Generate day labels from actual dates
    val dayLabels = remember(state.weekDates) {
        if (state.weekDates.isNotEmpty()) {
            state.weekDates.map { date ->
                date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(1)
            }
        } else {
            listOf("M", "T", "W", "T", "F", "S", "S")
        }
    }

    // Delete confirmation dialog
    showDeleteDialog?.let { task ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Delete Habit?") },
            text = { Text("Are you sure you want to delete \"${task.taskName}\"? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteTask(task.id)
                        showDeleteDialog = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Routiqo",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTaskClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Task"
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Analytics cards
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AnalyticsCard(
                            title = "Today",
                            percentage = state.dailyCompletion,
                            modifier = Modifier.weight(1f)
                        )
                        AnalyticsCard(
                            title = "This Week",
                            percentage = state.weeklyCompletion,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Week navigation with arrows
                item {
                    val dateFormatter = DateTimeFormatter.ofPattern("MMM d")
                    val weekRangeText = if (state.weekDates.isNotEmpty()) {
                        "${state.weekDates.first().format(dateFormatter)} - ${state.weekDates.last().format(dateFormatter)}"
                    } else ""
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewModel.navigateToPreviousWeek() }) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowLeft,
                                contentDescription = "Previous week",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = weekRangeText,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (state.weekOffset != 0) {
                                TextButton(
                                    onClick = { viewModel.navigateToCurrentWeek() },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                ) {
                                    Text(
                                        text = "Go to Today",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                        
                        IconButton(onClick = { viewModel.navigateToNextWeek() }) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowRight,
                                contentDescription = "Next week",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Week header hint
                item {
                    WeekHeaderRow(dayLabels = dayLabels)
                }

                // Task list or empty state
                if (state.tasks.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (state.weekOffset == 0) "No habits yet" else "No habits this week",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (state.weekOffset == 0) "Tap + to add your first habit" else "Navigate to current week or create new habits",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = state.tasks,
                        key = { it.id }
                    ) { task ->
                        val weekStatuses = (0..6).map { dayIndex ->
                            viewModel.getStatusForTaskDay(task.id, dayIndex)
                        }
                        
                        TaskRow(
                            task = task,
                            weekStatuses = weekStatuses,
                            dayLabels = dayLabels,
                            onCellClick = { dayIndex ->
                                // Only toggle if task should appear on that day
                                if (viewModel.shouldShowTaskForDay(task, dayIndex)) {
                                    viewModel.toggleTaskStatus(task.id, dayIndex)
                                }
                            },
                            onEditClick = { onEditTaskClick(task) },
                            onDeleteClick = { showDeleteDialog = task }
                        )
                    }
                }

                // Bottom spacing for FAB
                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }
}
