package com.glassplayer.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.glassplayer.app.data.GlassOptics
import com.glassplayer.app.ui.glass.liquidGlass

/**
 * Moon / sun switch: 92x46 glass pill, glass knob that springs between the two ends,
 * moon <-> sun icons cross-rotate, stars fade in for night and clouds for day.
 */
@Composable
fun ThemeSwitch(
    isDark: Boolean,
    optics: GlassOptics,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val p by animateFloatAsState(
        targetValue = if (isDark) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.53f, stiffness = 260f),
        label = "themeP"
    )
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val grow: Dp by animateDpAsState(
        targetValue = if (pressed) 6.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "themeGrow"
    )

    // The switch geometry is fixed left-to-right, whatever the layout direction is.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = modifier
                .size(width = 92.dp, height = 46.dp)
                .liquidGlass(optics, 23.dp, isDark)
                .clickable(
                    interactionSource = source,
                    indication = null,
                    role = Role.Switch,
                    onClickLabel = contentDescription
                ) { onToggle(!isDark) }
        ) {
            // stars (night)
            Canvas(Modifier.size(width = 92.dp, height = 46.dp).alpha(p.coerceIn(0f, 1f))) {
                val c = Color.White
                drawCircle(c, 1.5.dp.toPx(), Offset(17.5.dp.toPx(), 17.5.dp.toPx()))
                drawCircle(c, 1.2.dp.toPx(), Offset(29.5.dp.toPx(), 11.5.dp.toPx()))
                drawCircle(c.copy(alpha = 0.8f), 1.5.dp.toPx(), Offset(37.5.dp.toPx(), 26.5.dp.toPx()))
                drawCircle(c, 1.0.dp.toPx(), Offset(47.5.dp.toPx(), 15.5.dp.toPx()))
            }
            // clouds / sun glow dots (day)
            Canvas(Modifier.size(width = 92.dp, height = 46.dp).alpha((1f - p).coerceIn(0f, 1f))) {
                val c = Color(0xFFFFB020)
                drawCircle(c, 2.dp.toPx(), Offset(74.dp.toPx(), 23.dp.toPx()))
                drawCircle(c, 1.5.dp.toPx(), Offset(63.dp.toPx(), 16.dp.toPx()))
                drawCircle(c.copy(alpha = 0.8f), 2.dp.toPx(), Offset(55.dp.toPx(), 30.dp.toPx()))
                drawCircle(c, 1.2.dp.toPx(), Offset(46.dp.toPx(), 20.dp.toPx()))
            }
            // knob
            val w = 38.dp + grow
            val h = 38.dp - grow * 0.3f
            Box(
                modifier = Modifier
                    .offset(x = 4.dp + 46.dp * p - (w - 38.dp) / 2, y = 4.dp + (38.dp - h) / 2)
                    .size(width = w, height = h)
                    .liquidGlass(optics, 19.dp, isDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.DarkMode,
                    contentDescription = null,
                    tint = Color(0xFFEEF0FF),
                    modifier = Modifier
                        .size(22.dp)
                        .alpha(p.coerceIn(0f, 1f))
                        .rotate(-135f * (1f - p))
                )
                Icon(
                    Icons.Filled.LightMode,
                    contentDescription = null,
                    tint = Color(0xFFFF9F0A),
                    modifier = Modifier
                        .size(22.dp)
                        .alpha((1f - p).coerceIn(0f, 1f))
                        .rotate(135f * p)
                )
            }
        }
    }
}
