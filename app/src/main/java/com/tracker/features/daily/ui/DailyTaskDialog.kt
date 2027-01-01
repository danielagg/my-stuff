package com.tracker.features.daily.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.tracker.core.designsystem.components.GhostButton
import com.tracker.core.designsystem.components.MinimalDialog
import com.tracker.core.designsystem.components.MinimalTextField
import com.tracker.core.designsystem.components.PeachButton
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing

@Composable
fun DailyTaskDialog(
    editingTask: DailyTaskItemUi?,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var title by remember(editingTask?.id) { mutableStateOf(editingTask?.title.orEmpty()) }
    val isEditing = editingTask != null
    val canSave = title.isNotBlank()

    fun submit() {
        if (canSave) onSave(title.trim())
    }

    MinimalDialog(
        title = if (isEditing) "Edit daily task" else "New daily task",
        onDismiss = onDismiss
    ) {
        MinimalTextField(
            value = title,
            onValueChange = { title = it },
            placeholder = "e.g. Read 20 pages",
            autoFocus = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { submit() })
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isEditing && onDelete != null) {
                GhostButton(
                    text = "Delete",
                    onClick = onDelete,
                    textColor = TrackerColors.Danger,
                    borderColor = TrackerColors.Danger.copy(alpha = 0.4f)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            GhostButton(
                text = "Cancel",
                onClick = onDismiss,
                textColor = TrackerColors.TextSecondary
            )
            PeachButton(
                text = if (isEditing) "Save" else "Add",
                enabled = canSave,
                onClick = ::submit
            )
        }
    }
}
