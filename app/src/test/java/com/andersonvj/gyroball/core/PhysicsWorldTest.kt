package com.andersonvj.gyroball.core

import com.andersonvj.gyroball.core.level.LevelFactory
import com.andersonvj.gyroball.core.level.LevelSpec
import com.andersonvj.gyroball.core.maze.Dir
import com.andersonvj.gyroball.core.physics.BallState
import com.andersonvj.gyroball.core.physics.PhysicsWorld
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.random.Random

class PhysicsWorldTest {

    /** Cell changes must only happen through open passages: the ball never crosses a wall. */
    @Test
    fun ballNeverTunnelsThroughWalls() {
        for (n in listOf(1, 50, 100)) {
            val level = LevelFactory.build(n)
            val world = PhysicsWorld(level)
            val rnd = Random(n)
            var tx = 1f
            var ty = 1f
            var col = level.start.col
            var row = level.start.row
            repeat(60 * 120) { frame ->
                if (frame % 45 == 0) {
                    tx = rnd.nextFloat() * 2 - 1
                    ty = rnd.nextFloat() * 2 - 1
                }
                // Alternate normal and very slow frames.
                world.step(if (frame % 7 == 0) 0.05f else 1 / 60f, tx, ty)
                if (world.state != BallState.Playing) {
                    world.reset()
                    col = level.start.col; row = level.start.row
                    return@repeat
                }
                val c = floor(world.x).toInt()
                val r = floor(world.y).toInt()
                if (c != col || r != row) {
                    val dir = Dir.entries.firstOrNull { it.dc == c - col && it.dr == r - row }
                        ?: fail("Level $n: ball jumped from ($col,$row) to ($c,$r)") as Nothing
                    assertTrue("Level $n: crossed wall $dir at ($col,$row)", !level.maze.hasWall(col, row, dir))
                    col = c; row = r
                }
            }
        }
    }

    /** An autopilot rolls the ball along the solution with tilt only: every level is physically playable. */
    @Test
    fun autopilotCompletesAllLevelsWithoutFalling() {
        for (n in 1..LevelSpec.LEVEL_COUNT) {
            val level = LevelFactory.build(n)
            val world = PhysicsWorld(level)
            val path = level.solution
            var target = 1
            var t = 0f
            val dt = 1 / 60f
            while (world.state != BallState.Won && t < 600f) {
                val cell = path[target.coerceAtMost(path.lastIndex)]
                val px = cell.col + 0.5f
                val py = cell.row + 0.5f
                val dx = px - world.x
                val dy = py - world.y
                val d = hypot(dx, dy)
                if (d < 0.2f && target < path.lastIndex) target++
                val speed = 2.2f
                val desiredVx = if (d > 1e-3f) dx / d * speed * minOf(1f, d * 3) else 0f
                val desiredVy = if (d > 1e-3f) dy / d * speed * minOf(1f, d * 3) else 0f
                val tx = ((desiredVx - world.vx) * 0.5f).coerceIn(-1f, 1f)
                val ty = ((desiredVy - world.vy) * 0.5f).coerceIn(-1f, 1f)
                world.step(dt, tx, ty)
                t += dt
            }
            assertEquals("Level $n not completed by autopilot", BallState.Won, world.state)
            assertEquals("Level $n: autopilot fell in a hole", 0, world.falls)
        }
    }

    @Test
    fun ballFallsIntoHoleAndRespawns() {
        val level = LevelFactory.build(40)
        val hole = level.holes.first()
        val world = PhysicsWorld(level)
        world.teleport(hole.col + 0.5f, hole.row + 0.5f)
        world.step(1 / 60f, 0f, 0f)
        assertEquals(BallState.Falling, world.state)
        repeat(60) { world.step(1 / 60f, 0f, 0f) }
        assertEquals(BallState.Playing, world.state)
        assertEquals(1, world.falls)
        assertEquals(level.start.col + 0.5f, world.x, 1e-3f)
    }

    @Test
    fun wallImpactIsReported() {
        val level = LevelFactory.build(1)
        val world = PhysicsWorld(level)
        repeat(240) { world.step(1 / 60f, 1f, 1f) }
        assertTrue(world.consumeImpact() >= 0f)
        world.teleport(level.start.col + 0.5f, level.start.row + 0.5f, 0f, 0f)
        // Roll hard into whichever side has a wall and expect an impact.
        val dir = Dir.entries.first { level.maze.hasWall(level.start.col, level.start.row, it) }
        world.teleport(level.start.col + 0.5f, level.start.row + 0.5f, dir.dc * 5f, dir.dr * 5f)
        repeat(10) { world.step(1 / 60f, 0f, 0f) }
        assertTrue(world.consumeImpact() > 1f)
    }
}
