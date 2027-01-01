package com.tracker.features.widget.ui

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
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import com.tracker.features.widget.actions.ToggleDailyTaskAction
import com.tracker.features.widget.actions.WidgetActionKeys
import com.tracker.features.widget.domain.WidgetDailyItem

@Composable
fun DailySection(
    items: List<WidgetDailyItem>,
    colors: WidgetThemeColors
) {
    // Header + up to 8 rows = max 9 direct children (<= 10 Glance Column limit)
    Column(modifier = GlanceModifier.fillMaxWidth()) {
        Text(
            text = "TODAY",
            modifier = GlanceModifier.padding(bottom = 6.dp),
            style = TextStyle(
                color = colors.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        )

        if (items.isEmpty()) {
            Text(
                text = "No daily tasks",
                modifier = GlanceModifier.padding(top = 2.dp),
                style = TextStyle(
                    color = colors.textMuted,
                    fontSize = 14.sp
                )
            )
        } else {
            items.forEach { item ->
                DailyTaskRow(item = item, colors = colors)
            }
        }
    }
}

@Composable
private fun DailyTaskRow(
    item: WidgetDailyItem,
    colors: WidgetThemeColors
) {
    val toggleAction = actionRunCallback<ToggleDailyTaskAction>(
        actionParametersOf(WidgetActionKeys.TaskId to item.id)
    )

    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .clickable(toggleAction)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (item.isCompletedToday) {
            Box(
                modifier = GlanceModifier
                    .size(22.dp)
                    .cornerRadius(5.dp)
                    .background(colors.accent),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✓",
                    style = TextStyle(
                        color = colors.onAccent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        } else {
            Box(
                modifier = GlanceModifier
                    .size(22.dp)
                    .cornerRadius(5.dp)
                    .background(colors.border)
                    .padding(1.5.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = GlanceModifier
                        .size(19.dp)
                        .cornerRadius(4.dp)
                        .background(colors.checkboxFillEmpty)
                ) {}
            }
        }

        Spacer(modifier = GlanceModifier.width(11.dp))

        Text(
            text = item.title,
            modifier = GlanceModifier.defaultWeight(),
            maxLines = 1,
            style = TextStyle(
                color = if (item.isCompletedToday) colors.textMuted else colors.textPrimary,
                fontSize = 16.sp,
                textDecoration = if (item.isCompletedToday) TextDecoration.LineThrough else TextDecoration.None
            )
        )
    }
}
