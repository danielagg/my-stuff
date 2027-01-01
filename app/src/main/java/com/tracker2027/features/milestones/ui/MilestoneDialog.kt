package com.tracker2027.features.milestones.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tracker2027.core.designsystem.components.GhostButton
import com.tracker2027.core.designsystem.components.MinimalChip
import com.tracker2027.core.designsystem.components.MinimalDialog
import com.tracker2027.core.designsystem.components.MinimalTextField
import com.tracker2027.core.designsystem.components.PeachButton
import com.tracker2027.core.designsystem.theme.TrackerColors
import com.tracker2027.core.designsystem.theme.TrackerSpacing
import com.tracker2027.core.designsystem.theme.TrackerTypography
import com.tracker2027.features.milestones.domain.Milestone
import com.tracker2027.features.milestones.domain.MilestoneProgress

private enum class ProgressMode { Count, Percent }

@Composable
fun MilestoneDialog(
    editing: Milestone?,
    onDismiss: () -> Unit,
    onSave: (title: String, targetLabel: String, progress: MilestoneProgress) -> Unit,
    onDelete: ((id: String) -> Unit)? = null
) {
    val initial = editing?.progress
    var title by remember(editing) { mutableStateOf(editing?.title.orEmpty()) }
    var targetLabel by remember(editing) { mutableStateOf(editing?.targetLabel.orEmpty()) }
    var mode by remember(editing) {
        mutableStateOf(if (initial is MilestoneProgress.Percent) ProgressMode.Percent else ProgressMode.Count)
    }
    var currentText by remember(editing) { mutableStateOf((initial as? MilestoneProgress.Count)?.current?.toString() ?: "0") }
    var targetText by remember(editing) { mutableStateOf((initial as? MilestoneProgress.Count)?.target?.toString() ?: "10") }
    var unitText by remember(editing) { mutableStateOf((initial as? MilestoneProgress.Count)?.unit.orEmpty()) }
    var percentText by remember(editing) { mutableStateOf((initial as? MilestoneProgress.Percent)?.value?.toString() ?: "0") }

    val numeric = KeyboardOptions(keyboardType = KeyboardType.Number)
    val parsedProgress: MilestoneProgress? = when (mode) {
        ProgressMode.Count -> {
            val cur = currentText.trim().toIntOrNull()
            val tgt = targetText.trim().toIntOrNull()
            if (cur != null && cur >= 0 && tgt != null && tgt > 0) MilestoneProgress.Count(cur, tgt, unitText.trim()) else null
        }
        ProgressMode.Percent -> percentText.trim().toIntOrNull()?.takeIf { it in 0..100 }?.let(MilestoneProgress::Percent)
    }

    MinimalDialog(
        title = if (editing == null) "New Milestone" else "Edit Milestone",
        onDismiss = onDismiss
    ) {
        LabeledField("TITLE") {
            MinimalTextField(title, { title = it }, placeholder = "e.g. Read 24 books")
        }
        LabeledField("TARGET NOTE (OPTIONAL)") {
            MinimalTextField(targetLabel, { targetLabel = it }, placeholder = "e.g. By summer")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)) {
            MinimalChip("Target Count", mode == ProgressMode.Count, { mode = ProgressMode.Count })
            MinimalChip("Percentage", mode == ProgressMode.Percent, { mode = ProgressMode.Percent })
        }

        if (mode == ProgressMode.Count) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)) {
                LabeledField("CURRENT", Modifier.weight(1f)) {
                    MinimalTextField(currentText, { currentText = it.filter(Char::isDigit) }, "0", keyboardOptions = numeric)
                }
                LabeledField("TARGET", Modifier.weight(1f)) {
                    MinimalTextField(targetText, { targetText = it.filter(Char::isDigit) }, "10", keyboardOptions = numeric)
                }
            }
            LabeledField("UNIT (OPTIONAL)") {
                MinimalTextField(unitText, { unitText = it }, placeholder = "e.g. books, km")
            }
        } else {
            LabeledField("PROGRESS (0–100%)") {
                MinimalTextField(percentText, { percentText = it.filter(Char::isDigit) }, "0", keyboardOptions = numeric)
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
                    enabled = title.isNotBlank() && parsedProgress != null,
                    onClick = { parsedProgress?.let { onSave(title, targetLabel, it) } }
                )
            }
        }
    }
}

@Composable
private fun LabeledField(label: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier = modifier) {
        BasicText(text = label, style = TrackerTypography.SectionHeader)
        Spacer(modifier = Modifier.height(6.dp))
        content()
    }
}
