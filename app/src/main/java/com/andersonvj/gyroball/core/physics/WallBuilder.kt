package com.andersonvj.gyroball.core.physics

import com.andersonvj.gyroball.core.maze.Dir
import com.andersonvj.gyroball.core.maze.Maze

/** Axis-aligned wall rectangles stored in flat arrays (cache friendly, no per-frame allocation). */
class WallSet(val left: FloatArray, val top: FloatArray, val right: FloatArray, val bottom: FloatArray) {
    val size: Int get() = left.size
}

object WallBuilder {

    /** Converts maze walls into rectangles, merging collinear neighbours into long runs. */
    fun build(maze: Maze, thickness: Float = PhysicsTuning.WALL_THICKNESS): WallSet {
        val half = thickness / 2f
        val l = ArrayList<Float>()
        val t = ArrayList<Float>()
        val r = ArrayList<Float>()
        val b = ArrayList<Float>()
        fun add(x0: Float, y0: Float, x1: Float, y1: Float) {
            l += x0; t += y0; r += x1; b += y1
        }

        // Horizontal lines: y = row boundary 0..rows
        for (y in 0..maze.rows) {
            var runStart = -1
            for (c in 0..maze.cols) {
                val wall = c < maze.cols && horizontalWall(maze, c, y)
                if (wall && runStart < 0) runStart = c
                if (!wall && runStart >= 0) {
                    add(runStart - half, y - half, c + half, y + half)
                    runStart = -1
                }
            }
        }
        // Vertical lines: x = column boundary 0..cols
        for (x in 0..maze.cols) {
            var runStart = -1
            for (rw in 0..maze.rows) {
                val wall = rw < maze.rows && verticalWall(maze, x, rw)
                if (wall && runStart < 0) runStart = rw
                if (!wall && runStart >= 0) {
                    add(x - half, runStart - half, x + half, rw + half)
                    runStart = -1
                }
            }
        }
        return WallSet(l.toFloatArray(), t.toFloatArray(), r.toFloatArray(), b.toFloatArray())
    }

    private fun horizontalWall(maze: Maze, col: Int, y: Int): Boolean =
        if (y < maze.rows) maze.hasWall(col, y, Dir.N) else maze.hasWall(col, maze.rows - 1, Dir.S)

    private fun verticalWall(maze: Maze, x: Int, row: Int): Boolean =
        if (x < maze.cols) maze.hasWall(x, row, Dir.W) else maze.hasWall(maze.cols - 1, row, Dir.E)
}
