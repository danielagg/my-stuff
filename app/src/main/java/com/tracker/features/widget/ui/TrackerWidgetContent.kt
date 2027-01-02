package com.tracker.features.widget.ui

import android.content.ComponentName
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.tracker.R
import com.tracker.core.time.MondayWeekCalendar
import com.tracker.features.widget.domain.WidgetSnapshot

@Composable
fun TrackerWidgetContent(snapshot: WidgetSnapshot) {
    val context = LocalContext.current
    val colors = WidgetThemeColors.from(snapshot.settings)
    val openAppAction = actionStartActivity(
        ComponentName(context.packageName, "com.tracker.app.MainActivity")
    )

    val innerModifier = GlanceModifier
        .fillMaxSize()
        .let {
            if (colors.useGlass) {
                it.background(ImageProvider(R.drawable.widget_glass_overlay))
            } else {
                it
            }
        }
        .padding(horizontal = 18.dp, vertical = 16.dp)

    val openButtonModifier = GlanceModifier
        .cornerRadius(8.dp)
        .let {
            if (colors.useGlass) {
                it.background(ImageProvider(R.drawable.widget_glass_chip))
            } else {
                it.background(colors.surface)
            }
        }
        .clickable(openAppAction)
        .padding(horizontal = 11.dp, vertical = 6.dp)

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(18.dp)
            .background(colors.background)
    ) {
        // Strictly <= 8 direct children (Glance Column enforces max 10 children)
        Column(modifier = innerModifier) {
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .clickable(openAppAction),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My Stuff",
                    style = TextStyle(
                        color = colors.accent,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = GlanceModifier.width(10.dp))
                Text(
                    text = MondayWeekCalendar.formatTodayHeader(snapshot.today),
                    modifier = GlanceModifier.defaultWeight(),
                    maxLines = 1,
                    style = TextStyle(
                        color = colors.textSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal
                    )
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Box(
                    modifier = openButtonModifier,
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Open ↗",
                        style = TextStyle(
                            color = colors.accent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }

            snapshot.grocerySummary?.let { groceries ->
                GroceriesBannerSection(summary = groceries, colors = colors)
            }

            WidgetDivider(colors = colors)
            DailySection(items = snapshot.dailyTasks, colors = colors)
            WidgetDivider(colors = colors)
            UpcomingSection(
                birthdays = snapshot.upcomingBirthdays,
                items = snapshot.upcomingTasks,
                openAppAction = openAppAction,
                colors = colors
            )
            WidgetDivider(colors = colors)
            MilestonesSection(items = snapshot.milestones, colors = colors)
        }
    }
}

@Composable
private fun WidgetDivider(colors: WidgetThemeColors) {
    Box(
        modifier = GlanceModifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Box(
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.divider)
        ) {}
    }
}
