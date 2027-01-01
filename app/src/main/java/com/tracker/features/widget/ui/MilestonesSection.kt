package com.tracker.features.widget.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.tracker.features.widget.domain.WidgetMilestoneItem

@Composable
fun MilestonesSection(
    items: List<WidgetMilestoneItem>,
    colors: WidgetThemeColors
) {
    // Header + up to 4 rows = max 5 direct children (<= 10 Glance Column limit)
    Column(modifier = GlanceModifier.fillMaxWidth()) {
        Text(
            text = "MILESTONES",
            modifier = GlanceModifier.padding(bottom = 6.dp),
            style = TextStyle(
                color = colors.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        )

        if (items.isEmpty()) {
            Text(
                text = "No milestones yet",
                modifier = GlanceModifier.padding(top = 2.dp),
                style = TextStyle(
                    color = colors.textMuted,
                    fontSize = 14.sp
                )
            )
        } else {
            items.forEach { item ->
                MilestoneRow(item = item, colors = colors)
            }
        }
    }
}

@Composable
private fun MilestoneRow(
    item: WidgetMilestoneItem,
    colors: WidgetThemeColors
) {
    Column(
        modifier = GlanceModifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
    ) {
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .padding(bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.title,
                modifier = GlanceModifier.defaultWeight(),
                maxLines = 1,
                style = TextStyle(
                    color = colors.textPrimary,
                    fontSize = 15.sp
                )
            )
            Spacer(modifier = GlanceModifier.width(8.dp))
            Text(
                text = item.label,
                maxLines = 1,
                style = TextStyle(
                    color = colors.accent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            )
        }
        LinearProgressIndicator(
            progress = item.fraction.coerceIn(0f, 1f),
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(5.dp),
            color = colors.accent,
            backgroundColor = colors.progressTrack
        )
    }
}
