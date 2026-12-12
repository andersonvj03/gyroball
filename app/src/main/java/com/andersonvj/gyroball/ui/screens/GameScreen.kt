package com.andersonvj.gyroball.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.andersonvj.gyroball.R
import com.andersonvj.gyroball.core.level.LevelFactory
import com.andersonvj.gyroball.core.level.LevelSpec
import com.andersonvj.gyroball.core.physics.BallState
import com.andersonvj.gyroball.core.physics.PhysicsWorld
import com.andersonvj.gyroball.core.progress.CompletionResult
import com.andersonvj.gyroball.platform.Settings
import com.andersonvj.gyroball.ui.GameServices
import com.andersonvj.gyroball.ui.components.OverlayCard
import com.andersonvj.gyroball.ui.components.PauseGlyph
import com.andersonvj.gyroball.ui.components.PillButton
import com.andersonvj.gyroball.ui.components.RoundButton
import com.andersonvj.gyroball.ui.components.Star
import com.andersonvj.gyroball.ui.components.formatTime
import com.andersonvj.gyroball.ui.game.BoardFrame
import com.andersonvj.gyroball.ui.game.BoardView
import com.andersonvj.gyroball.ui.theme.Ink
import com.andersonvj.gyroball.ui.theme.InkSoft
import com.andersonvj.gyroball.ui.theme.WorldPalette
import com.andersonvj.gyroball.ui.theme.Worlds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class Phase { Countdown, Playing, Paused, Won }

/** Impact speeds (cells/s) below this are silent; [IMPACT_FULL] maps to full volume. */
private const val IMPACT_MIN = 0.7f
private const val IMPACT_FULL = 6f
private const val IMPACT_HAPTIC = 1.8f
private const val COUNTDOWN_STEP_MS = 600L
private const val WIN_CARD_DELAY_MS = 700L
private const val TOUCH_RANGE_DP = 90f
private const val MAX_FRAME_SECONDS = 0.1f

@Composable
fun GameScreen(
    levelNumber: Int,
    settings: Settings,
    services: GameServices,
    isForeground: Boolean,
    onComplete: (level: Int, timeMs: Long, parSeconds: Float) -> CompletionResult,
    onCalibrate: (x: Float, y: Float) -> Unit,
    onNext: (Int) -> Unit,
    onExit: () -> Unit,
) {
    val level = remember(levelNumber) { LevelFactory.build(levelNumber) }
    val palette = Worlds.forLevel(levelNumber)
    var attempt by remember { mutableIntStateOf(0) }
    val world = remember(level, attempt) { PhysicsWorld(level) }
    val frame = remember { BoardFrame() }

    var phase by remember { mutableStateOf(Phase.Countdown) }
    var countdown by remember { mutableIntStateOf(3) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    var falls by remember { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<CompletionResult?>(null) }
    var showWinCard by remember { mutableStateOf(false) }
    var calibratedToast by remember { mutableStateOf(false) }

    val baseline = remember { floatArrayOf(settings.calibrationX, settings.calibrationY) }
    val touchTilt = remember { floatArrayOf(0f, 0f) }
    val useTouch = settings.touchControl || !services.tilt.available
    val currentSettings by rememberUpdatedState(settings)

    fun restart() {
        attempt++
        elapsedMs = 0L
        falls = 0
        result = null
        showWinCard = false
        countdown = 3
        phase = Phase.Countdown
    }

    // Screen stays on while playing.
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    // Sensor only runs while this screen is visible and the app is in the foreground.
    DisposableEffect(isForeground, useTouch) {
        if (isForeground && !useTouch) services.tilt.start()
        onDispose { services.tilt.stop() }
    }
    LaunchedEffect(isForeground) {
        if (!isForeground && (phase == Phase.Playing || phase == Phase.Countdown)) phase = Phase.Paused
    }

    BackHandler {
        when (phase) {
            Phase.Playing, Phase.Countdown -> phase = Phase.Paused
            Phase.Paused, Phase.Won -> onExit()
        }
    }

    // 3-2-1 countdown, then optional auto-calibration.
    LaunchedEffect(attempt, phase == Phase.Countdown) {
        if (phase != Phase.Countdown) return@LaunchedEffect
        for (i in 3 downTo 1) {
            countdown = i
            services.sound.countdown()
            delay(COUNTDOWN_STEP_MS)
        }
        countdown = 0
        services.sound.go()
        if (currentSettings.autoCalibrate && !useTouch) {
            baseline[0] = services.tilt.rawX
            baseline[1] = services.tilt.rawY
        }
        phase = Phase.Playing
    }

    // Game loop: one physics step + redraw per display frame.
    LaunchedEffect(world) {
        var last = -1L
        var elapsedNanos = 0L
        while (true) {
            withFrameNanos { now ->
                val dt = if (last < 0) 0f else ((now - last) / 1e9f).coerceAtMost(MAX_FRAME_SECONDS)
                last = now
                frame.pulse = (frame.pulse + dt * 0.7f) % 1f
                val active = phase == Phase.Playing || phase == Phase.Won
                var tx = 0f
                var ty = 0f
                if (phase == Phase.Playing) {
                    val s = currentSettings.sensitivity
                    if (useTouch) {
                        tx = touchTilt[0] * s * 0.6f
                        ty = touchTilt[1] * s * 0.6f
                    } else {
                        tx = (services.tilt.rawX - baseline[0]) * s
                        ty = (services.tilt.rawY - baseline[1]) * s
                    }
                }
                if (active) {
                    val before = world.state
                    world.step(dt, tx, ty)
                    val impact = world.consumeImpact()
                    if (impact > IMPACT_MIN) {
                        val strength = ((impact - IMPACT_MIN) / (IMPACT_FULL - IMPACT_MIN)).coerceIn(0f, 1f)
                        services.sound.bump(strength)
                        if (impact > IMPACT_HAPTIC) services.haptics.bump(strength)
                    }
                    if (before == BallState.Playing && world.state == BallState.Falling) {
                        services.sound.fall()
                        services.haptics.fall()
                    }
                    if (before == BallState.Falling && world.state == BallState.Playing) falls = world.falls
                    if (phase == Phase.Playing) {
                        elapsedNanos += (dt * 1e9f).toLong()
                        val ms = elapsedNanos / 1_000_000
                        if (ms / 100 != elapsedMs / 100) elapsedMs = ms
                    }
                    if (before == BallState.Playing && world.state == BallState.Won && phase == Phase.Playing) {
                        val finalMs = elapsedNanos / 1_000_000
                        elapsedMs = finalMs
                        phase = Phase.Won
                        result = onComplete(level.number, finalMs, level.parSeconds)
                        services.sound.win()
                        services.haptics.win()
                    }
                }
                frame.ballX = world.x
                frame.ballY = world.y
                frame.tiltX = frame.tiltX + (tx - frame.tiltX) * 0.2f
                frame.tiltY = frame.tiltY + (ty - frame.tiltY) * 0.2f
                frame.fall = if (world.state == BallState.Falling) world.fallProgress.coerceIn(0f, 1f) else 0f
                frame.won = world.state == BallState.Won
                frame.invalidate()
            }
        }
    }

    LaunchedEffect(result) {
        if (result != null) {
            delay(WIN_CARD_DELAY_MS)
            showWinCard = true
        }
    }
    LaunchedEffect(calibratedToast) {
        if (calibratedToast) {
            delay(1500)
            calibratedToast = false
        }
    }

    val worldName = stringArrayResource(R.array.world_names)[level.world - 1]
    val touchRangePx = with(LocalDensity.current) { TOUCH_RANGE_DP.dp.toPx() }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.background, palette.backgroundDeep))),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Hud(
                levelNumber = levelNumber,
                worldName = worldName,
                elapsedMs = elapsedMs,
                falls = falls,
                showFalls = level.holes.isNotEmpty(),
                palette = palette,
                onPause = { if (phase == Phase.Playing || phase == Phase.Countdown) phase = Phase.Paused },
            )
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .then(
                        if (useTouch) {
                            Modifier.pointerInput(Unit) {
                                var origin = Offset.Zero
                                detectDragGestures(
                                    onDragStart = { origin = it },
                                    onDragEnd = { touchTilt[0] = 0f; touchTilt[1] = 0f },
                                    onDragCancel = { touchTilt[0] = 0f; touchTilt[1] = 0f },
                                ) { change, _ ->
                                    val d = change.position - origin
                                    touchTilt[0] = (d.x / touchRangePx).coerceIn(-1f, 1f)
                                    touchTilt[1] = (d.y / touchRangePx).coerceIn(-1f, 1f)
                                }
                            }
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                BoardView(level, world.walls, palette, frame, Modifier.fillMaxSize())
                if (phase == Phase.Countdown) CountdownBadge(countdown, palette)
            }
            val hint = when {
                phase != Phase.Countdown && phase != Phase.Playing -> null
                levelNumber == 1 -> stringResource(if (useTouch) R.string.hint_touch else R.string.hint_tilt)
                level.holes.isNotEmpty() && levelNumber <= 11 -> stringResource(R.string.hint_holes)
                useTouch && levelNumber <= 3 -> stringResource(R.string.hint_touch)
                else -> null
            }
            Text(
                hint ?: "",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSoft,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 4.dp),
            )
        }

        val dim = phase == Phase.Paused || showWinCard
        AnimatedVisibility(dim, enter = fadeIn(), exit = fadeOut()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Ink.copy(alpha = 0.45f))
                    .pointerInput(Unit) { detectDragGestures { _, _ -> } },
            )
        }

        AnimatedVisibility(
            phase == Phase.Paused,
            enter = fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut() + scaleOut(targetScale = 0.9f),
            modifier = Modifier.align(Alignment.Center),
        ) {
            PauseCard(
                palette = palette,
                calibratedToast = calibratedToast,
                showCalibrate = !useTouch,
                onResume = { phase = if (countdown > 0) Phase.Countdown else Phase.Playing },
                onRestart = { restart() },
                onCalibrate = {
                    baseline[0] = services.tilt.rawX
                    baseline[1] = services.tilt.rawY
                    onCalibrate(baseline[0], baseline[1])
                    calibratedToast = true
                },
                onExit = onExit,
            )
        }

        AnimatedVisibility(
            showWinCard,
            enter = fadeIn() + scaleIn(initialScale = 0.7f, animationSpec = spring(dampingRatio = 0.6f)),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            result?.let { r ->
                WinCard(
                    levelNumber = levelNumber,
                    result = r,
                    parSeconds = level.parSeconds,
                    palette = palette,
                    onNext = { onNext(levelNumber + 1) },
                    onReplay = { restart() },
                    onExit = onExit,
                )
            }
        }
    }
}

@Composable
private fun Hud(
    levelNumber: Int,
    worldName: String,
    elapsedMs: Long,
    falls: Int,
    showFalls: Boolean,
    palette: WorldPalette,
    onPause: () -> Unit,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        RoundButton(onClick = onPause, contentDescription = stringResource(R.string.pause)) { PauseGlyph() }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.level_label, levelNumber), style = MaterialTheme.typography.titleLarge, color = Ink)
            Text(worldName.uppercase(), style = MaterialTheme.typography.labelMedium, color = palette.wallShadow)
        }
        if (showFalls) {
            HudPill {
                Box(
                    Modifier
                        .size(12.dp)
                        .background(Brush.radialGradient(listOf(Color.Black, palette.wallShadow)), CircleShape),
                )
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.falls, falls), style = MaterialTheme.typography.titleMedium, color = Ink)
            }
            Spacer(Modifier.width(8.dp))
        }
        HudPill {
            Text(formatTime(elapsedMs), style = MaterialTheme.typography.titleMedium, color = Ink)
        }
    }
}

@Composable
private fun HudPill(content: @Composable () -> Unit) {
    Row(
        Modifier
            .background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(50))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) { content() }
}

@Composable
private fun CountdownBadge(value: Int, palette: WorldPalette) {
    val scale = remember { Animatable(1.6f) }
    LaunchedEffect(value) {
        scale.snapTo(1.6f)
        scale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium))
    }
    Box(
        Modifier
            .size(110.dp)
            .scale(scale.value)
            .background(Color.White.copy(alpha = 0.92f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            if (value > 0) "$value" else stringResource(R.string.go),
            fontSize = if (value > 0) 54.sp else 34.sp,
            style = MaterialTheme.typography.displayLarge,
            color = palette.accent,
        )
    }
}

@Composable
private fun PauseCard(
    palette: WorldPalette,
    calibratedToast: Boolean,
    showCalibrate: Boolean,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onCalibrate: () -> Unit,
    onExit: () -> Unit,
) {
    OverlayCard(Modifier.padding(32.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.pause), style = MaterialTheme.typography.headlineMedium, color = Ink)
            Spacer(Modifier.height(4.dp))
            PillButton(stringResource(R.string.resume), palette.accent, onResume, Modifier.fillMaxWidth(), icon = Icons.Rounded.PlayArrow)
            PillButton(stringResource(R.string.restart), palette.board, onRestart, Modifier.fillMaxWidth(), icon = Icons.Rounded.Refresh)
            if (showCalibrate) {
                PillButton(
                    stringResource(if (calibratedToast) R.string.calibrated else R.string.calibrate_here),
                    palette.wall, onCalibrate, Modifier.fillMaxWidth(),
                    contentColor = Ink, icon = Icons.Rounded.LocationOn,
                )
            }
            PillButton(
                stringResource(R.string.exit_to_levels), Color(0xFFF1F1F1), onExit, Modifier.fillMaxWidth(),
                contentColor = Ink, icon = Icons.AutoMirrored.Rounded.List,
            )
        }
    }
}

@Composable
private fun WinCard(
    levelNumber: Int,
    result: CompletionResult,
    parSeconds: Float,
    palette: WorldPalette,
    onNext: () -> Unit,
    onReplay: () -> Unit,
    onExit: () -> Unit,
) {
    val isLast = levelNumber == LevelSpec.LEVEL_COUNT
    OverlayCard(Modifier.padding(28.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                stringResource(if (isLast) R.string.game_complete else R.string.level_complete),
                style = MaterialTheme.typography.headlineMedium,
                color = Ink,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
                repeat(3) { i -> PoppingStar(filled = i < result.stars, index = i, big = i == 1) }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Stat(stringResource(R.string.time), formatTime(result.timeMs))
                val best = result.previousBestMs?.let { minOf(it, result.timeMs) } ?: result.timeMs
                Stat(stringResource(R.string.best), formatTime(best))
            }
            if (result.newRecord) {
                Spacer(Modifier.height(10.dp))
                Text(
                    stringResource(R.string.new_record),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier
                        .background(palette.accent, RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }
            if (result.stars < 3) {
                Spacer(Modifier.height(10.dp))
                Text(
                    stringResource(R.string.three_star_hint, formatTime((parSeconds * 1000).toLong())),
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft,
                )
            }
            Spacer(Modifier.height(20.dp))
            if (!isLast) {
                PillButton(
                    stringResource(R.string.next), palette.accent, onNext, Modifier.fillMaxWidth(),
                    icon = Icons.AutoMirrored.Rounded.ArrowForward, height = 62.dp,
                )
                Spacer(Modifier.height(10.dp))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PillButton(stringResource(R.string.replay), palette.board, onReplay, Modifier.weight(1f), icon = Icons.Rounded.Refresh)
                PillButton(
                    stringResource(R.string.levels), Color(0xFFF1F1F1), onExit, Modifier.weight(1f),
                    contentColor = Ink, icon = Icons.AutoMirrored.Rounded.List,
                )
            }
        }
    }
}

@Composable
private fun PoppingStar(filled: Boolean, index: Int, big: Boolean) {
    val scale = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(200L + index * 260L)
        launch { scale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow)) }
    }
    Star(filled, Modifier.size(if (big) 64.dp else 50.dp).scale(scale.value))
}

@Composable
private fun Stat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelMedium, color = InkSoft)
        Text(value, style = MaterialTheme.typography.titleLarge, color = Ink)
    }
}
