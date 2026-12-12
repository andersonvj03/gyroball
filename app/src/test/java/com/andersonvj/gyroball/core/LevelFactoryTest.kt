package com.andersonvj.gyroball.core

import com.andersonvj.gyroball.core.level.LevelFactory
import com.andersonvj.gyroball.core.level.LevelSpec
import com.andersonvj.gyroball.core.maze.Cell
import com.andersonvj.gyroball.core.maze.Dir
import com.andersonvj.gyroball.core.maze.MazeGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.random.Random

class LevelFactoryTest {
    private val all = (1..LevelSpec.LEVEL_COUNT).map { LevelFactory.build(it) }

    @Test
    fun generationIsDeterministic() {
        for (n in listOf(1, 37, 100)) {
            val spec = LevelSpec.forLevel(n)
            val a = MazeGenerator.generate(spec.cols, spec.rows, Random(LevelSpec.seedFor(n)), spec.braid)
            val b = MazeGenerator.generate(spec.cols, spec.rows, Random(LevelSpec.seedFor(n)), spec.braid)
            assertEquals(a.fingerprint(), b.fingerprint())
        }
    }

    @Test
    fun wallsAreSymmetricAndBorderClosed() {
        for (level in all) {
            val m = level.maze
            for (r in 0 until m.rows) for (c in 0 until m.cols) for (d in Dir.entries) {
                val nc = c + d.dc
                val nr = r + d.dr
                if (m.inBounds(nc, nr)) {
                    assertEquals(m.hasWall(c, r, d), m.hasWall(nc, nr, d.opposite))
                } else {
                    assertTrue("Open border at level ${level.number}", m.hasWall(c, r, d))
                }
            }
        }
    }

    @Test
    fun everyLevelIsSolvableAvoidingHoles() {
        for (level in all) {
            val path = level.maze.shortestPath(level.start, level.goal, level.holes.toSet())
            assertTrue("Level ${level.number} has no safe path", path.isNotEmpty())
            assertEquals(level.solution.size, path.size)
        }
    }

    @Test
    fun goalIsFarthestCell() {
        for (level in all) {
            val dist = level.maze.distancesFrom(level.start)
            assertTrue(dist.all { it >= 0 }) // perfect/braided mazes are fully connected
            assertEquals(dist.max(), dist[level.maze.index(level.goal.col, level.goal.row)])
        }
    }

    @Test
    fun holesAreFairlyPlaced() {
        for (level in all) {
            val path = level.solution.toSet()
            assertEquals(LevelSpec.forLevel(level.number).holes, level.holes.size)
            for (h in level.holes) {
                assertFalse(h in path)
                assertFalse(h == level.goal)
                assertFalse(abs(h.col - level.start.col) <= 1 && abs(h.row - level.start.row) <= 1)
            }
        }
        assertTrue(all.take(10).all { it.holes.isEmpty() })
    }

    @Test
    fun difficultyGrowsAcrossWorlds() {
        val avgByWorld = all.groupBy { it.world }.mapValues { (_, l) -> l.map { it.solution.size }.average() }
        for (w in 2..LevelSpec.WORLD_COUNT) {
            assertTrue(
                "World $w (${avgByWorld[w]}) should be longer than world ${w - 1} (${avgByWorld[w - 1]})",
                avgByWorld.getValue(w) > avgByWorld.getValue(w - 1),
            )
        }
        assertTrue(all.last().maze.cols * all.last().maze.rows > all.first().maze.cols * all.first().maze.rows * 8)
    }

    @Test
    fun centerStartEveryFifthLevel() {
        for (level in all.filter { it.number % 5 == 0 }) {
            assertEquals(Cell(level.maze.cols / 2, level.maze.rows / 2), level.start)
        }
    }
}
