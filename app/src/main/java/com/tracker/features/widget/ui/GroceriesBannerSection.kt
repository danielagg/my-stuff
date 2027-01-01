package com.tracker.features.widget.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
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
import com.tracker.R
import com.tracker.features.groceries.ui.GroceryPopupActivity
import com.tracker.features.widget.domain.WidgetGrocerySummary

@Composable
fun GroceriesBannerSection(
    summary: WidgetGrocerySummary,
    colors: WidgetThemeColors
) {
    val openStoreAction = actionStartActivity<GroceryPopupActivity>()
    val statusText = if (summary.remainingCount == 0) {
        "All bought"
    } else {
        "${summary.remainingCount} left"
    }
    val statusColor = if (summary.remainingCount == 0) {
        colors.accent
    } else {
        colors.textSecondary
    }

    val cardModifier = GlanceModifier
        .fillMaxWidth()
        .cornerRadius(10.dp)
        .let {
            if (colors.useGlass) {
                it.background(ImageProvider(R.drawable.widget_glass_chip))
            } else {
                it.background(colors.surface)
            }
        }
        .clickable(openStoreAction)
        .padding(horizontal = 12.dp, vertical = 10.dp)

    Box(
        modifier = GlanceModifier
            .fillMaxWidth()
            .padding(top = 10.dp)
    ) {
        Row(
            modifier = cardModifier,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = "Groceries",
                    style = TextStyle(
                        color = colors.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
                Text(
                    text = statusText,
                    style = TextStyle(
                        color = statusColor,
                        fontSize = 13.sp
                    )
                )
            }

            Box(
                modifier = GlanceModifier
                    .cornerRadius(8.dp)
                    .background(colors.accent)
                    .clickable(openStoreAction)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "I'm at the store",
                    style = TextStyle(
                        color = colors.onAccent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}
