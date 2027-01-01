package com.tracker2027.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tracker2027.core.designsystem.theme.TrackerColors

@Composable
fun MinimalProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 5.dp
) {
    val clamped by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        label = "milestone_progress"
    )
    val shape = RoundedCornerShape(3.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(TrackerColors.ProgressTrack)
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .fillMaxHeight()
                    .clip(shape)
                    .background(TrackerColors.Peach)
            )
        }
    }
}
