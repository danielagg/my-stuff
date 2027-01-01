package com.tracker.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.tracker.core.designsystem.components.MinimalDivider
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.core.designsystem.theme.TrackerTypography
import com.tracker.features.birthdays.ui.BirthdaysUiState
import com.tracker.features.groceries.ui.GroceriesUiState

@Composable
fun MoreScreen(
    birthdaysState: BirthdaysUiState,
    groceriesState: GroceriesUiState,
    onOpenBirthdays: () -> Unit,
    onOpenGroceries: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val birthdaySubtitle = birthdaysState.items.firstOrNull()?.let { next ->
        "Next: ${next.birthday.name} · ${next.countdownLabel}"
    } ?: "Store family & friends birthdays"

    val groceriesSubtitle = when {
        !groceriesState.hasItems -> "Empty list"
        groceriesState.remainingCount == 0 -> "All bought"
        else -> "${groceriesState.remainingCount} left"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrackerColors.Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = TrackerSpacing.Md, vertical = TrackerSpacing.Md)
        ) {
            BasicText(text = "More", style = TrackerTypography.ScreenTitle)
        }

        MinimalDivider()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = TrackerSpacing.Md,
                    end = TrackerSpacing.Md,
                    top = TrackerSpacing.Lg,
                    bottom = TrackerSpacing.Xl
                ),
            verticalArrangement = Arrangement.spacedBy(TrackerSpacing.Lg)
        ) {
            MoreSection(title = "SPECIALS") {
                MoreItemCard(
                    title = "Birthdays",
                    subtitle = birthdaySubtitle,
                    badge = birthdaysState.items.size.takeIf { it > 0 }?.toString(),
                    onClick = onOpenBirthdays
                )
                MoreItemCard(
                    title = "Groceries",
                    subtitle = groceriesSubtitle,
                    badge = groceriesState.remainingCount.takeIf { it > 0 }?.toString(),
                    onClick = onOpenGroceries
                )
            }

            MoreSection(title = "APP") {
                MoreItemCard(
                    title = "Settings",
                    subtitle = "Accent color, widget transparency & glass",
                    badge = null,
                    onClick = onOpenSettings
                )
            }
        }
    }
}

@Composable
private fun MoreSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)
    ) {
        BasicText(text = title, style = TrackerTypography.SectionHeader)
        content()
    }
}

@Composable
private fun MoreItemCard(
    title: String,
    subtitle: String,
    badge: String?,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(TrackerColors.Surface)
            .border(1.dp, TrackerColors.Border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = TrackerSpacing.Md, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            BasicText(text = title, style = TrackerTypography.Title)
            BasicText(text = subtitle, style = TrackerTypography.Caption)
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (badge != null) {
                BasicText(
                    text = badge,
                    style = TrackerTypography.Label.copy(color = TrackerColors.Peach)
                )
            }
            BasicText(
                text = "›",
                style = TrackerTypography.Title.copy(color = TrackerColors.TextSecondary)
            )
        }
    }
}
