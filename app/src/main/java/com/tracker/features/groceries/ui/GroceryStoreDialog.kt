package com.tracker.features.groceries.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.tracker.core.designsystem.components.GhostButton
import com.tracker.core.designsystem.components.MinimalDialog
import com.tracker.core.designsystem.components.MinimalDivider
import com.tracker.core.designsystem.components.MinimalTextField
import com.tracker.core.designsystem.icons.PlusIcon
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.core.designsystem.theme.TrackerTypography

@Composable
fun GroceryStoreDialog(
    uiState: GroceriesUiState,
    onAddItem: (String) -> Unit,
    onToggleItem: (String) -> Unit,
    onDeleteItem: (String) -> Unit,
    onClearChecked: () -> Unit,
    onDismiss: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val canAdd = draft.isNotBlank()

    fun submitDraft() {
        val cleaned = draft.trim()
        if (cleaned.isNotEmpty()) {
            onAddItem(cleaned)
            draft = ""
        }
    }

    MinimalDialog(
        title = "At the store",
        onDismiss = onDismiss
    ) {
        if (uiState.hasItems) {
            val summaryText = when {
                uiState.remainingCount == 0 -> "All ${uiState.checkedCount} bought"
                uiState.checkedCount > 0 -> "${uiState.remainingCount} left · ${uiState.checkedCount} bought"
                else -> "${uiState.remainingCount} left"
            }
            val summaryColor = if (uiState.remainingCount == 0) {
                TrackerColors.Peach
            } else {
                TrackerColors.TextSecondary
            }
            BasicText(
                text = summaryText,
                style = TrackerTypography.Caption.copy(color = summaryColor)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MinimalTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = "Add grocery item...",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier
                    .weight(1f)
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyUp && event.key == Key.Enter) {
                            submitDraft()
                            true
                        } else {
                            false
                        }
                    }
            )
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .alpha(if (canAdd) 1f else 0.4f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(TrackerColors.Peach)
                    .clickable(enabled = canAdd, onClick = ::submitDraft),
                contentAlignment = Alignment.Center
            ) {
                PlusIcon(color = TrackerColors.OnPeach, size = 16.dp)
            }
        }

        if (!uiState.hasItems) {
            BasicText(
                text = "Nothing on your list yet",
                style = TrackerTypography.BodyMuted.copy(color = TrackerColors.TextMuted),
                modifier = Modifier.padding(vertical = TrackerSpacing.Md)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 340.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                uiState.items.forEachIndexed { index, item ->
                    GroceryItemRow(
                        item = item,
                        onToggle = { onToggleItem(item.id) },
                        onDelete = { onDeleteItem(item.id) }
                    )
                    if (index < uiState.items.lastIndex) {
                        MinimalDivider()
                    }
                }
            }
        }

        if (uiState.checkedCount > 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                GhostButton(
                    text = "Clear bought",
                    onClick = onClearChecked,
                    textColor = TrackerColors.TextSecondary
                )
            }
        }
    }
}
