package com.andersonvj.gyroball.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.andersonvj.gyroball.R
import com.andersonvj.gyroball.core.level.LevelSpec
import com.andersonvj.gyroball.core.progress.ProgressSnapshot
import com.andersonvj.gyroball.ui.components.RoundButton
import com.andersonvj.gyroball.ui.components.Star
import com.andersonvj.gyroball.ui.components.StarsRow
import com.andersonvj.gyroball.ui.theme.Cream
import com.andersonvj.gyroball.ui.theme.Ink
import com.andersonvj.gyroball.ui.theme.InkSoft
import com.andersonvj.gyroball.ui.theme.WorldPalette
import com.andersonvj.gyroball.ui.theme.Worlds

private const val COLUMNS = 5

@Composable
fun LevelSelectScreen(progress: ProgressSnapshot, onBack: () -> Unit, onLevel: (Int) -> Unit) {
    val worldNames = stringArrayResource(R.array.world_names)
    // Each world = 1 header + 10 tiles; open scrolled to the current world.
    val currentWorld = (progress.unlocked - 1) / LevelSpec.LEVELS_PER_WORLD
    val gridState = rememberLazyGridState(initialFirstVisibleItemIndex = currentWorld * (LevelSpec.LEVELS_PER_WORLD + 1))

    Column(
        Modifier
            .fillMaxSize()
            .background(Cream)
            .safeDrawingPadding(),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundButton(onClick = onBack, contentDescription = stringResource(R.string.back)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.back), tint = Ink)
            }
            Spacer(Modifier.width(16.dp))
            Text(stringResource(R.string.levels), style = MaterialTheme.typography.headlineMedium, color = Ink, modifier = Modifier.weight(1f))
            Star(true, Modifier.size(22.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                stringResource(R.string.stars_total, progress.totalStars, LevelSpec.LEVEL_COUNT * 3),
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(COLUMNS),
            state = gridState,
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            for (world in 1..LevelSpec.WORLD_COUNT) {
                val palette = Worlds.forWorld(world)
                val first = (world - 1) * LevelSpec.LEVELS_PER_WORLD + 1
                val range = first until first + LevelSpec.LEVELS_PER_WORLD
                item(key = "w$world", span = { GridItemSpan(COLUMNS) }) {
                    WorldHeader(
                        world = world,
                        name = worldNames[world - 1],
                        palette = palette,
                        stars = range.sumOf { progress.starsOf(it) },
                        unlocked = progress.isUnlocked(first),
                    )
                }
                for (n in range) {
                    item(key = n) {
                        LevelTile(
                            number = n,
                            stars = progress.starsOf(n),
                            unlocked = progress.isUnlocked(n),
                            isCurrent = n == progress.unlocked && !progress.isCompleted(n),
                            palette = palette,
                            onClick = { onLevel(n) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorldHeader(world: Int, name: String, palette: WorldPalette, stars: Int, unlocked: Boolean) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 2.dp)
            .background(
                Brush.horizontalGradient(listOf(palette.board, palette.wall)),
                RoundedCornerShape(20.dp),
            )
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.world_label, world).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.85f),
            )
            Text(name, style = MaterialTheme.typography.titleLarge, color = Color.White)
        }
        if (unlocked) {
            Row(
                Modifier
                    .background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Star(true, Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("$stars/30", style = MaterialTheme.typography.labelLarge, color = Ink)
            }
        } else {
            Icon(Icons.Rounded.Lock, contentDescription = stringResource(R.string.locked), tint = Color.White)
        }
    }
}

@Composable
private fun LevelTile(
    number: Int,
    stars: Int,
    unlocked: Boolean,
    isCurrent: Boolean,
    palette: WorldPalette,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val label = stringResource(R.string.level_label, number)
    val lockedLabel = stringResource(R.string.locked)
    Column(
        Modifier
            .aspectRatio(0.82f)
            .shadow(if (unlocked) 3.dp else 0.dp, shape, ambientColor = palette.wallShadow, spotColor = palette.wallShadow)
            .background(if (unlocked) Color.White else Color.White.copy(alpha = 0.45f), shape)
            .then(if (isCurrent) Modifier.border(3.dp, palette.accent, shape) else Modifier)
            .clickable(enabled = unlocked, onClick = onClick)
            .semantics { contentDescription = if (unlocked) label else "$label, $lockedLabel" }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        Box(
            Modifier
                .size(38.dp)
                .background(if (unlocked) palette.board else palette.wall.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (unlocked) {
                Text("$number", color = Color.White, fontSize = 16.sp, style = MaterialTheme.typography.labelLarge)
            } else {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
        if (unlocked) StarsRow(stars, 11.dp) else Text("$number", style = MaterialTheme.typography.labelMedium, color = InkSoft)
    }
}
