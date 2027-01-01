package com.tracker.features.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.tracker.core.designsystem.components.MinimalCheckbox
import com.tracker.core.designsystem.components.MinimalDivider
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.core.designsystem.theme.TrackerTypography
import com.tracker.features.settings.domain.AppSettings

private val TransparencyPresets = listOf(0, 25, 50, 75, 100)
private const val TransparencyStep = 5

@Composable
fun WidgetAppearanceCard(
    settings: AppSettings,
    onTransparencyChange: (Int) -> Unit,
    onGlassToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(12.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(TrackerColors.Surface)
            .border(1.dp, TrackerColors.Border, cardShape)
            .padding(TrackerSpacing.Md),
        verticalArrangement = Arrangement.spacedBy(TrackerSpacing.Md)
    ) {
        WidgetPreviewBox(settings = settings)

        Column(verticalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicText(text = "Transparency", style = TrackerTypography.Body)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(TrackerSpacing.Sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StepButton(
                        symbol = "−",
                        enabled = settings.widgetTransparencyPercent > 0,
                        onClick = { onTransparencyChange(settings.widgetTransparencyPercent - TransparencyStep) }
                    )
                    BasicText(
                        text = "${settings.widgetTransparencyPercent}%",
                        style = TrackerTypography.Label.copy(color = TrackerColors.Peach)
                    )
                    StepButton(
                        symbol = "+",
                        enabled = settings.widgetTransparencyPercent < 100,
                        onClick = { onTransparencyChange(settings.widgetTransparencyPercent + TransparencyStep) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TransparencyPresets.forEach { preset ->
                    val selected = settings.widgetTransparencyPercent == preset
                    val chipShape = RoundedCornerShape(8.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(chipShape)
                            .background(if (selected) TrackerColors.PeachDark else TrackerColors.SurfaceElevated)
                            .border(1.dp, if (selected) TrackerColors.Peach else TrackerColors.Border, chipShape)
                            .clickable { onTransparencyChange(preset) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        BasicText(
                            text = "$preset%",
                            style = TrackerTypography.Caption.copy(
                                color = if (selected) TrackerColors.Peach else TrackerColors.TextSecondary
                            )
                        )
                    }
                }
            }
        }

        MinimalDivider()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onGlassToggle(!settings.widgetGlassEffect) },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f).padding(end = TrackerSpacing.Sm),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                BasicText(text = "Glass effect", style = TrackerTypography.Body)
                BasicText(
                    text = "Frosted sheen & border for legibility over wallpapers",
                    style = TrackerTypography.Caption
                )
            }
            MinimalCheckbox(
                checked = settings.widgetGlassEffect,
                onToggle = { onGlassToggle(!settings.widgetGlassEffect) }
            )
        }
    }
}

@Composable
private fun StepButton(symbol: String, enabled: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(shape)
            .background(TrackerColors.SurfaceElevated)
            .border(1.dp, TrackerColors.Border, shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        BasicText(
            text = symbol,
            style = TrackerTypography.Label.copy(
                color = if (enabled) TrackerColors.TextPrimary else TrackerColors.TextMuted
            )
        )
    }
}
