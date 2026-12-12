package com.andersonvj.gyroball.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.andersonvj.gyroball.R
import com.andersonvj.gyroball.core.level.LevelFactory
import com.andersonvj.gyroball.core.level.LevelSpec
import com.andersonvj.gyroball.core.physics.WallBuilder
import com.andersonvj.gyroball.core.progress.ProgressSnapshot
import com.andersonvj.gyroball.ui.components.PillButton
import com.andersonvj.gyroball.ui.components.Star
import com.andersonvj.gyroball.ui.game.BoardFrame
import com.andersonvj.gyroball.ui.game.BoardView
import com.andersonvj.gyroball.ui.theme.Ink
import com.andersonvj.gyroball.ui.theme.InkSoft
import com.andersonvj.gyroball.ui.theme.Worlds
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos

private const val DEMO_LEVEL = 3
private const val DEMO_CELLS_PER_SECOND = 2.6f

@Composable
fun HomeScreen(
    progress: ProgressSnapshot,
    onPlay: (Int) -> Unit,
    onLevels: () -> Unit,
    onSettings: () -> Unit,
) {
    val current = progress.unlocked
    val palette = Worlds.forLevel(current)
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.background, palette.backgroundDeep))),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(12.dp))
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayLarge,
                color = Ink,
            )
            Text(
                stringResource(R.string.tagline),
                style = MaterialTheme.typography.titleMedium,
                color = InkSoft,
            )
            Spacer(Modifier.height(20.dp))
            DemoBoard(
                current,
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier
                    .background(Color.White.copy(alpha = 0.7f), RoundedCornerShape(50))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Star(filled = true, modifier = Modifier.size(20.dp))
                Text(
                    stringResource(R.string.stars_total, progress.totalStars, LevelSpec.LEVEL_COUNT * 3),
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                )
            }
            Spacer(Modifier.height(18.dp))
            PillButton(
                text = stringResource(R.string.play_level, current),
                color = palette.accent,
                icon = Icons.Rounded.PlayArrow,
                onClick = { onPlay(current) },
                modifier = Modifier.fillMaxWidth(),
                height = 64.dp,
            )
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PillButton(
                    text = stringResource(R.string.levels),
                    color = palette.board,
                    icon = Icons.AutoMirrored.Rounded.List,
                    onClick = onLevels,
                    modifier = Modifier.weight(1f),
                )
                PillButton(
                    text = stringResource(R.string.settings),
                    color = Color.White,
                    contentColor = Ink,
                    icon = Icons.Rounded.Settings,
                    onClick = onSettings,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                stringResource(R.string.offline_badge),
                style = MaterialTheme.typography.labelMedium,
                color = InkSoft,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** A small maze where the ball rolls along the solution by itself, as an animated logo. */
@Composable
private fun DemoBoard(currentLevel: Int, modifier: Modifier) {
    val level = remember { LevelFactory.build(DEMO_LEVEL) }
    val walls = remember(level) { WallBuilder.build(level.maze) }
    val palette = Worlds.forLevel(currentLevel)
    val frame = remember { BoardFrame() }
    LaunchedEffect(level) {
        val path = level.solution
        val start = withInfiniteAnimationFrameNanos { it }
        while (true) {
            withInfiniteAnimationFrameNanos { now ->
                val t = (now - start) / 1_000_000_000f
                val cycle = path.size / DEMO_CELLS_PER_SECOND + 1.2f
                val local = t % cycle
                val pos = (local * DEMO_CELLS_PER_SECOND).coerceAtMost(path.size - 1f)
                val i = pos.toInt().coerceAtMost(path.size - 2)
                val f = pos - i
                frame.ballX = path[i].col + 0.5f + (path[i + 1].col - path[i].col) * f
                frame.ballY = path[i].row + 0.5f + (path[i + 1].row - path[i].row) * f
                frame.pulse = (t * 0.8f) % 1f
                frame.won = pos >= path.size - 1f
                frame.invalidate()
            }
        }
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        BoardView(
            level, walls, palette, frame,
            Modifier
                .fillMaxSize()
                .aspectRatio(level.maze.cols / level.maze.rows.toFloat(), matchHeightConstraintsFirst = true),
        )
    }
}
