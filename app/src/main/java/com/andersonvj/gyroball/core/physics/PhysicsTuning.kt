package com.andersonvj.gyroball.core.physics

/** Every physical constant of the game, in cell units (1.0 = one maze cell). */
object PhysicsTuning {
    const val BALL_RADIUS = 0.27f
    const val WALL_THICKNESS = 0.16f
    const val HOLE_RADIUS = 0.30f
    const val GOAL_RADIUS = 0.34f

    /** Acceleration (cells/s²) at a full 1 g tilt on a reference board [REFERENCE_COLS] wide. */
    const val GRAVITY = 17f
    const val MAX_SPEED = 9.5f
    /** Exponential velocity damping per second (rolling friction + air). */
    const val FRICTION = 0.85f
    /** Bounciness against walls (0 = dead stop, 1 = perfect bounce). */
    const val RESTITUTION = 0.32f
    /** Slide friction applied along the wall while touching it. */
    const val WALL_DRAG = 0.04f

    /** Boards are scaled so the ball feels similar on screen whatever the cell count. */
    const val REFERENCE_COLS = 8f
    const val SIZE_SCALE_EXPONENT = 0.6f

    /** Ball centre must get this close (fraction of hole radius) to fall in. */
    const val HOLE_CAPTURE = 0.8f
    /** Pull towards a hole centre when rolling over its rim (cells/s²). */
    const val HOLE_PULL = 6f
    const val FALL_SECONDS = 0.45f

    const val GOAL_CAPTURE = 0.75f

    /** Max displacement per sub-step as a fraction of the ball radius (prevents tunnelling). */
    const val SUBSTEP_FRACTION = 0.4f
    const val MAX_DT = 0.05f
}
