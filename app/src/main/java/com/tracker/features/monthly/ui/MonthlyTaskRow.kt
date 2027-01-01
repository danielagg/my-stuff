package com.tracker.features.monthly.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tracker.core.designsystem.components.DragReorderState
import com.tracker.core.designsystem.components.MinimalCheckbox
import com.tracker.core.designsystem.components.dragHandleGesture
import com.tracker.core.designsystem.components.longPressDragGesture
import com.tracker.core.designsystem.icons.DragHandleIcon
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.core.designsystem.theme.TrackerTypography
import com.tracker.core.time.MondayWeekCalendar
import com.tracker.features.monthly.domain.Deadline
import com.tracker.features.monthly.domain.MonthlyTask
import com.tracker.features.monthly.domain.RecurrenceRule
import com.tracker.features.monthly.domain.ReminderPolicy

@Composable
fun MonthlyTaskRow(
    task: MonthlyTask,
    index: Int,
    dragState: DragReorderState,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDragging = dragState.draggedKey == task.id
    val rowBg = if (isDragging) TrackerColors.SurfaceElevated else TrackerColors.Background
    val metadata = buildTaskMetadata(task)
    val titleStyle = if (task.isCompleted) {
        TrackerTypography.Body.copy(
            color = TrackerColors.TextMuted,
            textDecoration = TextDecoration.LineThrough
        )
    } else {
        TrackerTypography.Body
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(rowBg)
            .longPressDragGesture(itemKey = task.id, currentIndex = index, state = dragState)
            .clickable(onClick = onEdit)
            .padding(start = 10.dp, end = TrackerSpacing.Md, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MinimalCheckbox(
            checked = task.isCompleted,
            onToggle = onToggle
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            BasicText(
                text = task.title,
                style = titleStyle,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (metadata.isNotEmpty()) {
                BasicText(
                    text = metadata,
                    style = TrackerTypography.Caption.copy(
                        color = if (task.isCompleted) TrackerColors.TextMuted else TrackerColors.TextSecondary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Box(
            modifier = Modifier
                .size(36.dp)
                .dragHandleGesture(
                    itemKey = task.id,
                    currentIndex = index,
                    state = dragState
                ),
            contentAlignment = Alignment.Center
        ) {
            DragHandleIcon(
                color = if (isDragging) TrackerColors.Peach else TrackerColors.TextMuted
            )
        }
    }
}

private fun buildTaskMetadata(task: MonthlyTask): String {
    val parts = mutableListOf<String>()

    when (val deadline = task.deadline) {
        is Deadline.Exact -> parts.add(MondayWeekCalendar.formatShortDate(deadline.date))
        Deadline.Vague -> Unit
    }

    if (task.recurrence is RecurrenceRule.Monthly) {
        parts.add("Monthly")
    }

    when (val policy = task.reminderPolicy) {
        is ReminderPolicy.DaysBefore -> parts.add("${policy.days}d before")
        ReminderPolicy.EveryMonday -> parts.add("Mondays")
        ReminderPolicy.Off -> Unit
    }

    return parts.joinToString(" · ")
}
