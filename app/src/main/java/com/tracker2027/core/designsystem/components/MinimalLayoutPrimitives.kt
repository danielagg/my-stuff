package com.tracker2027.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tracker2027.core.designsystem.theme.TrackerColors
import com.tracker2027.core.designsystem.theme.TrackerSpacing
import com.tracker2027.core.designsystem.theme.TrackerTypography

@Composable
fun MinimalDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(TrackerColors.BorderSubtle)
    )
}

@Composable
fun MinimalEmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp, horizontal = TrackerSpacing.Lg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BasicText(text = title, style = TrackerTypography.Title.copy(color = TrackerColors.TextSecondary))
        Spacer(modifier = Modifier.height(TrackerSpacing.Xs))
        BasicText(text = subtitle, style = TrackerTypography.Caption.copy(color = TrackerColors.TextMuted))
    }
}
