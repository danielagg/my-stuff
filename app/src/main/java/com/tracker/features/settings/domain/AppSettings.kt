package com.tracker.features.settings.domain

data class AppSettings(
    val accentColor: AccentColor = AccentColor.PEACH,
    val widgetTransparencyPercent: Int = 0, // 0 = solid opaque black, 100 = fully transparent
    val widgetGlassEffect: Boolean = false
) {
    val widgetBackgroundAlpha: Float
        get() = (1f - (widgetTransparencyPercent.coerceIn(0, 100) / 100f)).coerceIn(0f, 1f)
}
