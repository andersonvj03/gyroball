package com.andersonvj.gyroball.platform

import com.andersonvj.gyroball.core.level.LevelFactory
import com.andersonvj.gyroball.core.progress.CompletionResult
import com.andersonvj.gyroball.core.progress.KeyValueStore
import com.andersonvj.gyroball.core.progress.ProgressBook
import com.andersonvj.gyroball.core.progress.ProgressSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProgressRepository(store: KeyValueStore) {
    private val book = ProgressBook(store).apply {
        rerateStars { LevelFactory.build(it).parSeconds }
    }
    private val _progress = MutableStateFlow(book.load())
    val progress: StateFlow<ProgressSnapshot> = _progress.asStateFlow()

    fun complete(level: Int, timeMs: Long, parSeconds: Float): CompletionResult =
        book.complete(level, timeMs, parSeconds).also { _progress.value = book.load() }

    fun reset() {
        book.reset()
        _progress.value = book.load()
    }
}

data class Settings(
    val sound: Boolean = true,
    val vibration: Boolean = true,
    val sensitivity: Float = 1f,
    val touchControl: Boolean = false,
    val autoCalibrate: Boolean = true,
    val calibrationX: Float = 0f,
    val calibrationY: Float = 0f,
)

class SettingsRepository(private val store: KeyValueStore) {
    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<Settings> = _settings.asStateFlow()

    private fun load() = Settings(
        sound = store.getBoolean("sound", true),
        vibration = store.getBoolean("vibration", true),
        sensitivity = store.getFloat("sensitivity", 1f),
        touchControl = store.getBoolean("touch", false),
        autoCalibrate = store.getBoolean("autoCal", true),
        calibrationX = store.getFloat("calX", 0f),
        calibrationY = store.getFloat("calY", 0f),
    )

    fun update(transform: (Settings) -> Settings) {
        val s = transform(_settings.value)
        store.edit {
            putBoolean("sound", s.sound)
            putBoolean("vibration", s.vibration)
            putFloat("sensitivity", s.sensitivity.coerceIn(0.5f, 2f))
            putBoolean("touch", s.touchControl)
            putBoolean("autoCal", s.autoCalibrate)
            putFloat("calX", s.calibrationX)
            putFloat("calY", s.calibrationY)
        }
        _settings.value = s.copy(sensitivity = s.sensitivity.coerceIn(0.5f, 2f))
    }
}
