package com.tracker.features.milestones.ui

import androidx.compose.foundation.background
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
import com.tracker.core.designsystem.components.MinimalEmptyState
import com.tracker.core.designsystem.components.draggableItemContainer
import com.tracker.core.designsystem.components.rememberDragReorderState
import com.tracker.core.designsystem.icons.PlusIcon
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.core.designsystem.theme.TrackerTypography

@Composable
fun MilestonesScreen(
    viewModel: MilestonesViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val orderedMilestones = remember { mutableStateListOf<com.tracker.features.milestones.domain.Milestone>() }
    val listState = rememberLazyListState()
    val dragState = rememberDragReorderState(
        listState = listState,
        onMove = { from, to ->
            if (from in orderedMilestones.indices && to in orderedMilestones.indices) {
                orderedMilestones.add(to, orderedMilestones.removeAt(from))
            }
        },
        onDragEnd = {
            viewModel.reorder(orderedMilestones.map { it.id })
        }
    )

    LaunchedEffect(uiState.milestones, dragState.draggedKey) {
        if (dragState.draggedKey == null) {
            orderedMilestones.clear()
            orderedMilestones.addAll(uiState.milestones)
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
                .padding(
                    start = TrackerSpacing.Lg,
                    end = TrackerSpacing.Lg,
                    top = TrackerSpacing.Lg,
                    bottom = TrackerSpacing.Md
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                BasicText(
                    text = "GOALS",
                    style = TrackerTypography.SectionHeader.copy(color = TrackerColors.Peach)
                )
                Spacer(modifier = Modifier.height(2.dp))
                BasicText(
                    text = "Milestones",
                    style = TrackerTypography.ScreenTitle
                )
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

        if (!uiState.isLoading && orderedMilestones.isEmpty()) {
            MinimalEmptyState(
                title = "No milestones yet",
                subtitle = "Tap + to add your first milestone."
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = TrackerSpacing.Md,
                    end = TrackerSpacing.Md,
                    bottom = TrackerSpacing.Xl
                ),
                verticalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)
            ) {
                itemsIndexed(
                    items = orderedMilestones,
                    key = { _, item -> item.id }
                ) { index, milestone ->
                    MilestoneRow(
                        milestone = milestone,
                        index = index,
                        dragState = dragState,
                        onClick = { viewModel.openEditDialog(milestone) },
                        onDecrement = { viewModel.stepProgress(milestone.id, -1) },
                        onIncrement = { viewModel.stepProgress(milestone.id, 1) },
                        modifier = Modifier.draggableItemContainer(milestone.id, dragState)
                    )
                }
            }
        }
    }

    if (uiState.isDialogOpen) {
        MilestoneDialog(
            editing = uiState.dialogMilestone,
            onDismiss = viewModel::dismissDialog,
            onSave = viewModel::saveMilestone,
            onDelete = viewModel::deleteMilestone
        )
    }
}
