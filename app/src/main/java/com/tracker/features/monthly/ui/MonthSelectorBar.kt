package com.tracker.features.monthly.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.core.designsystem.theme.TrackerTypography
import com.tracker.core.time.MondayWeekCalendar
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun MonthSelectorBar(
    selectedMonth: YearMonth,
    monthsWithIncompleteTasks: Set<YearMonth>,
    onSelectMonth: (YearMonth) -> Unit,
    modifier: Modifier = Modifier
) {
    val months = remember(selectedMonth.year) {
        MondayWeekCalendar.monthsInYear(selectedMonth.year)
    }
    val listState = rememberLazyListState()

    LaunchedEffect(selectedMonth) {
        val index = months.indexOf(selectedMonth)
        if (index >= 0) {
            listState.animateScrollToItem((index - 1).coerceAtLeast(0))
        }
    }

    LazyRow(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = TrackerSpacing.Md),
        horizontalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)
    ) {
        itemsIndexed(months, key = { _, ym -> ym.toString() }) { _, month ->
            val isSelected = month == selectedMonth
            val hasIncomplete = month in monthsWithIncompleteTasks
            val label = month.month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
            val shape = RoundedCornerShape(8.dp)

            Column(
                modifier = Modifier
                    .clip(shape)
                    .background(if (isSelected) TrackerColors.PeachDark else Color.Transparent)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) TrackerColors.Peach else TrackerColors.BorderSubtle,
                        shape = shape
                    )
                    .clickable { onSelectMonth(month) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BasicText(
                    text = label,
                    style = TrackerTypography.Label.copy(
                        color = if (isSelected) TrackerColors.Peach else TrackerColors.TextSecondary
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(
                            if (hasIncomplete) TrackerColors.Peach else Color.Transparent
                        )
                )
            }
        }
    }
}
