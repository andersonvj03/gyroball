package com.andersonvj.gyroball

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.andersonvj.gyroball.platform.Haptics
import com.andersonvj.gyroball.platform.PrefsStore
import com.andersonvj.gyroball.platform.ProgressRepository
import com.andersonvj.gyroball.platform.SettingsRepository
import com.andersonvj.gyroball.platform.SoundFx
import com.andersonvj.gyroball.platform.TiltSensor
import com.andersonvj.gyroball.ui.GameServices
import com.andersonvj.gyroball.ui.GyroBallApp
import com.andersonvj.gyroball.ui.theme.GyroBallTheme
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {
    private val foreground = MutableStateFlow(true)
    private lateinit var services: GameServices

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val progress = ProgressRepository(PrefsStore(getSharedPreferences("progress", Context.MODE_PRIVATE)))
        val settings = SettingsRepository(PrefsStore(getSharedPreferences("settings", Context.MODE_PRIVATE)))
        services = GameServices(TiltSensor(this), SoundFx(), Haptics(this))

        setContent {
            GyroBallTheme {
                GyroBallApp(progress, settings, services, foreground)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        foreground.value = true
    }

    override fun onPause() {
        foreground.value = false
        super.onPause()
    }

    override fun onDestroy() {
        services.tilt.release()
        services.sound.release()
        super.onDestroy()
    }
}
