package com.andersonvj.gyroball.core.level

import com.andersonvj.gyroball.core.maze.Cell
import com.andersonvj.gyroball.core.maze.Dir
import com.andersonvj.gyroball.core.maze.Maze
import com.andersonvj.gyroball.core.maze.MazeGenerator
import kotlin.math.abs
import kotlin.random.Random

/** A fully built, playable level. */
class Level(
    val spec: LevelSpec,
    val maze: Maze,
    val start: Cell,
    val goal: Cell,
    val holes: List<Cell>,
    val solution: List<Cell>,
    val parSeconds: Float,
) {
    val number: Int get() = spec.number
    val world: Int get() = spec.world
}

object LevelFactory {
    private const val SECONDS_PER_CELL = 0.45f
    private const val BASE_PAR = 2.5f
    private const val SECONDS_PER_HOLE = 0.15f
    /** Share of holes placed right next to the solution route (the rest go deeper in side branches). */
    private const val NEAR_PATH_SHARE = 0.7

    private val cache = HashMap<Int, Level>()

    fun build(n: Int): Level = synchronized(cache) { cache.getOrPut(n) { create(n) } }

    private fun create(n: Int): Level {
        val spec = LevelSpec.forLevel(n)
        val random = Random(LevelSpec.seedFor(n))
        val maze = MazeGenerator.generate(spec.cols, spec.rows, random, spec.braid)

        val start = if (spec.centerStart) {
            Cell(spec.cols / 2, spec.rows / 2)
        } else {
            when (random.nextInt(4)) {
                0 -> Cell(0, 0)
                1 -> Cell(spec.cols - 1, 0)
                2 -> Cell(0, spec.rows - 1)
                else -> Cell(spec.cols - 1, spec.rows - 1)
            }
        }

        val dist = maze.distancesFrom(start)
        var goalIndex = 0
        for (i in dist.indices) if (dist[i] > dist[goalIndex]) goalIndex = i
        val goal = Cell(goalIndex % spec.cols, goalIndex / spec.cols)
        val solution = maze.shortestPath(start, goal)

        val holes = placeHoles(maze, spec.holes, start, goal, solution.toSet(), random)
        val par = BASE_PAR + solution.size * SECONDS_PER_CELL + holes.size * SECONDS_PER_HOLE
        return Level(spec, maze, start, goal, holes, solution, par)
    }

    private fun placeHoles(
        maze: Maze,
        count: Int,
        start: Cell,
        goal: Cell,
        onPath: Set<Cell>,
        random: Random,
    ): List<Cell> {
        if (count == 0) return emptyList()
        val near = ArrayList<Cell>()
        val far = ArrayList<Cell>()
        for (r in 0 until maze.rows) for (c in 0 until maze.cols) {
            val cell = Cell(c, r)
            if (cell in onPath || cell == goal) continue
            if (abs(c - start.col) <= 1 && abs(r - start.row) <= 1) continue
            val touchesPath = Dir.entries.any { d ->
                !maze.hasWall(c, r, d) && Cell(c + d.dc, r + d.dr) in onPath
            }
            if (touchesPath) near += cell else far += cell
        }
        near.shuffle(random)
        far.shuffle(random)

        val chosen = ArrayList<Cell>(count)
        val nearTarget = (count * NEAR_PATH_SHARE).toInt()
        fun tryAdd(cell: Cell): Boolean {
            // Keep holes from touching each other so every hole reads clearly.
            if (chosen.any { abs(it.col - cell.col) + abs(it.row - cell.row) <= 1 }) return false
            chosen += cell
            return true
        }
        for (cell in near) if (chosen.size < nearTarget) tryAdd(cell)
        for (cell in far) if (chosen.size < count) tryAdd(cell)
        for (cell in near) if (chosen.size < count && cell !in chosen) tryAdd(cell)
        return chosen
    }
}
