package com.tracker.features.widget.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.tracker.features.groceries.ui.GroceryPopupActivity
import com.tracker.features.widget.domain.WidgetGrocerySummary

@Composable
fun GroceriesBannerSection(summary: WidgetGrocerySummary) {
    val openStoreAction = actionStartActivity<GroceryPopupActivity>()
    val statusText = if (summary.remainingCount == 0) {
        "All bought"
    } else {
        "${summary.remainingCount} left"
    }
    val statusColor = if (summary.remainingCount == 0) {
        WidgetColors.Peach
    } else {
        WidgetColors.TextSecondary
    }

    Box(
        modifier = GlanceModifier
            .fillMaxWidth()
            .padding(top = 10.dp)
    ) {
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .cornerRadius(10.dp)
                .background(WidgetColors.Surface)
                .clickable(openStoreAction)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = "Groceries",
                    style = TextStyle(
                        color = WidgetColors.TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
                Text(
                    text = statusText,
                    style = TextStyle(
                        color = statusColor,
                        fontSize = 11.sp
                    )
                )
            }

            Box(
                modifier = GlanceModifier
                    .cornerRadius(7.dp)
                    .background(WidgetColors.Peach)
                    .clickable(openStoreAction)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "I'm at the store",
                    style = TextStyle(
                        color = WidgetColors.OnPeach,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}
