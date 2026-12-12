package com.andersonvj.gyroball.ui.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import com.andersonvj.gyroball.core.level.Level
import com.andersonvj.gyroball.core.physics.PhysicsTuning
import com.andersonvj.gyroball.core.physics.WallSet
import com.andersonvj.gyroball.ui.theme.WorldPalette
import kotlin.math.min

/** Maps board cells to pixels: square cells, centred, with room for the frame. */
class BoardGeometry(val cols: Int, val rows: Int, canvas: Size) {
    val cell: Float = min(canvas.width / (cols + FRAME_CELLS * 2), canvas.height / (rows + FRAME_CELLS * 2))
    val originX: Float = (canvas.width - cols * cell) / 2f
    val originY: Float = (canvas.height - rows * cell) / 2f
    val boardWidth get() = cols * cell
    val boardHeight get() = rows * cell

    fun x(cx: Float) = originX + cx * cell
    fun y(cy: Float) = originY + cy * cell

    companion object {
        const val FRAME_CELLS = 0.42f
    }
}

/** Drawing of the board. Static parts go to a cached bitmap; [drawDynamic] runs every frame. */
object BoardRenderer {

    private val ballStops = arrayOf(
        0f to Color.White,
        0.22f to Color(0xFFE9EDF2),
        0.6f to Color(0xFF9AA4B1),
        1f to Color(0xFF4B545F),
    )

    fun DrawScope.drawStaticBoard(level: Level, walls: WallSet, palette: WorldPalette, g: BoardGeometry) {
        val s = g.cell
        val frame = s * BoardGeometry.FRAME_CELLS

        // Soft drop shadow under the whole toy.
        drawRoundRect(
            color = palette.wallShadow.copy(alpha = 0.22f),
            topLeft = Offset(g.originX - frame + s * 0.08f, g.originY - frame + s * 0.22f),
            size = Size(g.boardWidth + frame * 2, g.boardHeight + frame * 2),
            cornerRadius = CornerRadius(frame * 1.4f),
        )
        // Clear plastic case.
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(palette.frame, lerp(palette.frame, palette.board, 0.25f)),
                startY = g.originY - frame, endY = g.originY + g.boardHeight + frame,
            ),
            topLeft = Offset(g.originX - frame, g.originY - frame),
            size = Size(g.boardWidth + frame * 2, g.boardHeight + frame * 2),
            cornerRadius = CornerRadius(frame * 1.4f),
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.7f),
            topLeft = Offset(g.originX - frame, g.originY - frame),
            size = Size(g.boardWidth + frame * 2, g.boardHeight + frame * 2),
            cornerRadius = CornerRadius(frame * 1.4f),
            style = Stroke(width = s * 0.05f),
        )

        // Board floor with a gentle light falloff.
        drawRect(
            brush = Brush.radialGradient(
                listOf(lerp(palette.board, Color.White, 0.12f), palette.board, palette.boardDeep),
                center = Offset(g.originX + g.boardWidth * 0.4f, g.originY + g.boardHeight * 0.3f),
                radius = maxOf(g.boardWidth, g.boardHeight) * 0.95f,
            ),
            topLeft = Offset(g.originX, g.originY),
            size = Size(g.boardWidth, g.boardHeight),
        )
        // Faint engraved cell dots give the floor texture.
        val dot = palette.boardDeep.copy(alpha = 0.18f)
        for (r in 0..level.maze.rows) for (c in 0..level.maze.cols) {
            drawCircle(dot, radius = s * 0.035f, center = Offset(g.x(c.toFloat()), g.y(r.toFloat())))
        }

        // Start pad.
        val sx = g.x(level.start.col + 0.5f)
        val sy = g.y(level.start.row + 0.5f)
        drawCircle(Color.White.copy(alpha = 0.22f), radius = s * 0.36f, center = Offset(sx, sy))
        drawCircle(Color.White.copy(alpha = 0.45f), radius = s * 0.36f, center = Offset(sx, sy), style = Stroke(s * 0.04f))

        // Holes: dark rim + deep radial centre.
        val hr = PhysicsTuning.HOLE_RADIUS * s
        for (h in level.holes) {
            val c = Offset(g.x(h.col + 0.5f), g.y(h.row + 0.5f))
            drawCircle(Color.White.copy(alpha = 0.25f), radius = hr * 1.16f, center = c + Offset(0f, s * 0.03f))
            drawCircle(palette.wallShadow, radius = hr * 1.1f, center = c)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF05080B), Color(0xFF141C22), palette.wallShadow),
                    center = c + Offset(0f, hr * 0.15f), radius = hr,
                ),
                radius = hr, center = c,
            )
        }

        // Raised walls: cast shadow, body, top highlight.
        val corner = CornerRadius(PhysicsTuning.WALL_THICKNESS * s * 0.5f)
        val shadowOffset = Offset(s * 0.05f, s * 0.09f)
        for (i in 0 until walls.size) {
            drawRoundRect(
                color = palette.wallShadow.copy(alpha = 0.45f),
                topLeft = Offset(g.x(walls.left[i]), g.y(walls.top[i])) + shadowOffset,
                size = Size((walls.right[i] - walls.left[i]) * s, (walls.bottom[i] - walls.top[i]) * s),
                cornerRadius = corner,
            )
        }
        for (i in 0 until walls.size) {
            val tl = Offset(g.x(walls.left[i]), g.y(walls.top[i]))
            val size = Size((walls.right[i] - walls.left[i]) * s, (walls.bottom[i] - walls.top[i]) * s)
            drawRoundRect(color = palette.wall, topLeft = tl, size = size, cornerRadius = corner)
        }
        val inset = PhysicsTuning.WALL_THICKNESS * s * 0.22f
        for (i in 0 until walls.size) {
            val w = (walls.right[i] - walls.left[i]) * s
            val h = (walls.bottom[i] - walls.top[i]) * s
            drawRoundRect(
                color = palette.wallLight.copy(alpha = 0.85f),
                topLeft = Offset(g.x(walls.left[i]) + inset, g.y(walls.top[i]) + inset * 0.6f),
                size = Size(w - inset * 2, (h - inset * 2) * 0.45f),
                cornerRadius = CornerRadius(inset),
            )
        }
    }

    /**
     * Goal (pulsing), ball and its shadow. [pulse] 0..1 loops, [tiltX]/[tiltY] shift the shadow,
     * [fall] 0..1 shrinks the ball into a hole.
     */
    fun DrawScope.drawDynamic(
        level: Level,
        palette: WorldPalette,
        g: BoardGeometry,
        ballX: Float,
        ballY: Float,
        pulse: Float,
        tiltX: Float,
        tiltY: Float,
        fall: Float,
        won: Boolean,
    ) {
        val s = g.cell
        val gc = Offset(g.x(level.goal.col + 0.5f), g.y(level.goal.row + 0.5f))
        val gr = PhysicsTuning.GOAL_RADIUS * s
        val wave = (kotlin.math.sin(pulse * 2 * Math.PI).toFloat() + 1f) / 2f
        drawCircle(palette.accent.copy(alpha = 0.18f + 0.12f * wave), radius = gr * (1.25f + 0.25f * wave), center = gc)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(lerp(palette.accent, Color.White, 0.55f), palette.accent),
                center = gc - Offset(gr * 0.3f, gr * 0.3f), radius = gr * 1.2f,
            ),
            radius = gr, center = gc,
        )
        drawCircle(Color.White.copy(alpha = 0.9f), radius = gr * 0.62f, center = gc, style = Stroke(s * 0.05f))
        drawCircle(Color.White, radius = gr * 0.2f, center = gc)
        if (won) {
            drawCircle(palette.accent.copy(alpha = 0.35f * (1f - wave)), radius = gr * (1.6f + 0.8f * wave), center = gc, style = Stroke(s * 0.06f))
        }

        val scale = 1f - 0.65f * fall
        val r = PhysicsTuning.BALL_RADIUS * s * scale
        val c = Offset(g.x(ballX), g.y(ballY))

        // Shadow cast down-right, nudged by tilt so the ball feels lifted off the floor.
        val shadow = c + Offset(s * (0.08f + tiltX * 0.05f), s * (0.12f + tiltY * 0.05f)) * (1f - fall)
        drawCircle(Color.Black.copy(alpha = 0.28f * (1f - fall)), radius = r * 1.05f, center = shadow)

        drawCircle(
            brush = Brush.radialGradient(
                colorStops = ballStops,
                center = c - Offset(r * 0.38f, r * 0.42f),
                radius = r * 1.45f,
            ),
            radius = r, center = c,
        )
        // Environment reflection of the board colour on the lower half.
        drawCircle(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, palette.board.copy(alpha = 0.35f)),
                startY = c.y, endY = c.y + r,
            ),
            radius = r, center = c,
        )
        drawCircle(Color.White.copy(alpha = 0.95f), radius = r * 0.22f, center = c - Offset(r * 0.36f, r * 0.42f))
        if (fall > 0f) drawCircle(Color.Black.copy(alpha = 0.7f * fall), radius = r, center = c)
    }
}
