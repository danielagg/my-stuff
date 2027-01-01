package com.tracker.features.settings.domain

enum class AccentColor(
    val label: String,
    val accentArgb: Long,
    val accentSoftArgb: Long,
    val accentDarkArgb: Long,
    val onAccentArgb: Long
) {
    PEACH("Peach", 0xFFFFB088, 0x33FFB088, 0xFF2B1C15, 0xFF0B0908),
    SAGE("Sage", 0xFF9AC5A3, 0x339AC5A3, 0xFF19261C, 0xFF080D09),
    ICE("Ice", 0xFF8EC5FC, 0x338EC5FC, 0xFF162330, 0xFF070B0F),
    LAVENDER("Lavender", 0xFFC4A7FF, 0x33C4A7FF, 0xFF231B33, 0xFF0B0810),
    ROSE("Rose", 0xFFF497A9, 0x33F497A9, 0xFF2E181E, 0xFF0F080A),
    AMBER("Amber", 0xFFF6C177, 0x33F6C177, 0xFF2E2314, 0xFF0F0B06),
    MONO("Chalk", 0xFFF5F2EE, 0x33F5F2EE, 0xFF222120, 0xFF0B0908)
}
