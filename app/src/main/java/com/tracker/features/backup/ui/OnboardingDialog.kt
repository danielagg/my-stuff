package com.tracker.features.backup.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tracker.core.designsystem.components.GhostButton
import com.tracker.core.designsystem.components.MinimalDialog
import com.tracker.core.designsystem.components.PeachButton
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.core.designsystem.theme.TrackerTypography

@Composable
fun OnboardingDialog(
    onStartFresh: () -> Unit,
    onPickBackupFolder: () -> Unit,
    onPickBackupFile: () -> Unit
) {
    MinimalDialog(
        title = "Welcome to My Stuff",
        onDismiss = onStartFresh
    ) {
        BasicText(
            text = "100% offline. Everything stays on your device. Are you starting fresh or restoring an existing backup?",
            style = TrackerTypography.BodyMuted
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PeachButton(
                text = "Start fresh",
                onClick = onStartFresh,
                modifier = Modifier.fillMaxWidth()
            )
            GhostButton(
                text = "Returning user · Restore folder",
                onClick = onPickBackupFolder,
                modifier = Modifier.fillMaxWidth()
            )
            BasicText(
                text = "Or import a .json backup file",
                style = TrackerTypography.Caption.copy(color = TrackerColors.Peach),
                modifier = Modifier
                    .clickable(onClick = onPickBackupFile)
                    .padding(vertical = 6.dp, horizontal = 8.dp)
            )
        }
    }
}
