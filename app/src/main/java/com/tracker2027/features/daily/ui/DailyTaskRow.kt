package com.tracker2027.features.daily.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tracker2027.core.designsystem.components.DragReorderState
import com.tracker2027.core.designsystem.components.MinimalCheckbox
import com.tracker2027.core.designsystem.components.dragHandleGesture
import com.tracker2027.core.designsystem.icons.DragHandleIcon
import com.tracker2027.core.designsystem.theme.TrackerColors
import com.tracker2027.core.designsystem.theme.TrackerSpacing
import com.tracker2027.core.designsystem.theme.TrackerTypography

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
            .padding(horizontal = TrackerSpacing.Md, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MinimalCheckbox(
            checked = item.isCompleted,
            onToggle = onToggle
        )
        Spacer(modifier = Modifier.width(TrackerSpacing.Md))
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
                .dragHandleGesture(
                    itemKey = item.id,
                    currentIndex = index,
                    state = dragState
                )
                .padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            DragHandleIcon(
                color = if (isDragging) TrackerColors.Peach else TrackerColors.TextMuted
            )
        }
    }
}
