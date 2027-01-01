package com.tracker.core.designsystem.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

object TrackerColors {
    val Background = Color(0xFF000000)
    val Surface = Color(0xFF101010)
    val SurfaceElevated = Color(0xFF181818)
    val Border = Color(0xFF262626)
    val BorderSubtle = Color(0xFF1B1B1B)

    val TextPrimary = Color(0xFFF5F2EE)
    val TextSecondary = Color(0xFF8E8882)
    val TextMuted = Color(0xFF56514C)

    var Peach by mutableStateOf(Color(0xFFFFB088))
        private set
    var PeachSoft by mutableStateOf(Color(0x33FFB088))
        private set
    var PeachDark by mutableStateOf(Color(0xFF2B1C15))
        private set
    var OnPeach by mutableStateOf(Color(0xFF0B0908))
        private set

    val Danger = Color(0xFFE06C6C)
    val ProgressTrack = Color(0xFF1E1E1E)

    fun applyAccent(
        accentArgb: Long,
        accentSoftArgb: Long,
        accentDarkArgb: Long,
        onAccentArgb: Long
    ) {
        Peach = Color(accentArgb)
        PeachSoft = Color(accentSoftArgb)
        PeachDark = Color(accentDarkArgb)
        OnPeach = Color(onAccentArgb)
    }
}
