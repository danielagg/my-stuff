package com.tracker.features.groceries.ui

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
import com.tracker.core.designsystem.components.MinimalCheckbox
import com.tracker.core.designsystem.icons.CloseIcon
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.core.designsystem.theme.TrackerTypography

@Composable
internal fun GroceryItemRow(
    item: GroceryItemUi,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nameStyle = if (item.isChecked) {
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
            .clickable(onClick = onToggle)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MinimalCheckbox(
            checked = item.isChecked,
            onToggle = onToggle
        )
        Spacer(modifier = Modifier.width(12.dp))
        BasicText(
            text = item.name,
            style = nameStyle,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(TrackerSpacing.Sm))
        Box(
            modifier = Modifier
                .clickable(onClick = onDelete)
                .padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            CloseIcon(
                color = TrackerColors.TextMuted,
                size = 14.dp
            )
        }
    }
}
