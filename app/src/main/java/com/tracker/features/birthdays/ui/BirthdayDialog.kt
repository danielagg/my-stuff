package com.tracker.features.birthdays.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tracker.core.designsystem.components.GhostButton
import com.tracker.core.designsystem.components.MinimalChip
import com.tracker.core.designsystem.components.MinimalDialog
import com.tracker.core.designsystem.components.MinimalTextField
import com.tracker.core.designsystem.components.PeachButton
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.core.designsystem.theme.TrackerTypography
import com.tracker.features.birthdays.domain.Birthday
import java.time.YearMonth

private val MONTH_LABELS = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BirthdayDialog(
    editing: Birthday?,
    onDismiss: () -> Unit,
    onSave: (name: String, month: Int, day: Int, birthYear: Int?) -> Unit,
    onDelete: ((id: String) -> Unit)? = null
) {
    var name by remember(editing) { mutableStateOf(editing?.name.orEmpty()) }
    var selectedMonth by remember(editing) { mutableIntStateOf(editing?.month ?: 1) }
    var dayText by remember(editing) { mutableStateOf(editing?.day?.toString().orEmpty()) }
    var yearText by remember(editing) { mutableStateOf(editing?.birthYear?.toString().orEmpty()) }

    val maxDay = YearMonth.of(2024, selectedMonth).lengthOfMonth()
    val parsedDay = dayText.toIntOrNull()?.takeIf { it in 1..maxDay }
    val dayInvalid = dayText.isNotBlank() && parsedDay == null

    val parsedYear = yearText.takeIf { it.length == 4 }?.toIntOrNull()?.takeIf { it in 1900..2100 }
    val yearInvalid = yearText.isNotBlank() && parsedYear == null
    val canSave = name.isNotBlank() && parsedDay != null && !yearInvalid

    fun submit() {
        val day = parsedDay ?: return
        if (name.isNotBlank() && !yearInvalid) {
            onSave(name.trim(), selectedMonth, day, parsedYear)
        }
    }

    MinimalDialog(
        title = if (editing == null) "New Birthday" else "Edit Birthday",
        onDismiss = onDismiss
    ) {
        LabeledField("NAME") {
            MinimalTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = "e.g. Alex",
                autoFocus = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                )
            )
        }

        LabeledField("MONTH") {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MONTH_LABELS.forEachIndexed { index, label ->
                    val month = index + 1
                    MinimalChip(label, selectedMonth == month, { selectedMonth = month })
                }
            }
        }

        LabeledField("DAY (1–$maxDay)") {
            MinimalTextField(
                value = dayText,
                onValueChange = { dayText = it.filter(Char::isDigit).take(2) },
                placeholder = "e.g. 15",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next)
            )
            if (dayInvalid) {
                Spacer(modifier = Modifier.height(4.dp))
                BasicText(
                    text = "Enter a day between 1 and $maxDay",
                    style = TrackerTypography.Caption.copy(color = TrackerColors.Danger)
                )
            }
        }

        LabeledField("BIRTH YEAR (OPTIONAL)") {
            MinimalTextField(
                value = yearText,
                onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                placeholder = "e.g. 1995 (optional)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() })
            )
            if (yearInvalid) {
                Spacer(modifier = Modifier.height(4.dp))
                BasicText(
                    text = "Enter a 4-digit year",
                    style = TrackerTypography.Caption.copy(color = TrackerColors.Danger)
                )
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            if (editing != null && onDelete != null) {
                GhostButton(
                    text = "Delete",
                    onClick = { onDelete(editing.id) },
                    textColor = TrackerColors.Danger,
                    borderColor = TrackerColors.Danger.copy(alpha = 0.4f)
                )
            } else {
                Spacer(Modifier)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)) {
                GhostButton(text = "Cancel", onClick = onDismiss)
                PeachButton(
                    text = if (editing == null) "Add" else "Save",
                    enabled = canSave,
                    onClick = ::submit
                )
            }
        }
    }
}

@Composable
private fun LabeledField(label: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        BasicText(text = label, style = TrackerTypography.SectionHeader)
        Spacer(modifier = Modifier.height(6.dp))
        content()
    }
}
