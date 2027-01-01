package com.tracker2027.features.widget.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.tracker2027.features.widget.actions.ToggleMonthlyTaskAction
import com.tracker2027.features.widget.actions.WidgetActionKeys
import com.tracker2027.features.widget.domain.WidgetUpcomingItem

@Composable
fun UpcomingSection(items: List<WidgetUpcomingItem>) {
    Column(modifier = GlanceModifier.fillMaxWidth()) {
        Text(
            text = "NEXT",
            style = TextStyle(
                color = WidgetColors.TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        )
        Spacer(modifier = GlanceModifier.height(6.dp))

        if (items.isEmpty()) {
            Text(
                text = "All clear",
                style = TextStyle(
                    color = WidgetColors.TextMuted,
                    fontSize = 12.sp
                )
            )
        } else {
            items.forEachIndexed { index, item ->
                UpcomingTaskRow(item = item)
                if (index < items.lastIndex) {
                    Spacer(modifier = GlanceModifier.height(5.dp))
                }
            }
        }
    }
}

@Composable
private fun UpcomingTaskRow(item: WidgetUpcomingItem) {
    val toggleAction = actionRunCallback<ToggleMonthlyTaskAction>(
        actionParametersOf(WidgetActionKeys.TaskId to item.id)
    )

    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .clickable(toggleAction)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = GlanceModifier
                .size(16.dp)
                .cornerRadius(3.dp)
                .background(if (item.isOverdue) WidgetColors.Peach else WidgetColors.Border)
                .padding(1.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = GlanceModifier
                    .size(14.dp)
                    .cornerRadius(2.dp)
                    .background(WidgetColors.Background)
            ) {}
        }

        Spacer(modifier = GlanceModifier.width(9.dp))

        Text(
            text = item.title,
            modifier = GlanceModifier.defaultWeight(),
            maxLines = 1,
            style = TextStyle(
                color = WidgetColors.TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal
            )
        )

        Spacer(modifier = GlanceModifier.width(8.dp))

        Text(
            text = item.subtitle,
            maxLines = 1,
            style = TextStyle(
                color = if (item.isOverdue) WidgetColors.Peach else WidgetColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = if (item.isOverdue) FontWeight.Medium else FontWeight.Normal
            )
        )
    }
}
