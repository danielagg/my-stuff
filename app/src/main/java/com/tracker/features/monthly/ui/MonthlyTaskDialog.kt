package com.tracker.features.monthly.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.tracker.core.designsystem.components.GhostButton
import com.tracker.core.designsystem.components.MinimalCheckbox
import com.tracker.core.designsystem.components.MinimalDialog
import com.tracker.core.designsystem.components.MinimalTextField
import com.tracker.core.designsystem.components.PeachButton
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.core.designsystem.theme.TrackerTypography
import com.tracker.features.monthly.domain.Deadline
import com.tracker.features.monthly.domain.DeleteScope
import com.tracker.features.monthly.domain.MonthlyTask
import com.tracker.features.monthly.domain.RecurrenceRule
import com.tracker.features.monthly.domain.ReminderPolicy
import java.time.YearMonth

@Composable
fun MonthlyTaskDialog(
    month: YearMonth,
    existingTask: MonthlyTask?,
    onDismiss: () -> Unit,
    onSaveNew: (title: String, deadline: Deadline, repeatsMonthly: Boolean, policy: ReminderPolicy) -> Unit,
    onSaveEdit: (MonthlyTask) -> Unit,
    onDelete: (id: String, scope: DeleteScope) -> Unit
) {
    val isEditing = existingTask != null
    val initialExact = existingTask?.deadline is Deadline.Exact
    val initialPolicy = existingTask?.reminderPolicy
        ?: if (initialExact) ReminderPolicy.DaysBefore(7) else ReminderPolicy.EveryMonday
    val initialPresetDays = setOf(7, 3, 1)
    val initialCustom = initialExact &&
        initialPolicy is ReminderPolicy.DaysBefore &&
        initialPolicy.days !in initialPresetDays

    var title by remember(existingTask) { mutableStateOf(existingTask?.title.orEmpty()) }
    var isExact by remember(existingTask) { mutableStateOf(initialExact) }
    var dayText by remember(existingTask) {
        val day = (existingTask?.deadline as? Deadline.Exact)?.date?.dayOfMonth
        mutableStateOf(day?.toString().orEmpty())
    }
    var repeatsMonthly by remember(existingTask) { mutableStateOf(false) }
    var reminderPolicy by remember(existingTask) { mutableStateOf(initialPolicy) }
    var isCustomDays by remember(existingTask) { mutableStateOf(initialCustom) }
    var customDaysText by remember(existingTask) {
        val days = (initialPolicy as? ReminderPolicy.DaysBefore)?.days ?: 5
        mutableStateOf(days.toString())
    }
    var showDeleteScopeChoice by remember(existingTask) { mutableStateOf(false) }

    val maxDay = month.lengthOfMonth()
    val parsedDay = dayText.toIntOrNull()
    val dayValid = !isExact || (parsedDay != null && parsedDay in 1..maxDay)
    val customDaysValid = !isExact || !isCustomDays || (customDaysText.toIntOrNull()?.let { it > 0 } == true)
    val canSave = title.isNotBlank() && dayValid && customDaysValid

    fun submit() {
        if (!canSave) return
        val deadline = if (isExact && parsedDay != null) {
            Deadline.Exact(month.atDay(parsedDay.coerceIn(1, maxDay)))
        } else {
            Deadline.Vague
        }
        if (existingTask != null) {
            onSaveEdit(
                existingTask.copy(
                    title = title.trim(),
                    deadline = deadline,
                    reminderPolicy = reminderPolicy
                )
            )
        } else {
            onSaveNew(title.trim(), deadline, repeatsMonthly, reminderPolicy)
        }
    }

    MinimalDialog(
        title = if (isEditing) "Edit Task" else "New Monthly Task",
        onDismiss = onDismiss
    ) {
        MinimalTextField(
            value = title,
            onValueChange = { title = it },
            placeholder = "Task title",
            autoFocus = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { submit() })
        )

        MonthlyDeadlinePicker(
            isExact = isExact,
            dayText = dayText,
            maxDay = maxDay,
            onSelectVague = {
                if (isExact) {
                    isExact = false
                    isCustomDays = false
                    reminderPolicy = ReminderPolicy.EveryMonday
                }
            },
            onSelectExact = {
                if (!isExact) {
                    isExact = true
                    isCustomDays = false
                    reminderPolicy = ReminderPolicy.DaysBefore(7)
                    if (dayText.isEmpty()) dayText = "1"
                }
            },
            onDayTextChange = { dayText = it }
        )

        if (!isEditing) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { repeatsMonthly = !repeatsMonthly }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MinimalCheckbox(checked = repeatsMonthly, onToggle = { repeatsMonthly = !repeatsMonthly })
                BasicText(text = "Repeat every month (${month.year})", style = TrackerTypography.Body)
            }
        }

        MonthlyReminderPicker(
            isExactDeadline = isExact,
            reminderPolicy = reminderPolicy,
            isCustomDays = isCustomDays,
            customDaysText = customDaysText,
            onPolicyChange = { reminderPolicy = it },
            onCustomModeChange = { isCustomDays = it },
            onCustomDaysChange = { customDaysText = it }
        )

        if (existingTask != null && showDeleteScopeChoice) {
            DeleteScopeRow(
                onSingleMonth = { onDelete(existingTask.id, DeleteScope.SINGLE_MONTH) },
                onThisAndFuture = { onDelete(existingTask.id, DeleteScope.THIS_AND_FUTURE) }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)
        ) {
            if (existingTask != null) {
                GhostButton(
                    text = "Delete",
                    textColor = TrackerColors.Danger,
                    borderColor = TrackerColors.Border,
                    onClick = {
                        if (existingTask.recurrence is RecurrenceRule.Monthly) {
                            showDeleteScopeChoice = !showDeleteScopeChoice
                        } else {
                            onDelete(existingTask.id, DeleteScope.SINGLE_MONTH)
                        }
                    }
                )
            }
            PeachButton(
                text = if (isEditing) "Save" else "Add",
                enabled = canSave,
                onClick = ::submit,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
