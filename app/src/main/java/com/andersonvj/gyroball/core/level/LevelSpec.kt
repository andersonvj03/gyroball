package com.andersonvj.gyroball.core.level

import kotlin.math.roundToInt

/** Difficulty curve for a level number in 1..[LevelSpec.LEVEL_COUNT]. See spec/features/001. */
data class LevelSpec(
    val number: Int,
    val cols: Int,
    val rows: Int,
    val braid: Double,
    val holes: Int,
    val centerStart: Boolean,
) {
    val world: Int get() = (number - 1) / LEVELS_PER_WORLD + 1

    companion object {
        const val LEVEL_COUNT = 100
        const val LEVELS_PER_WORLD = 10
        const val WORLD_COUNT = LEVEL_COUNT / LEVELS_PER_WORLD

        fun forLevel(n: Int): LevelSpec {
            require(n in 1..LEVEL_COUNT) { "Level out of range: $n" }
            val cols = 5 + (n - 1) / 9
            val rows = (cols * 1.6).roundToInt()
            val braid = (0.45 * (1.0 - (n - 1) / 60.0)).coerceAtLeast(0.0)
            val holes = if (n < 11) 0 else 1 + (n - 11) / 3
            return LevelSpec(
                number = n,
                cols = cols,
                rows = rows,
                braid = braid,
                holes = holes,
                centerStart = n % 5 == 0,
            )
        }

        /** Fixed seed per level. Changing it changes every maze (see tech-stack.md hard limits). */
        fun seedFor(n: Int): Long = n * 7919L + 1301L
    }
}
