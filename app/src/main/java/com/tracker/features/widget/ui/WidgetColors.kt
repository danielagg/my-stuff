package com.tracker.features.widget.ui

import androidx.compose.ui.graphics.Color
import androidx.glance.unit.ColorProvider
import com.tracker.features.settings.domain.AppSettings

data class WidgetThemeColors(
    val background: ColorProvider,
    val checkboxFillEmpty: ColorProvider,
    val surface: ColorProvider,
    val border: ColorProvider,
    val divider: ColorProvider,
    val textPrimary: ColorProvider,
    val textSecondary: ColorProvider,
    val textMuted: ColorProvider,
    val accent: ColorProvider,
    val onAccent: ColorProvider,
    val progressTrack: ColorProvider,
    val useGlass: Boolean
) {
    companion object {
        fun from(settings: AppSettings): WidgetThemeColors {
            val accent = settings.accentColor
            val alpha = settings.widgetBackgroundAlpha
            val glass = settings.widgetGlassEffect
            val highTransparency = settings.widgetTransparencyPercent >= 60

            val bgBaseAlpha = if (glass) (alpha * 0.85f).coerceAtLeast(0.18f) else alpha
            val checkboxBgAlpha = if (glass) 0.35f else (alpha * 0.9f).coerceAtLeast(0.25f)

            return WidgetThemeColors(
                background = ColorProvider(Color(0xFF000000).copy(alpha = bgBaseAlpha)),
                checkboxFillEmpty = ColorProvider(Color(0xFF000000).copy(alpha = checkboxBgAlpha)),
                surface = ColorProvider(
                    if (glass) Color(0x28FFFFFF) else Color(0xFF141414).copy(alpha = alpha.coerceAtLeast(0.55f))
                ),
                border = ColorProvider(
                    if (glass || highTransparency) Color(0x80F5F2EE) else Color(0xFF3A3A3A)
                ),
                divider = ColorProvider(
                    if (glass) Color(0x33FFFFFF) else Color(0xFF262626).copy(alpha = alpha.coerceAtLeast(0.45f))
                ),
                textPrimary = ColorProvider(Color(0xFFF5F2EE)),
                textSecondary = ColorProvider(
                    if (glass || highTransparency) Color(0xFFD6D1CB) else Color(0xFFA39D96)
                ),
                textMuted = ColorProvider(
                    if (glass || highTransparency) Color(0xFFA8A39D) else Color(0xFF6B655F)
                ),
                accent = ColorProvider(Color(accent.accentArgb)),
                onAccent = ColorProvider(Color(accent.onAccentArgb)),
                progressTrack = ColorProvider(
                    if (glass) Color(0x33FFFFFF) else Color(0xFF262626)
                ),
                useGlass = glass
            )
        }
    }
}
