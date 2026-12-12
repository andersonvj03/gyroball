package com.andersonvj.gyroball.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import com.andersonvj.gyroball.core.level.Level
import com.andersonvj.gyroball.core.physics.WallSet
import com.andersonvj.gyroball.ui.game.BoardRenderer.drawDynamic
import com.andersonvj.gyroball.ui.game.BoardRenderer.drawStaticBoard
import com.andersonvj.gyroball.ui.theme.WorldPalette
import androidx.compose.ui.graphics.Canvas as ComposeCanvas

/** Mutable per-frame values written by the game loop; bumping [tick] redraws only the canvas. */
class BoardFrame {
    var ballX = 0f
    var ballY = 0f
    var tiltX = 0f
    var tiltY = 0f
    var fall = 0f
    var pulse = 0f
    var won = false
    val tick = mutableLongStateOf(0L)

    fun invalidate() {
        tick.longValue++
    }
}

private class StaticLayer {
    var bitmap: ImageBitmap? = null
    var size: Size = Size.Zero
}

@Composable
fun BoardView(level: Level, walls: WallSet, palette: WorldPalette, frame: BoardFrame, modifier: Modifier = Modifier) {
    val layer = remember(level, palette) { StaticLayer() }
    Canvas(modifier) {
        frame.tick.longValue // subscribe to redraws
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val g = BoardGeometry(level.maze.cols, level.maze.rows, size)
        var bmp = layer.bitmap
        if (bmp == null || layer.size != size) {
            bmp = ImageBitmap(size.width.toInt(), size.height.toInt())
            CanvasDrawScope().draw(this, layoutDirection, ComposeCanvas(bmp), size) {
                drawStaticBoard(level, walls, palette, g)
            }
            layer.bitmap = bmp
            layer.size = size
        }
        drawImage(bmp)
        drawDynamic(
            level, palette, g,
            ballX = frame.ballX, ballY = frame.ballY,
            pulse = frame.pulse,
            tiltX = frame.tiltX, tiltY = frame.tiltY,
            fall = frame.fall, won = frame.won,
        )
    }
}
