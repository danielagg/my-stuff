package com.tracker2027.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.tracker2027.core.designsystem.theme.TrackerColors
import com.tracker2027.core.designsystem.theme.TrackerTypography

@Composable
fun PeachButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.4f)
            .clip(shape)
            .background(TrackerColors.Peach)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicText(
            text = text,
            style = TrackerTypography.Label.copy(color = TrackerColors.OnPeach)
        )
    }
}

@Composable
fun GhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color = TrackerColors.TextPrimary,
    borderColor: Color = TrackerColors.Border,
    padding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(padding),
        contentAlignment = Alignment.Center
    ) {
        BasicText(
            text = text,
            style = TrackerTypography.Label.copy(color = textColor)
        )
    }
}

@Composable
fun MinimalChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(6.dp)
    val bg = if (selected) TrackerColors.PeachDark else TrackerColors.Surface
    val border = if (selected) TrackerColors.Peach else TrackerColors.Border
    val fg = if (selected) TrackerColors.Peach else TrackerColors.TextSecondary

    Box(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicText(
            text = text,
            style = TrackerTypography.Caption.copy(color = fg)
        )
    }
}
