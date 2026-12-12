package com.andersonvj.gyroball.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.andersonvj.gyroball.BuildConfig
import com.andersonvj.gyroball.R
import com.andersonvj.gyroball.platform.Settings
import com.andersonvj.gyroball.ui.components.PillButton
import com.andersonvj.gyroball.ui.components.RoundButton
import com.andersonvj.gyroball.ui.theme.Cream
import com.andersonvj.gyroball.ui.theme.Ink
import com.andersonvj.gyroball.ui.theme.InkSoft
import com.andersonvj.gyroball.ui.theme.Worlds
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: Settings,
    hasSensor: Boolean,
    onChange: ((Settings) -> Settings) -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val palette = Worlds.forWorld(1)
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Cream)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundButton(onClick = onBack, contentDescription = stringResource(R.string.back)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.back), tint = Ink)
            }
            Spacer(Modifier.width(16.dp))
            Text(stringResource(R.string.settings), style = MaterialTheme.typography.headlineMedium, color = Ink)
        }
        Spacer(Modifier.height(4.dp))

        Section {
            ToggleRow(stringResource(R.string.sound), null, settings.sound) { v -> onChange { it.copy(sound = v) } }
            ToggleRow(stringResource(R.string.vibration), null, settings.vibration) { v -> onChange { it.copy(vibration = v) } }
        }

        Section {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.sensitivity), style = MaterialTheme.typography.titleMedium, color = Ink, modifier = Modifier.weight(1f))
                Text("${(settings.sensitivity * 100).roundToInt()} %", style = MaterialTheme.typography.titleMedium, color = palette.board)
            }
            Slider(
                value = settings.sensitivity,
                onValueChange = { v -> onChange { it.copy(sensitivity = (v * 20).roundToInt() / 20f) } },
                valueRange = 0.5f..2f,
                colors = SliderDefaults.colors(thumbColor = palette.board, activeTrackColor = palette.board, inactiveTrackColor = palette.wall),
            )
            if (hasSensor) {
                ToggleRow(stringResource(R.string.auto_calibrate), stringResource(R.string.auto_calibrate_desc), settings.autoCalibrate) { v ->
                    onChange { it.copy(autoCalibrate = v) }
                }
                ToggleRow(stringResource(R.string.touch_control), stringResource(R.string.touch_control_desc), settings.touchControl) { v ->
                    onChange { it.copy(touchControl = v) }
                }
            } else {
                Text(stringResource(R.string.no_sensor), style = MaterialTheme.typography.bodyMedium, color = InkSoft)
            }
        }

        PillButton(
            text = stringResource(R.string.reset_progress),
            color = Color(0xFFEF7F7D),
            icon = Icons.Rounded.Delete,
            onClick = { confirmReset = true },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.about), style = MaterialTheme.typography.bodyMedium, color = InkSoft, modifier = Modifier.align(Alignment.CenterHorizontally))
        Text(
            stringResource(R.string.version, BuildConfig.VERSION_NAME),
            style = MaterialTheme.typography.labelMedium,
            color = InkSoft,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text(stringResource(R.string.reset_confirm_title)) },
            text = { Text(stringResource(R.string.reset_confirm_text)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    onResetProgress()
                }) { Text(stringResource(R.string.delete), color = Color(0xFFD0504E)) }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text(stringResource(R.string.cancel), color = Ink) } },
            containerColor = Color.White,
            shape = RoundedCornerShape(28.dp),
        )
    }
}

@Composable
private fun Section(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(24.dp))
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) { content() }
}

@Composable
private fun ToggleRow(title: String, description: String?, checked: Boolean, onChecked: (Boolean) -> Unit) {
    val palette = Worlds.forWorld(1)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Ink)
            if (description != null) Text(description, style = MaterialTheme.typography.bodyMedium, color = InkSoft)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChecked,
            colors = SwitchDefaults.colors(checkedTrackColor = palette.board, checkedThumbColor = Color.White),
        )
    }
}
