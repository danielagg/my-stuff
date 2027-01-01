package com.tracker.features.monthly.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.tracker.core.designsystem.components.GhostButton
import com.tracker.core.designsystem.components.MinimalChip
import com.tracker.core.designsystem.components.MinimalTextField
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.core.designsystem.theme.TrackerTypography
import com.tracker.features.monthly.domain.ReminderPolicy

@Composable
internal fun DeleteScopeRow(
    onSingleMonth: () -> Unit,
    onThisAndFuture: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)) {
        BasicText(text = "DELETE RECURRING TASK", style = TrackerTypography.SectionHeader)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)
        ) {
            GhostButton(
                text = "This month",
                textColor = TrackerColors.Danger,
                borderColor = TrackerColors.Danger,
                onClick = onSingleMonth,
                modifier = Modifier.weight(1f)
            )
            GhostButton(
                text = "This & future",
                textColor = TrackerColors.Danger,
                borderColor = TrackerColors.Danger,
                onClick = onThisAndFuture,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
internal fun MonthlyDeadlinePicker(
    isExact: Boolean,
    dayText: String,
    maxDay: Int,
    onSelectVague: () -> Unit,
    onSelectExact: () -> Unit,
    onDayTextChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)) {
        BasicText(text = "DEADLINE", style = TrackerTypography.SectionHeader)
        Row(horizontalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)) {
            MinimalChip(text = "Vague", selected = !isExact, onClick = onSelectVague)
            MinimalChip(text = "Exact date", selected = isExact, onClick = onSelectExact)
        }
        if (isExact) {
            val parsed = dayText.toIntOrNull()
            val invalid = dayText.isNotEmpty() && (parsed == null || parsed !in 1..maxDay)
            MinimalTextField(
                value = dayText,
                onValueChange = { onDayTextChange(it.filter { ch -> ch.isDigit() }.take(2)) },
                placeholder = "Day of month (1–$maxDay)",
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                )
            )
            if (invalid) {
                BasicText(
                    text = "Enter a day between 1 and $maxDay",
                    style = TrackerTypography.Caption.copy(color = TrackerColors.Danger)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MonthlyReminderPicker(
    isExactDeadline: Boolean,
    reminderPolicy: ReminderPolicy,
    isCustomDays: Boolean,
    customDaysText: String,
    onPolicyChange: (ReminderPolicy) -> Unit,
    onCustomModeChange: (Boolean) -> Unit,
    onCustomDaysChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)) {
        BasicText(text = "REMINDER", style = TrackerTypography.SectionHeader)

        if (isExactDeadline) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm),
                verticalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)
            ) {
                MinimalChip(
                    text = "1 wk",
                    selected = !isCustomDays && reminderPolicy == ReminderPolicy.DaysBefore(7),
                    onClick = {
                        onCustomModeChange(false)
                        onPolicyChange(ReminderPolicy.DaysBefore(7))
                    }
                )
                MinimalChip(
                    text = "3d",
                    selected = !isCustomDays && reminderPolicy == ReminderPolicy.DaysBefore(3),
                    onClick = {
                        onCustomModeChange(false)
                        onPolicyChange(ReminderPolicy.DaysBefore(3))
                    }
                )
                MinimalChip(
                    text = "1d",
                    selected = !isCustomDays && reminderPolicy == ReminderPolicy.DaysBefore(1),
                    onClick = {
                        onCustomModeChange(false)
                        onPolicyChange(ReminderPolicy.DaysBefore(1))
                    }
                )
                MinimalChip(
                    text = "Custom",
                    selected = isCustomDays,
                    onClick = {
                        onCustomModeChange(true)
                        val days = customDaysText.toIntOrNull()?.coerceIn(1, 365) ?: 5
                        onPolicyChange(ReminderPolicy.DaysBefore(days))
                    }
                )
                MinimalChip(
                    text = "Off",
                    selected = !isCustomDays && reminderPolicy == ReminderPolicy.Off,
                    onClick = {
                        onCustomModeChange(false)
                        onPolicyChange(ReminderPolicy.Off)
                    }
                )
            }

            if (isCustomDays) {
                MinimalTextField(
                    value = customDaysText,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(3)
                        onCustomDaysChange(digits)
                        val parsed = digits.toIntOrNull()
                        if (parsed != null && parsed > 0) {
                            onPolicyChange(ReminderPolicy.DaysBefore(parsed))
                        }
                    },
                    placeholder = "Days before due date",
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    )
                )
            }
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm),
                verticalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)
            ) {
                MinimalChip(
                    text = "Every Mon",
                    selected = reminderPolicy == ReminderPolicy.EveryMonday,
                    onClick = { onPolicyChange(ReminderPolicy.EveryMonday) }
                )
                MinimalChip(
                    text = "Off",
                    selected = reminderPolicy == ReminderPolicy.Off,
                    onClick = { onPolicyChange(ReminderPolicy.Off) }
                )
            }
        }
    }
}
