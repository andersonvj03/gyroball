package com.andersonvj.gyroball.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.andersonvj.gyroball.platform.Haptics
import com.andersonvj.gyroball.platform.ProgressRepository
import com.andersonvj.gyroball.platform.SettingsRepository
import com.andersonvj.gyroball.platform.SoundFx
import com.andersonvj.gyroball.platform.TiltSensor
import com.andersonvj.gyroball.ui.screens.GameScreen
import com.andersonvj.gyroball.ui.screens.HomeScreen
import com.andersonvj.gyroball.ui.screens.LevelSelectScreen
import com.andersonvj.gyroball.ui.screens.SettingsScreen
import kotlinx.coroutines.flow.StateFlow

/** Device services shared by every screen; created once by MainActivity. */
class GameServices(val tilt: TiltSensor, val sound: SoundFx, val haptics: Haptics)

/** Screens encoded as ints so the current one survives process death via rememberSaveable. */
private object Route {
    const val HOME = 0
    const val LEVELS = -1
    const val SETTINGS = -2
    // Positive values = game at that level.
}

@Composable
fun GyroBallApp(
    progressRepo: ProgressRepository,
    settingsRepo: SettingsRepository,
    services: GameServices,
    foreground: StateFlow<Boolean>,
) {
    val progress by progressRepo.progress.collectAsState()
    val settings by settingsRepo.settings.collectAsState()
    val isForeground by foreground.collectAsState()
    var route by rememberSaveable { mutableIntStateOf(Route.HOME) }

    LaunchedEffect(settings.sound, settings.vibration) {
        services.sound.enabled = settings.sound
        services.haptics.enabled = settings.vibration
    }

    if (route == Route.LEVELS) BackHandler { route = Route.HOME }

    AnimatedContent(
        targetState = route,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "route",
    ) { r ->
        when {
            r == Route.HOME -> HomeScreen(
                progress = progress,
                onPlay = { route = it },
                onLevels = { route = Route.LEVELS },
                onSettings = { route = Route.SETTINGS },
            )
            r == Route.LEVELS -> LevelSelectScreen(
                progress = progress,
                onBack = { route = Route.HOME },
                onLevel = { if (progress.isUnlocked(it)) route = it },
            )
            r == Route.SETTINGS -> SettingsScreen(
                settings = settings,
                hasSensor = services.tilt.available,
                onChange = settingsRepo::update,
                onResetProgress = progressRepo::reset,
                onBack = { route = Route.HOME },
            )
            else -> key(r) {
                GameScreen(
                    levelNumber = r,
                    settings = settings,
                    services = services,
                    isForeground = isForeground,
                    onComplete = progressRepo::complete,
                    onCalibrate = { x, y -> settingsRepo.update { it.copy(calibrationX = x, calibrationY = y) } },
                    onNext = { route = it },
                    onExit = { route = Route.LEVELS },
                )
            }
        }
    }
}
