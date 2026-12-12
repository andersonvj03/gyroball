package com.andersonvj.gyroball.core.physics

import com.andersonvj.gyroball.core.level.Level
import com.andersonvj.gyroball.core.physics.PhysicsTuning as T
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sqrt

enum class BallState { Playing, Falling, Won }

/**
 * Simulates the ball of one level. Pure Kotlin, allocation-free in [step].
 * Coordinates are in cells; (0,0) is the top-left corner of the board, y grows downwards.
 */
class PhysicsWorld(val level: Level) {
    val walls: WallSet = WallBuilder.build(level.maze)

    private val startX = level.start.col + 0.5f
    private val startY = level.start.row + 0.5f
    private val goalX = level.goal.col + 0.5f
    private val goalY = level.goal.row + 0.5f
    private val holeX = FloatArray(level.holes.size) { level.holes[it].col + 0.5f }
    private val holeY = FloatArray(level.holes.size) { level.holes[it].row + 0.5f }

    private val sizeScale = (level.maze.cols / T.REFERENCE_COLS).pow(T.SIZE_SCALE_EXPONENT)
    private val gravity = T.GRAVITY * sizeScale
    private val maxSpeed = T.MAX_SPEED * sizeScale

    var x = startX; private set
    var y = startY; private set
    var vx = 0f; private set
    var vy = 0f; private set
    var state = BallState.Playing; private set
    /** 0..1 progress of the fall animation while [state] is Falling. */
    var fallProgress = 0f; private set
    var falls = 0; private set

    /** Strongest wall impact speed (cells/s) since the last [consumeImpact]. */
    private var impact = 0f

    private var fallFromX = 0f
    private var fallFromY = 0f
    private var fallToX = 0f
    private var fallToY = 0f

    val speed: Float get() = hypot(vx, vy)

    fun consumeImpact(): Float = impact.also { impact = 0f }

    fun reset() {
        x = startX; y = startY; vx = 0f; vy = 0f
        state = BallState.Playing
        fallProgress = 0f
        impact = 0f
    }

    /**
     * Advances the simulation. [tiltX]/[tiltY] are the board tilt in g units (-1..1),
     * positive = the ball should roll right / down the screen.
     */
    fun step(dtRaw: Float, tiltX: Float, tiltY: Float) {
        val dt = dtRaw.coerceIn(0f, T.MAX_DT)
        when (state) {
            BallState.Won -> {
                // Let the ball settle into the goal.
                x += (goalX - x) * (dt * 8f).coerceAtMost(1f)
                y += (goalY - y) * (dt * 8f).coerceAtMost(1f)
                return
            }
            BallState.Falling -> {
                fallProgress += dt / T.FALL_SECONDS
                val k = fallProgress.coerceAtMost(1f)
                x = fallFromX + (fallToX - fallFromX) * k
                y = fallFromY + (fallToY - fallFromY) * k
                if (fallProgress >= 1f) {
                    falls++
                    reset()
                }
                return
            }
            BallState.Playing -> Unit
        }

        val ax = response(tiltX) * gravity
        val ay = response(tiltY) * gravity
        val travel = (speed + hypot(ax, ay) * dt) * dt
        val steps = ceil(travel / (T.BALL_RADIUS * T.SUBSTEP_FRACTION)).toInt().coerceIn(1, 48)
        val h = dt / steps
        val damping = exp(-T.FRICTION * h)

        repeat(steps) {
            var sax = ax
            var say = ay
            // Rim of a hole gently pulls the ball in, like the real toy.
            for (i in holeX.indices) {
                val dx = holeX[i] - x
                val dy = holeY[i] - y
                val d = sqrt(dx * dx + dy * dy)
                val reach = T.HOLE_RADIUS + T.BALL_RADIUS * 0.5f
                if (d in 1e-4f..reach) {
                    val pull = T.HOLE_PULL * sizeScale * (1f - d / reach)
                    sax += dx / d * pull
                    say += dy / d * pull
                }
            }
            vx = (vx + sax * h) * damping
            vy = (vy + say * h) * damping
            val s = hypot(vx, vy)
            if (s > maxSpeed) {
                vx *= maxSpeed / s
                vy *= maxSpeed / s
            }
            x += vx * h
            y += vy * h
            collide()
            collide() // second pass resolves corners touching two walls
            if (checkTriggers()) return
        }
    }

    private fun response(t: Float): Float {
        val c = t.coerceIn(-1f, 1f)
        return if (c >= 0f) c.pow(T.TILT_RESPONSE_EXPONENT) else -(-c).pow(T.TILT_RESPONSE_EXPONENT)
    }

    private fun collide() {
        val r = T.BALL_RADIUS
        val r2 = r * r
        for (i in 0 until walls.size) {
            val cx = x.coerceIn(walls.left[i], walls.right[i])
            val cy = y.coerceIn(walls.top[i], walls.bottom[i])
            val dx = x - cx
            val dy = y - cy
            val d2 = dx * dx + dy * dy
            if (d2 >= r2) continue
            val nx: Float
            val ny: Float
            val pen: Float
            if (d2 > 1e-10f) {
                val d = sqrt(d2)
                nx = dx / d; ny = dy / d
                pen = r - d
            } else {
                // Centre inside the rectangle (should not happen with sub-steps): push out on the shortest axis.
                val toL = x - walls.left[i]
                val toR = walls.right[i] - x
                val toT = y - walls.top[i]
                val toB = walls.bottom[i] - y
                val m = minOf(toL, toR, toT, toB)
                when (m) {
                    toL -> { nx = -1f; ny = 0f }
                    toR -> { nx = 1f; ny = 0f }
                    toT -> { nx = 0f; ny = -1f }
                    else -> { nx = 0f; ny = 1f }
                }
                pen = m + r
            }
            x += nx * pen
            y += ny * pen
            val vn = vx * nx + vy * ny
            if (vn < 0f) {
                vx -= (1f + T.RESTITUTION) * vn * nx
                vy -= (1f + T.RESTITUTION) * vn * ny
                // Tangential scrub against the wall.
                vx *= 1f - T.WALL_DRAG
                vy *= 1f - T.WALL_DRAG
                if (-vn > impact) impact = -vn
            }
        }
    }

    /** Returns true when the ball left the Playing state. */
    private fun checkTriggers(): Boolean {
        val capture = T.HOLE_RADIUS * T.HOLE_CAPTURE
        for (i in holeX.indices) {
            val dx = holeX[i] - x
            val dy = holeY[i] - y
            if (dx * dx + dy * dy < capture * capture) {
                state = BallState.Falling
                fallProgress = 0f
                fallFromX = x; fallFromY = y
                fallToX = holeX[i]; fallToY = holeY[i]
                vx = 0f; vy = 0f
                return true
            }
        }
        val gx = goalX - x
        val gy = goalY - y
        val g = T.GOAL_RADIUS * T.GOAL_CAPTURE
        if (gx * gx + gy * gy < g * g) {
            state = BallState.Won
            vx = 0f; vy = 0f
            return true
        }
        return false
    }

    /** Test/debug helper: place the ball at a position with a velocity. */
    fun teleport(px: Float, py: Float, pvx: Float = 0f, pvy: Float = 0f) {
        x = px; y = py; vx = pvx; vy = pvy
        state = BallState.Playing
    }
}
