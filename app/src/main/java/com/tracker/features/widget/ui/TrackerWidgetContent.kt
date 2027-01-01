package com.tracker.features.widget.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionStartActivity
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
import com.tracker.core.time.MondayWeekCalendar
import com.tracker.features.widget.domain.WidgetSnapshot

@Composable
fun TrackerWidgetContent(snapshot: WidgetSnapshot) {
    val context = LocalContext.current
    val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)

    val headerModifier = if (launchIntent != null) {
        GlanceModifier
            .fillMaxWidth()
            .clickable(actionStartActivity(launchIntent))
    } else {
        GlanceModifier.fillMaxWidth()
    }

    // Strictly <= 7 direct children (Glance Column enforces max 10 children)
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(16.dp)
            .background(WidgetColors.Background)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = headerModifier,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "My Stuff",
                style = TextStyle(
                    color = WidgetColors.Peach,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.width(8.dp))
            Text(
                text = MondayWeekCalendar.formatTodayHeader(snapshot.today),
                style = TextStyle(
                    color = WidgetColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal
                )
            )
        }

        snapshot.grocerySummary?.let { groceries ->
            GroceriesBannerSection(summary = groceries)
        }

        WidgetDivider()
        UpcomingSection(items = snapshot.upcomingTasks)
        WidgetDivider()
        DailySection(items = snapshot.dailyTasks)
        WidgetDivider()
        MilestonesSection(items = snapshot.milestones)
    }
}

@Composable
private fun WidgetDivider() {
    Box(
        modifier = GlanceModifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
    ) {
        Box(
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(1.dp)
                .background(WidgetColors.Divider)
        ) {}
    }
}
