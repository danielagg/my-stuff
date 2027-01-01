package com.tracker.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tracker.core.designsystem.theme.TrackerColors

@Composable
fun MinimalCheckbox(
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    touchTargetSize: Dp = 36.dp
) {
    val haptic = LocalHapticFeedback.current
    val fillColor by animateColorAsState(
        targetValue = if (checked) TrackerColors.Peach else Color.Transparent,
        label = "checkbox_fill"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) TrackerColors.Peach else TrackerColors.Border,
        label = "checkbox_border"
    )
    val shape = RoundedCornerShape(6.dp)

    Box(
        modifier = modifier
            .size(touchTargetSize.coerceAtLeast(size))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggle()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(fillColor)
                .border(1.5.dp, borderColor, shape),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Canvas(modifier = Modifier.size(size * 0.56f)) {
                    val stroke = 2.dp.toPx()
                    val w = this.size.width
                    val h = this.size.height
                    drawLine(
                        color = TrackerColors.OnPeach,
                        start = Offset(w * 0.12f, h * 0.52f),
                        end = Offset(w * 0.42f, h * 0.82f),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = TrackerColors.OnPeach,
                        start = Offset(w * 0.42f, h * 0.82f),
                        end = Offset(w * 0.88f, h * 0.22f),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}
