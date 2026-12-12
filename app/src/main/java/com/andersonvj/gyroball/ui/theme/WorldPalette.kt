package com.andersonvj.gyroball.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.andersonvj.gyroball.core.level.LevelSpec

/** Colours of one world (10 levels); names live in R.array.world_names. Walls are lighter than the board so they read as raised. */
data class WorldPalette(
    val background: Color,
    val board: Color,
    val wall: Color,
    val accent: Color,
    val ink: Color = Ink,
) {
    val boardDeep: Color get() = lerp(board, Color(0xFF1E2A33), 0.28f)
    val wallShadow: Color get() = lerp(board, Color(0xFF0E1A22), 0.45f)
    val wallLight: Color get() = lerp(wall, Color.White, 0.55f)
    val frame: Color get() = lerp(background, Color.White, 0.4f)
    val backgroundDeep: Color get() = lerp(background, board, 0.35f)
}

val Ink = Color(0xFF2B3640)
val InkSoft = Color(0xFF5D6B77)
val Cream = Color(0xFFF7F3EA)
val StarGold = Color(0xFFFFC23D)
val StarEmpty = Color(0x332B3640)

object Worlds {
    val all = listOf(
        WorldPalette(Color(0xFFE7F6EF), Color(0xFF5EC4A0), Color(0xFFA9EBD2), Color(0xFFFF8A65)),
        WorldPalette(Color(0xFFE4F3F7), Color(0xFF4FAEC3), Color(0xFFA5E1EC), Color(0xFFFFB347)),
        WorldPalette(Color(0xFFFFF0E8), Color(0xFFEE9C7F), Color(0xFFFFD4C3), Color(0xFF6A8DEB)),
        WorldPalette(Color(0xFFF1EDFB), Color(0xFF9C8ADB), Color(0xFFD9CFF7), Color(0xFFFFC24B)),
        WorldPalette(Color(0xFFFAF3E6), Color(0xFFD3B07E), Color(0xFFF2E1C3), Color(0xFF3FA79B)),
        WorldPalette(Color(0xFFEEF4EA), Color(0xFF8CB083), Color(0xFFCFE3C6), Color(0xFFEF7F7D)),
        WorldPalette(Color(0xFFFDECEB), Color(0xFFE98585), Color(0xFFFAC9C6), Color(0xFF4DB3A2)),
        WorldPalette(Color(0xFFEAF1FC), Color(0xFF7AA3E6), Color(0xFFC6D9F8), Color(0xFFFF9A73)),
        WorldPalette(Color(0xFFE9E7F4), Color(0xFF6B679E), Color(0xFFAEA9DA), Color(0xFFFFB566)),
        WorldPalette(Color(0xFFE2EEEE), Color(0xFF3D6976), Color(0xFF7DB9B3), Color(0xFFF6D365)),
    )

    fun forWorld(world: Int): WorldPalette = all[(world - 1).coerceIn(0, all.lastIndex)]
    fun forLevel(level: Int): WorldPalette = forWorld((level - 1) / LevelSpec.LEVELS_PER_WORLD + 1)
}
