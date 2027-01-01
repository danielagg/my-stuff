package com.tracker.features.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.core.designsystem.theme.TrackerTypography
import com.tracker.features.settings.domain.AccentColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccentColorPicker(
    selected: AccentColor,
    onSelect: (AccentColor) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm),
        verticalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)
    ) {
        AccentColor.entries.forEach { accent ->
            val isSelected = accent == selected
            val accentColor = Color(accent.accentArgb)
            val surfaceColor = if (isSelected) Color(accent.accentDarkArgb) else TrackerColors.Surface
            val borderColor = if (isSelected) accentColor else TrackerColors.Border
            val textColor = if (isSelected) TrackerColors.TextPrimary else TrackerColors.TextSecondary
            val shape = RoundedCornerShape(10.dp)

            Row(
                modifier = Modifier
                    .clip(shape)
                    .background(surfaceColor)
                    .border(1.dp, borderColor, shape)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(accent)
                    }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                BasicText(
                    text = accent.label,
                    style = TrackerTypography.Label.copy(color = textColor)
                )
            }
        }
    }
}
