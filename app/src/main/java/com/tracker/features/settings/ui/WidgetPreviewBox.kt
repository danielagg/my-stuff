package com.tracker.features.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.designsystem.theme.TrackerSpacing
import com.tracker.core.designsystem.theme.TrackerTypography
import com.tracker.features.settings.domain.AppSettings

private val WallpaperBrush = Brush.linearGradient(
    colors = listOf(Color(0xFF1F3834), Color(0xFF2D4D4B), Color(0xFF243B46))
)
private val GlassSheenBrush = Brush.linearGradient(
    colors = listOf(Color(0x30FFFFFF), Color(0x14FFFFFF), Color(0x22000000))
)

@Composable
internal fun WidgetPreviewBox(
    settings: AppSettings,
    modifier: Modifier = Modifier
) {
    val accent = Color(settings.accentColor.accentArgb)
    val onAccent = Color(settings.accentColor.onAccentArgb)
    val bgAlpha = settings.widgetBackgroundAlpha
    val shape = RoundedCornerShape(14.dp)
    val borderColor = if (settings.widgetGlassEffect) {
        Color(0x40FFFFFF)
    } else {
        TrackerColors.Border.copy(alpha = bgAlpha.coerceAtLeast(0.22f))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(WallpaperBrush)
            .border(1.dp, TrackerColors.Border, shape)
            .padding(TrackerSpacing.Md)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Color.Black.copy(alpha = bgAlpha))
                .then(if (settings.widgetGlassEffect) Modifier.background(GlassSheenBrush) else Modifier)
                .border(1.dp, borderColor, shape)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicText(
                    text = "My Stuff",
                    style = TrackerTypography.Label.copy(color = accent, fontWeight = FontWeight.Bold)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (settings.widgetGlassEffect) Color(0x26FFFFFF)
                            else TrackerColors.SurfaceElevated.copy(alpha = bgAlpha.coerceAtLeast(0.35f))
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    BasicText(
                        text = "Open ↗",
                        style = TrackerTypography.Caption.copy(color = accent, fontSize = 10.sp)
                    )
                }
            }

            PreviewTaskRow(label = "Morning walk", checked = true, accent = accent, onAccent = onAccent)
            PreviewTaskRow(label = "Read 20 pages", checked = false, accent = accent, onAccent = onAccent)

            Spacer(modifier = Modifier.height(1.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0x33FFFFFF))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.65f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(accent)
                )
            }
        }
    }
}

@Composable
private fun PreviewTaskRow(label: String, checked: Boolean, accent: Color, onAccent: Color) {
    val boxShape = RoundedCornerShape(3.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(boxShape)
                .then(
                    if (checked) Modifier.background(accent)
                    else Modifier.border(1.dp, TrackerColors.Border, boxShape)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                BasicText(text = "✓", style = TrackerTypography.Caption.copy(color = onAccent, fontSize = 8.sp))
            }
        }
        BasicText(
            text = label,
            style = TrackerTypography.Caption.copy(
                color = if (checked) TrackerColors.TextSecondary else TrackerColors.TextPrimary
            )
        )
    }
}
