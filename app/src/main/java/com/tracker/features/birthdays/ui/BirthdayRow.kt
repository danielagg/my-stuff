package com.tracker.features.birthdays.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.core.designsystem.theme.TrackerTypography

@Composable
fun BirthdayRow(
    item: BirthdayItemUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(10.dp)
    val badgeShape = RoundedCornerShape(6.dp)
    val isSoon = item.daysUntil <= 1L
    val subtitle = buildString {
        append(item.dateLabel)
        item.ageLabel?.let {
            append(" · ")
            append(it)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(TrackerColors.Surface)
            .border(1.dp, TrackerColors.Border, cardShape)
            .clickable(onClick = onClick)
            .padding(horizontal = TrackerSpacing.Md, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            BasicText(
                text = item.birthday.name,
                style = TrackerTypography.Title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            BasicText(
                text = subtitle,
                style = TrackerTypography.Caption,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(TrackerSpacing.Sm))

        Box(
            modifier = Modifier
                .clip(badgeShape)
                .background(if (isSoon) TrackerColors.PeachDark else TrackerColors.SurfaceElevated)
                .border(
                    width = 1.dp,
                    color = if (isSoon) TrackerColors.Peach else TrackerColors.Border,
                    shape = badgeShape
                )
                .padding(horizontal = 10.dp, vertical = 5.dp),
            contentAlignment = Alignment.Center
        ) {
            BasicText(
                text = item.countdownLabel,
                style = TrackerTypography.Caption.copy(
                    color = if (isSoon) TrackerColors.Peach else TrackerColors.TextSecondary
                )
            )
        }
    }
}
