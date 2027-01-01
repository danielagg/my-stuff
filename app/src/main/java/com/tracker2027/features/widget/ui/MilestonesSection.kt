package com.tracker2027.features.widget.ui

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
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.tracker2027.features.widget.domain.WidgetMilestoneItem

@Composable
fun MilestonesSection(items: List<WidgetMilestoneItem>) {
    Column(modifier = GlanceModifier.fillMaxWidth()) {
        Text(
            text = "MILESTONES",
            style = TextStyle(
                color = WidgetColors.TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        )
        Spacer(modifier = GlanceModifier.height(6.dp))

        if (items.isEmpty()) {
            Text(
                text = "No milestones yet",
                style = TextStyle(
                    color = WidgetColors.TextMuted,
                    fontSize = 12.sp
                )
            )
        } else {
            items.forEachIndexed { index, item ->
                MilestoneRow(item = item)
                if (index < items.lastIndex) {
                    Spacer(modifier = GlanceModifier.height(7.dp))
                }
            }
        }
    }
}

@Composable
private fun MilestoneRow(item: WidgetMilestoneItem) {
    Column(modifier = GlanceModifier.fillMaxWidth()) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.title,
                modifier = GlanceModifier.defaultWeight(),
                maxLines = 1,
                style = TextStyle(
                    color = WidgetColors.TextPrimary,
                    fontSize = 12.sp
                )
            )
            Spacer(modifier = GlanceModifier.width(8.dp))
            Text(
                text = item.label,
                maxLines = 1,
                style = TextStyle(
                    color = WidgetColors.Peach,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            )
        }
        Spacer(modifier = GlanceModifier.height(3.dp))
        LinearProgressIndicator(
            progress = item.fraction.coerceIn(0f, 1f),
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(3.dp),
            color = WidgetColors.Peach,
            backgroundColor = WidgetColors.ProgressTrack
        )
    }
}
