package com.tracker.features.birthdays.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tracker.core.designsystem.components.MinimalEmptyState
import com.tracker.core.designsystem.icons.PlusIcon
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.core.designsystem.theme.TrackerTypography
import com.tracker.features.birthdays.domain.Birthday

@Composable
fun BirthdaysScreen(
    viewModel: BirthdaysViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingBirthday by remember { mutableStateOf<Birthday?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrackerColors.Background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = TrackerSpacing.Md,
                    end = TrackerSpacing.Md,
                    top = TrackerSpacing.Lg,
                    bottom = TrackerSpacing.Md
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val backShape = RoundedCornerShape(8.dp)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(backShape)
                        .background(TrackerColors.Surface)
                        .border(1.dp, TrackerColors.Border, backShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    BasicText(
                        text = "‹",
                        style = TrackerTypography.ScreenTitle.copy(
                            fontSize = 22.sp,
                            lineHeight = 24.sp,
                            color = TrackerColors.TextPrimary
                        )
                    )
                }
                Spacer(modifier = Modifier.width(TrackerSpacing.Sm))
                BasicText(
                    text = "Birthdays",
                    style = TrackerTypography.ScreenTitle
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(TrackerColors.Peach)
                    .clickable(onClick = { showAddDialog = true }),
                contentAlignment = Alignment.Center
            ) {
                PlusIcon(color = TrackerColors.OnPeach, size = 16.dp)
            }
        }

        if (uiState.items.isEmpty()) {
            MinimalEmptyState(
                title = "No birthdays yet",
                subtitle = "Tap + to add someone's birthday."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = TrackerSpacing.Md,
                    end = TrackerSpacing.Md,
                    bottom = TrackerSpacing.Xl
                ),
                verticalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)
            ) {
                items(
                    items = uiState.items,
                    key = { it.birthday.id }
                ) { item ->
                    BirthdayRow(
                        item = item,
                        onClick = { editingBirthday = item.birthday }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        BirthdayDialog(
            editing = null,
            onDismiss = { showAddDialog = false },
            onSave = { name, month, day, birthYear ->
                showAddDialog = false
                viewModel.addBirthday(name, month, day, birthYear)
            }
        )
    }

    editingBirthday?.let { editing ->
        BirthdayDialog(
            editing = editing,
            onDismiss = { editingBirthday = null },
            onSave = { name, month, day, birthYear ->
                editingBirthday = null
                viewModel.updateBirthday(
                    editing.copy(
                        name = name,
                        month = month,
                        day = day,
                        birthYear = birthYear
                    )
                )
            },
            onDelete = { id ->
                editingBirthday = null
                viewModel.deleteBirthday(id)
            }
        )
    }
}
