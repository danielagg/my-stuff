package com.tracker2027.features.milestones.domain

sealed interface MilestoneProgress {
    val fraction: Float
    val displayLabel: String

    data class Count(val current: Int, val target: Int, val unit: String = "") : MilestoneProgress {
        override val fraction: Float
            get() = if (target <= 0) 0f else (current.toFloat() / target.toFloat()).coerceIn(0f, 1f)
        override val displayLabel: String
            get() = buildString {
                append("$current / $target")
                if (unit.isNotBlank()) append(" $unit")
            }
    }

    data class Percent(val value: Int) : MilestoneProgress {
        override val fraction: Float
            get() = value.coerceIn(0, 100) / 100f
        override val displayLabel: String
            get() = "${value.coerceIn(0, 100)}%"
    }
}
