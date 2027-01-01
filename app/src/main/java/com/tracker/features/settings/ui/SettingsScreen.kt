package com.tracker.features.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tracker.core.designsystem.components.MinimalDivider
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.core.designsystem.theme.TrackerTypography
import com.tracker.features.backup.ui.BackupSettingsCard

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onSelectBackupFolder: () -> Unit,
    onDisableAutoBackup: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrackerColors.Background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = TrackerSpacing.Md, vertical = TrackerSpacing.Md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)
        ) {
            if (onBack != null) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    BasicText(
                        text = "‹",
                        style = TrackerTypography.ScreenTitle.copy(color = TrackerColors.TextSecondary)
                    )
                }
            }
            BasicText(text = "Settings", style = TrackerTypography.ScreenTitle)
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
            SettingsSection(title = "LOCAL BACKUP") {
                BackupSettingsCard(
                    settings = settings,
                    onSelectFolder = onSelectBackupFolder,
                    onDisableAutoBackup = onDisableAutoBackup,
                    onExportJson = onExportJson,
                    onImportJson = onImportJson
                )
            }

            SettingsSection(title = "ACCENT COLOR") {
                AccentColorPicker(
                    selected = settings.accentColor,
                    onSelect = viewModel::selectAccent
                )
            }

            SettingsSection(title = "HOME WIDGET") {
                WidgetAppearanceCard(
                    settings = settings,
                    onTransparencyChange = viewModel::setWidgetTransparency,
                    onGlassToggle = viewModel::toggleWidgetGlass
                )
            }
        }
    }
}

@Composable
private fun SettingsSection(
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
