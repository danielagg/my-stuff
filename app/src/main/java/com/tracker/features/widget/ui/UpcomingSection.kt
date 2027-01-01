package com.tracker.features.widget.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.action.Action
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
import androidx.glance.text.TextStyle
import com.tracker.features.widget.actions.ToggleMonthlyTaskAction
import com.tracker.features.widget.actions.WidgetActionKeys
import com.tracker.features.widget.domain.WidgetUpcomingBirthday
import com.tracker.features.widget.domain.WidgetUpcomingItem

@Composable
fun UpcomingSection(
    birthdays: List<WidgetUpcomingBirthday>,
    items: List<WidgetUpcomingItem>,
    openAppAction: Action,
    colors: WidgetThemeColors
) {
    // Header + up to 2 birthdays + up to 5 tasks = max 8 direct children (<= 10 Glance limit)
    Column(modifier = GlanceModifier.fillMaxWidth()) {
        Text(
            text = "NEXT",
            modifier = GlanceModifier.padding(bottom = 6.dp),
            style = TextStyle(
                color = colors.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        )

        if (birthdays.isEmpty() && items.isEmpty()) {
            Text(
                text = "All clear",
                modifier = GlanceModifier.padding(top = 2.dp),
                style = TextStyle(
                    color = colors.textMuted,
                    fontSize = 14.sp
                )
            )
        } else {
            birthdays.forEach { birthday ->
                UpcomingBirthdayRow(
                    birthday = birthday,
                    openAppAction = openAppAction,
                    colors = colors
                )
            }
            items.forEach { item ->
                UpcomingTaskRow(item = item, colors = colors)
            }
        }
    }
}

@Composable
private fun UpcomingBirthdayRow(
    birthday: WidgetUpcomingBirthday,
    openAppAction: Action,
    colors: WidgetThemeColors
) {
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .clickable(openAppAction)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = GlanceModifier
                .size(22.dp)
                .cornerRadius(11.dp)
                .background(if (birthday.isToday) colors.accent else colors.surface),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "★",
                style = TextStyle(
                    color = if (birthday.isToday) colors.onAccent else colors.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Spacer(modifier = GlanceModifier.width(11.dp))

        Text(
            text = birthday.name,
            modifier = GlanceModifier.defaultWeight(),
            maxLines = 1,
            style = TextStyle(
                color = if (birthday.isToday) colors.accent else colors.textPrimary,
                fontSize = 16.sp,
                fontWeight = if (birthday.isToday) FontWeight.Medium else FontWeight.Normal
            )
        )

        Spacer(modifier = GlanceModifier.width(8.dp))

        Text(
            text = birthday.subtitle,
            maxLines = 1,
            style = TextStyle(
                color = colors.accent,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

@Composable
private fun UpcomingTaskRow(
    item: WidgetUpcomingItem,
    colors: WidgetThemeColors
) {
    val toggleAction = actionRunCallback<ToggleMonthlyTaskAction>(
        actionParametersOf(WidgetActionKeys.TaskId to item.id)
    )

    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .clickable(toggleAction)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = GlanceModifier
                .size(22.dp)
                .cornerRadius(5.dp)
                .background(if (item.isOverdue) colors.accent else colors.border)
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

        Spacer(modifier = GlanceModifier.width(11.dp))

        Text(
            text = item.title,
            modifier = GlanceModifier.defaultWeight(),
            maxLines = 1,
            style = TextStyle(
                color = colors.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal
            )
        )

        Spacer(modifier = GlanceModifier.width(8.dp))

        Text(
            text = item.subtitle,
            maxLines = 1,
            style = TextStyle(
                color = if (item.isOverdue) colors.accent else colors.textSecondary,
                fontSize = 13.sp,
                fontWeight = if (item.isOverdue) FontWeight.Medium else FontWeight.Normal
            )
        )
    }
}
