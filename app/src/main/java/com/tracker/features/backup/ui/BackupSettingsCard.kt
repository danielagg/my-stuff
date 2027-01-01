package com.tracker.features.backup.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.tracker.core.designsystem.components.GhostButton
import com.tracker.core.designsystem.components.MinimalDivider
import com.tracker.core.designsystem.components.PeachButton
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.core.designsystem.theme.TrackerTypography
import com.tracker.features.settings.domain.AppSettings
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val backupTimeFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale.ENGLISH)

@Composable
fun BackupSettingsCard(
    settings: AppSettings,
    onSelectFolder: () -> Unit,
    onDisableAutoBackup: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    val lastSyncedLabel = settings.lastBackupEpochMillis?.let { millis ->
        val formatted = Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .format(backupTimeFormatter)
        "Last synced $formatted"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(TrackerColors.Surface)
            .border(1.dp, TrackerColors.Border, shape)
            .padding(TrackerSpacing.Md),
        verticalArrangement = Arrangement.spacedBy(TrackerSpacing.Md)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val statusTitle = if (settings.isAutoBackupEnabled) {
                "Auto-backup active"
            } else {
                "Auto-backup off"
            }
            BasicText(
                text = statusTitle,
                style = TrackerTypography.Title.copy(
                    color = if (settings.isAutoBackupEnabled) TrackerColors.Peach else TrackerColors.TextPrimary
                )
            )
            val detail = if (settings.isAutoBackupEnabled) {
                listOfNotNull(
                    settings.backupFolderLabel,
                    lastSyncedLabel
                ).joinToString(" · ")
            } else {
                "Pick a local folder to auto-save my-stuff-backup.json whenever you make changes."
            }
            BasicText(text = detail, style = TrackerTypography.Caption)
        }

        if (settings.isAutoBackupEnabled) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)
            ) {
                GhostButton(
                    text = "Change folder",
                    onClick = onSelectFolder,
                    modifier = Modifier.weight(1f)
                )
                GhostButton(
                    text = "Turn off",
                    onClick = onDisableAutoBackup,
                    textColor = TrackerColors.Danger,
                    borderColor = TrackerColors.Border
                )
            }
        } else {
            PeachButton(
                text = "Enable auto-backup",
                onClick = onSelectFolder,
                modifier = Modifier.fillMaxWidth()
            )
        }

        MinimalDivider()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)
        ) {
            GhostButton(
                text = "Export JSON",
                onClick = onExportJson,
                modifier = Modifier.weight(1f)
            )
            GhostButton(
                text = "Import JSON",
                onClick = onImportJson,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
