package com.tracker.features.milestones.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tracker.core.designsystem.components.DragReorderState
import com.tracker.core.designsystem.components.MinimalProgressBar
import com.tracker.core.designsystem.components.dragHandleGesture
import com.tracker.core.designsystem.components.longPressDragGesture
import com.tracker.core.designsystem.icons.DragHandleIcon
import com.tracker.core.designsystem.icons.MinusIcon
import com.tracker.core.designsystem.icons.PlusIcon
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.core.designsystem.theme.TrackerTypography
import com.tracker.features.milestones.domain.Milestone

@Composable
fun MilestoneRow(
    milestone: Milestone,
    index: Int,
    dragState: DragReorderState,
    onClick: () -> Unit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(10.dp)
    val isDragging = dragState.draggedKey == milestone.id
    val borderColor = if (isDragging) TrackerColors.Peach else TrackerColors.Border

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(TrackerColors.Surface)
            .border(1.dp, borderColor, cardShape)
            .longPressDragGesture(itemKey = milestone.id, currentIndex = index, state = dragState)
            .clickable(onClick = onClick)
            .padding(horizontal = TrackerSpacing.Md, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .dragHandleGesture(milestone.id, index, dragState)
                    .padding(end = 10.dp, top = 4.dp, bottom = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                DragHandleIcon()
            }

            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = milestone.title,
                    style = TrackerTypography.Title,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (milestone.targetLabel.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    BasicText(
                        text = milestone.targetLabel,
                        style = TrackerTypography.Caption,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(TrackerSpacing.Sm))

            BasicText(
                text = milestone.progress.displayLabel,
                style = TrackerTypography.Label.copy(color = TrackerColors.Peach)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)
        ) {
            MinimalProgressBar(
                progress = milestone.progress.fraction,
                modifier = Modifier.weight(1f)
            )
            StepIconButton(onClick = onDecrement) {
                MinusIcon(color = TrackerColors.TextPrimary, size = 12.dp)
            }
            StepIconButton(onClick = onIncrement, accent = true) {
                PlusIcon(color = TrackerColors.Peach, size = 12.dp)
            }
        }
    }
}

@Composable
private fun StepIconButton(
    onClick: () -> Unit,
    accent: Boolean = false,
    content: @Composable () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(7.dp)
    val bg = if (accent) TrackerColors.PeachDark else TrackerColors.SurfaceElevated
    val border = if (accent) TrackerColors.Peach.copy(alpha = 0.45f) else TrackerColors.Border

    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .clickable(onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
