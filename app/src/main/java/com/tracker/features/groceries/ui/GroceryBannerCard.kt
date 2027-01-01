package com.tracker.features.groceries.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.tracker.core.designsystem.components.GhostButton
import com.tracker.core.designsystem.components.PeachButton
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.core.designsystem.theme.TrackerTypography

@Composable
fun GroceryBannerCard(
    uiState: GroceriesUiState,
    onOpenStoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    if (uiState.hasItems) {
        val statusText = if (uiState.remainingCount == 0) {
            "All bought"
        } else {
            "${uiState.remainingCount} left"
        }
        val statusColor = if (uiState.remainingCount == 0) {
            TrackerColors.Peach
        } else {
            TrackerColors.TextSecondary
        }

        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = TrackerSpacing.Md, vertical = TrackerSpacing.Sm)
                .clip(shape)
                .background(TrackerColors.Surface)
                .border(1.dp, TrackerColors.Border, shape)
                .clickable(onClick = onOpenStoreClick)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                BasicText(
                    text = "Groceries",
                    style = TrackerTypography.Title
                )
                BasicText(
                    text = statusText,
                    style = TrackerTypography.Caption.copy(color = statusColor)
                )
            }
            PeachButton(
                text = "I'm at the store",
                onClick = onOpenStoreClick
            )
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = TrackerSpacing.Md, vertical = TrackerSpacing.Sm)
                .clip(shape)
                .border(1.dp, TrackerColors.BorderSubtle, shape)
                .clickable(onClick = onOpenStoreClick)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicText(
                text = "Groceries",
                style = TrackerTypography.BodyMuted
            )
            GhostButton(
                text = "Add",
                onClick = onOpenStoreClick,
                textColor = TrackerColors.TextSecondary,
                borderColor = TrackerColors.Border,
                padding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}
