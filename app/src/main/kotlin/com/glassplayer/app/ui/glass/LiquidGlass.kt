package com.glassplayer.app.ui.glass

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.geometry.Offset
import com.glassplayer.app.data.GlassOptics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Native GLES liquid-glass surface. The shared backdrop is uploaded to an off-screen
 * OpenGL ES renderer; the resulting per-surface texture is drawn by Compose.
 */
fun Modifier.liquidGlass(
    optics: GlassOptics = GlassOptics(),
    cornerRadius: Dp = 22.dp,
    isDark: Boolean = true,
    enabled: Boolean = true,
    selected: Boolean = false,
    zoom: Float = 1.08f,
    type: Float = 0f,
    veil: Float = 0.3f,
    hue1: Float = 265f,
    hue2: Float = 330f,
): Modifier = composed {
    val backdrop = LocalBackdrop.current
    val density = LocalDensity.current
    var position by remember { mutableStateOf(Offset.Zero) }
    var surfaceSize by remember { mutableStateOf(IntSize.Zero) }
    val backdropVersion = backdrop?.version ?: 0
    val source = backdrop?.bitmap
    val radiusPx = with(density) { cornerRadius.toPx() }
    val rendered by produceState<Bitmap?>(null, source, backdropVersion, position, surfaceSize,
        optics.ior, optics.thickness, optics.dispersion, radiusPx, isDark, selected, type, enabled) {
        value = null
        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            source != null && !source.isRecycled && surfaceSize.width > 1 && surfaceSize.height > 1 &&
            backdrop.screenWidthPx > 1f && backdrop.screenHeightPx > 1f
        ) {
            val x = position.x
            val y = position.y
            val w = surfaceSize.width
            val h = surfaceSize.height
            val screenW = backdrop.screenWidthPx
            val screenH = backdrop.screenHeightPx
            value = withContext(Dispatchers.Default) {
                NativeGlassRenderer.render(
                    backdrop = source,
                    x = x, y = y,
                    width = w, height = h,
                    screenWidth = screenW, screenHeight = screenH,
                    radius = radiusPx,
                    ior = optics.ior,
                    thickness = optics.thickness,
                    dispersion = optics.dispersion,
                    dark = isDark
                )
            }
        }
    }

    this
        .onGloballyPositioned { position = it.positionInRoot() }
        .onSizeChanged { surfaceSize = it }
        .clip(RoundedCornerShape(cornerRadius))
        .drawWithCache {
            val image = rendered?.asImageBitmap()
            onDrawBehind {
                if (image != null) {
                    drawImage(image)
                } else {
                    drawRect(
                        if (isDark) Color.White.copy(alpha = 0.12f)
                        else Color.White.copy(alpha = 0.55f)
                    )
                    drawRect(
                        Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.28f), Color.Transparent)
                        )
                    )
                }
            }
        }
}

fun Modifier.simpleGlass(
    isDark: Boolean = true,
    cornerRadius: Dp = 22.dp,
    alpha: Float = 0.18f
): Modifier = this
    .clip(RoundedCornerShape(cornerRadius))
    .background(if (isDark) Color.White.copy(alpha = alpha) else Color.White.copy(alpha = 0.5f))
    .border(
        width = 1.dp,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isDark) 0.35f else 0.7f),
                Color.White.copy(alpha = if (isDark) 0.08f else 0.25f)
            )
        ),
        shape = RoundedCornerShape(cornerRadius)
    )

fun coverBrush(hue1: Float, hue2: Float): Brush = Brush.linearGradient(
    colors = listOf(Color.hsl(hue1 % 360f, 0.85f, 0.55f), Color.hsl(hue2 % 360f, 0.80f, 0.38f))
)

fun vinylBrush(hue1: Float, hue2: Float): Brush = Brush.radialGradient(
    colors = listOf(
        Color(0xFF080A1C).copy(alpha = 0.92f),
        Color.White.copy(alpha = 0.4f),
        Color.Transparent,
        Color.hsl(hue1 % 360f, 0.85f, 0.55f),
        Color.hsl(hue2 % 360f, 0.80f, 0.38f)
    )
)
