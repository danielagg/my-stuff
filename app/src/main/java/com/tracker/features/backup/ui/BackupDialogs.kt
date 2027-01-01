package com.tracker.features.backup.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.tracker.core.designsystem.components.GhostButton
import com.tracker.core.designsystem.components.MinimalDialog
import com.tracker.core.designsystem.components.PeachButton
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.core.designsystem.theme.TrackerTypography
import com.tracker.features.backup.domain.BackupOperationResult
import com.tracker.features.backup.domain.FolderConnectOutcome
import com.tracker.features.backup.domain.RestoreSummary

@Composable
fun ExistingBackupChoiceDialog(
    pending: FolderConnectOutcome.ExistingBackupFound,
    onRestore: () -> Unit,
    onOverwrite: () -> Unit,
    onDismiss: () -> Unit
) {
    MinimalDialog(
        title = "Existing backup found",
        onDismiss = onDismiss
    ) {
        BasicText(
            text = "Found my-stuff-backup.json in ${pending.folderLabel}. Would you like to restore your tasks from it or keep your current app data?",
            style = TrackerTypography.BodyMuted
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)
        ) {
            PeachButton(
                text = "Restore from backup",
                onClick = onRestore,
                modifier = Modifier.fillMaxWidth()
            )
            GhostButton(
                text = "Keep current & overwrite",
                onClick = onOverwrite,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun RestoreResultDialog(
    result: BackupOperationResult,
    onDismiss: () -> Unit
) {
    val title = when (result) {
        is BackupOperationResult.Restored ->
            if (result.warnings.isEmpty()) "Backup restored" else "Restored with warnings"
        is BackupOperationResult.Saved -> "Backup saved"
        is BackupOperationResult.Failure -> "Backup failed"
    }

    MinimalDialog(title = title, onDismiss = onDismiss) {
        when (result) {
            is BackupOperationResult.Saved -> {
                BasicText(text = result.message, style = TrackerTypography.BodyMuted)
            }
            is BackupOperationResult.Failure -> {
                BasicText(
                    text = result.reason,
                    style = TrackerTypography.Body.copy(color = TrackerColors.Danger)
                )
                BasicText(
                    text = "No existing data or backup files were modified.",
                    style = TrackerTypography.Caption
                )
            }
            is BackupOperationResult.Restored -> {
                BasicText(
                    text = formatSummary(result.summary),
                    style = TrackerTypography.Body
                )
                if (result.warnings.isNotEmpty()) {
                    val shape = RoundedCornerShape(8.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(TrackerColors.PeachDark)
                            .border(1.dp, TrackerColors.Peach.copy(alpha = 0.5f), shape)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        BasicText(
                            text = "Some older or unrecognized entries were skipped:",
                            style = TrackerTypography.Label.copy(color = TrackerColors.Peach)
                        )
                        result.warnings.forEach { warning ->
                            BasicText(
                                text = "• $warning",
                                style = TrackerTypography.Caption.copy(color = TrackerColors.TextPrimary)
                            )
                        }
                        val note = if (result.preservedOriginalCopy) {
                            "A untouched copy of your original backup file was preserved in your folder."
                        } else {
                            "Your original backup file was not modified or deleted."
                        }
                        BasicText(
                            text = note,
                            style = TrackerTypography.Caption.copy(color = TrackerColors.TextSecondary),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        PeachButton(
            text = "Done",
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun formatSummary(summary: RestoreSummary): String = buildString {
    append("Restored ")
    append("${summary.dailyCount} daily, ")
    append("${summary.monthlyCount} monthly, ")
    append("${summary.milestonesCount} milestones, ")
    append("${summary.groceriesCount} groceries, and ")
    append("${summary.birthdaysCount} birthdays.")
}
