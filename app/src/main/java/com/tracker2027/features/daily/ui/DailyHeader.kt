package com.tracker2027.features.daily.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.tracker2027.core.designsystem.icons.PlusIcon
import com.tracker2027.core.designsystem.theme.TrackerColors
import com.tracker2027.core.designsystem.theme.TrackerSpacing
import com.tracker2027.core.designsystem.theme.TrackerTypography
import com.tracker2027.core.time.MondayWeekCalendar

@Composable
internal fun DailyHeader(
    uiState: DailyUiState,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = TrackerSpacing.Md, vertical = TrackerSpacing.Md),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            BasicText(text = "Daily", style = TrackerTypography.ScreenTitle)
            BasicText(
                text = MondayWeekCalendar.formatTodayHeader(uiState.today),
                style = TrackerTypography.BodyMuted
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(TrackerSpacing.Md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (uiState.totalCount > 0) {
                val countColor = if (uiState.completedCount == uiState.totalCount) {
                    TrackerColors.Peach
                } else {
                    TrackerColors.TextSecondary
                }
                BasicText(
                    text = "${uiState.completedCount} / ${uiState.totalCount}",
                    style = TrackerTypography.Label.copy(color = countColor)
                )
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(TrackerColors.Peach)
                    .clickable(onClick = onAddClick),
                contentAlignment = Alignment.Center
            ) {
                PlusIcon(color = TrackerColors.OnPeach, size = 16.dp)
            }
        }
    }
}
