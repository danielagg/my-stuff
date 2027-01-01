package com.tracker.features.daily.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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

@Composable
fun DailyTaskRow(
    item: DailyTaskItemUi,
    index: Int,
    dragState: DragReorderState,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDragging = dragState.draggedKey == item.id
    val rowBackground = if (isDragging) TrackerColors.SurfaceElevated else TrackerColors.Background
    val titleStyle = if (item.isCompleted) {
        TrackerTypography.Body.copy(
            color = TrackerColors.TextMuted,
            textDecoration = TextDecoration.LineThrough
        )
    } else {
        TrackerTypography.Body.copy(color = TrackerColors.TextPrimary)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(rowBackground)
            .longPressDragGesture(itemKey = item.id, currentIndex = index, state = dragState)
            .padding(start = 10.dp, end = TrackerSpacing.Md, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MinimalCheckbox(
            checked = item.isCompleted,
            onToggle = onToggle
        )
        Spacer(modifier = Modifier.width(TrackerSpacing.Sm))
        BasicText(
            text = item.title,
            style = titleStyle,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onEdit)
                .padding(vertical = 2.dp)
        )
        Spacer(modifier = Modifier.width(TrackerSpacing.Sm))
        Box(
            modifier = Modifier
                .size(36.dp)
                .dragHandleGesture(
                    itemKey = item.id,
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
