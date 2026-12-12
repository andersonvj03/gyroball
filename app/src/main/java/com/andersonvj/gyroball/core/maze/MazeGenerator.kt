package com.andersonvj.gyroball.core.maze

import kotlin.random.Random

/** Builds perfect mazes with an iterative recursive-backtracker, optionally braided (loops added). */
object MazeGenerator {

    fun generate(cols: Int, rows: Int, random: Random, braid: Double = 0.0): Maze {
        val maze = Maze(cols, rows)
        val visited = BooleanArray(cols * rows)
        val stack = ArrayDeque<Cell>()
        val start = Cell(random.nextInt(cols), random.nextInt(rows))
        visited[maze.index(start.col, start.row)] = true
        stack.addLast(start)
        val options = ArrayList<Dir>(4)

        while (stack.isNotEmpty()) {
            val cur = stack.last()
            options.clear()
            for (d in Dir.entries) {
                val nc = cur.col + d.dc
                val nr = cur.row + d.dr
                if (maze.inBounds(nc, nr) && !visited[maze.index(nc, nr)]) options += d
            }
            if (options.isEmpty()) {
                stack.removeLast()
                continue
            }
            val d = options[random.nextInt(options.size)]
            maze.carve(cur.col, cur.row, d)
            val next = Cell(cur.col + d.dc, cur.row + d.dr)
            visited[maze.index(next.col, next.row)] = true
            stack.addLast(next)
        }

        if (braid > 0.0) braid(maze, random, braid)
        return maze
    }

    /** Opens a fraction of dead ends into a neighbour, creating loops (easier mazes). */
    private fun braid(maze: Maze, random: Random, fraction: Double) {
        val deadEnds = ArrayList<Cell>()
        for (r in 0 until maze.rows) for (c in 0 until maze.cols) {
            if (maze.openings(c, r) == 1) deadEnds += Cell(c, r)
        }
        deadEnds.shuffle(random)
        val toOpen = (deadEnds.size * fraction).toInt()
        var opened = 0
        val candidates = ArrayList<Dir>(4)
        for (cell in deadEnds) {
            if (opened >= toOpen) break
            if (maze.openings(cell.col, cell.row) != 1) continue // already opened by a neighbour
            candidates.clear()
            for (d in Dir.entries) {
                if (maze.hasWall(cell.col, cell.row, d) && maze.inBounds(cell.col + d.dc, cell.row + d.dr)) {
                    candidates += d
                }
            }
            if (candidates.isEmpty()) continue
            // Prefer joining another dead end so both disappear at once.
            val preferred = candidates.firstOrNull { maze.openings(cell.col + it.dc, cell.row + it.dr) == 1 }
            maze.carve(cell.col, cell.row, preferred ?: candidates[random.nextInt(candidates.size)])
            opened++
        }
    }
}
