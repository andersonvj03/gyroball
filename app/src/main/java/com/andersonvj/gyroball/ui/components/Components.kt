package com.andersonvj.gyroball.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.andersonvj.gyroball.ui.theme.Ink
import com.andersonvj.gyroball.ui.theme.StarEmpty
import com.andersonvj.gyroball.ui.theme.StarGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Chunky toy-like button: coloured face over a darker "base" that it sinks into when pressed. */
@Composable
fun PillButton(
    text: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = Color.White,
    icon: ImageVector? = null,
    height: Dp = 58.dp,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val depth by animateFloatAsState(if (pressed) 0f else 1f, spring(stiffness = Spring.StiffnessHigh), label = "depth")
    val base = lerp(color, Color.Black, 0.22f)
    Box(
        modifier
            .height(height + 5.dp)
            .clickable(interaction, indication = null, role = Role.Button, onClick = onClick),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(height)
                .align(Alignment.BottomCenter)
                .background(base, RoundedCornerShape(50)),
        )
        Row(
            Modifier
                .fillMaxWidth()
                .height(height)
                .padding(bottom = (5 * depth).dp)
                .align(Alignment.BottomCenter)
                .padding(top = ((1 - depth) * 5).dp)
                .background(color, RoundedCornerShape(50))
                .border(1.5.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(50))
                .padding(horizontal = 22.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(22.dp))
                Box(Modifier.size(8.dp))
            }
            Text(text, style = MaterialTheme.typography.labelLarge, color = contentColor)
        }
    }
}

/** Round white button with a soft shadow, for HUD and top bars. */
@Composable
fun RoundButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.9f else 1f, label = "scale")
    Box(
        modifier
            .size(size)
            .scale(scale)
            .shadow(6.dp, CircleShape, ambientColor = Ink.copy(alpha = 0.3f), spotColor = Ink.copy(alpha = 0.3f))
            .background(Color.White, CircleShape)
            .clickable(interaction, indication = null, role = Role.Button, onClickLabel = contentDescription, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
fun PauseGlyph(color: Color = Ink, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier) {
        val w = size.width * 0.26f
        val r = androidx.compose.ui.geometry.CornerRadius(w / 2)
        drawRoundRect(color, topLeft = Offset(size.width * 0.14f, 0f), size = androidx.compose.ui.geometry.Size(w, size.height), cornerRadius = r)
        drawRoundRect(color, topLeft = Offset(size.width * 0.60f, 0f), size = androidx.compose.ui.geometry.Size(w, size.height), cornerRadius = r)
    }
}

/** Five-point star with rounded joins. */
@Composable
fun Star(filled: Boolean, modifier: Modifier = Modifier, color: Color = StarGold) {
    Canvas(modifier) {
        val path = Path()
        val cx = size.width / 2
        val cy = size.height / 2 + size.height * 0.04f
        val outer = size.minDimension / 2 * 0.92f
        val inner = outer * 0.48f
        for (i in 0 until 10) {
            val rad = if (i % 2 == 0) outer else inner
            val a = -PI / 2 + i * PI / 5
            val x = cx + (rad * cos(a)).toFloat()
            val y = cy + (rad * sin(a)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        val fill = if (filled) color else StarEmpty
        drawPath(path, fill)
        drawPath(path, fill, style = Stroke(width = size.minDimension * 0.12f, join = StrokeJoin.Round))
        if (filled) {
            drawCircle(Color.White.copy(alpha = 0.55f), radius = size.minDimension * 0.07f, center = Offset(cx - outer * 0.2f, cy - outer * 0.2f))
        }
    }
}

@Composable
fun StarsRow(stars: Int, starSize: Dp, modifier: Modifier = Modifier, spacing: Dp = 2.dp) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(spacing)) {
        repeat(3) { Star(filled = it < stars, modifier = Modifier.size(starSize)) }
    }
}

/** Card used for pause and victory overlays. */
@Composable
fun OverlayCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier
            .shadow(24.dp, RoundedCornerShape(32.dp), ambientColor = Ink, spotColor = Ink)
            .background(Color.White, RoundedCornerShape(32.dp))
            .padding(24.dp),
    ) { content() }
}

fun formatTime(ms: Long): String {
    val totalTenths = ms / 100
    val minutes = totalTenths / 600
    val seconds = (totalTenths / 10) % 60
    val tenths = totalTenths % 10
    return String.format(java.util.Locale.ROOT, "%d:%02d.%d", minutes, seconds, tenths)
}

@Composable
fun IconGlyph(icon: ImageVector, tint: Color = Ink, size: Dp = 22.dp) {
    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size))
}
