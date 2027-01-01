package com.tracker.features.monthly.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tracker.core.designsystem.components.MinimalDivider
import com.tracker.core.designsystem.components.MinimalEmptyState
import com.tracker.core.designsystem.components.draggableItemContainer
import com.tracker.core.designsystem.components.rememberDragReorderState
import com.tracker.core.designsystem.icons.PlusIcon
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.core.designsystem.theme.TrackerTypography
import com.tracker.features.monthly.domain.MonthlyTask
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun MonthlyScreen(
    viewModel: MonthlyViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val monthName = uiState.selectedMonth.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)

    val displayTasks = remember { mutableStateListOf<MonthlyTask>() }
    val listState = rememberLazyListState()
    val dragState = rememberDragReorderState(
        listState = listState,
        onMove = { fromIndex, toIndex ->
            if (fromIndex in displayTasks.indices && toIndex in displayTasks.indices) {
                val moved = displayTasks.removeAt(fromIndex)
                displayTasks.add(toIndex, moved)
            }
        },
        onDragEnd = {
            viewModel.reorderTasks(displayTasks.map { it.id })
        }
    )

    LaunchedEffect(uiState.tasksForMonth, dragState.draggedKey) {
        if (dragState.draggedKey == null) {
            displayTasks.clear()
            displayTasks.addAll(uiState.tasksForMonth)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrackerColors.Background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = TrackerSpacing.Md, vertical = TrackerSpacing.Md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)
            ) {
                BasicText(text = monthName, style = TrackerTypography.ScreenTitle)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { viewModel.shiftYear(-1) },
                        contentAlignment = Alignment.Center
                    ) {
                        BasicText(
                            text = "‹",
                            style = TrackerTypography.Title.copy(color = TrackerColors.TextSecondary)
                        )
                    }
                    BasicText(
                        text = uiState.selectedMonth.year.toString(),
                        style = TrackerTypography.BodyMuted
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { viewModel.shiftYear(1) },
                        contentAlignment = Alignment.Center
                    ) {
                        BasicText(
                            text = "›",
                            style = TrackerTypography.Title.copy(color = TrackerColors.TextSecondary)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(TrackerColors.Peach)
                    .clickable(onClick = viewModel::openAddDialog),
                contentAlignment = Alignment.Center
            ) {
                PlusIcon(color = TrackerColors.OnPeach, size = 16.dp)
            }
        }

        MonthSelectorBar(
            selectedMonth = uiState.selectedMonth,
            monthsWithIncompleteTasks = uiState.monthsWithIncompleteTasks,
            onSelectMonth = viewModel::selectMonth
        )

        Spacer(modifier = Modifier.height(TrackerSpacing.Md))
        MinimalDivider()

        if (uiState.birthdaysForMonth.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = TrackerSpacing.Md, vertical = TrackerSpacing.Sm)
                    .clip(RoundedCornerShape(10.dp))
                    .background(TrackerColors.Surface)
                    .border(1.dp, TrackerColors.Border, RoundedCornerShape(10.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BasicText(
                    text = "BIRTHDAYS",
                    style = TrackerTypography.SectionHeader.copy(color = TrackerColors.Peach)
                )
                uiState.birthdaysForMonth.forEach { bday ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BasicText(text = bday.name, style = TrackerTypography.Body)
                        val detail = listOfNotNull(bday.dateLabel, bday.ageLabel).joinToString(" · ")
                        BasicText(
                            text = detail,
                            style = TrackerTypography.Caption.copy(color = TrackerColors.Peach)
                        )
                    }
                }
            }
            MinimalDivider()
        }

        if (displayTasks.isEmpty() && uiState.birthdaysForMonth.isEmpty()) {
            MinimalEmptyState(
                title = "Nothing planned for $monthName",
                subtitle = "Tap + to add a monthly task or bill"
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = TrackerSpacing.Xl)
            ) {
                itemsIndexed(displayTasks, key = { _, task -> task.id }) { index, task ->
                    Column(
                        modifier = Modifier.draggableItemContainer(
                            itemKey = task.id,
                            state = dragState
                        )
                    ) {
                        MonthlyTaskRow(
                            task = task,
                            index = index,
                            dragState = dragState,
                            onToggle = { viewModel.toggleCompletion(task.id) },
                            onEdit = { viewModel.openEditDialog(task) }
                        )
                        MinimalDivider()
                    }
                }
            }
        }
    }

    if (uiState.isAddDialogOpen || uiState.editingTask != null) {
        MonthlyTaskDialog(
            month = uiState.selectedMonth,
            existingTask = uiState.editingTask,
            onDismiss = viewModel::dismissDialog,
            onSaveNew = viewModel::addTask,
            onSaveEdit = viewModel::updateTask,
            onDelete = viewModel::deleteTask
        )
    }
}
