package com.glassplayer.app.ui.glass

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.glassplayer.app.data.Track
import kotlin.math.min

@Stable
class BackdropStore {
    var bitmap: Bitmap? by mutableStateOf(null)
        private set
    var version: Int by mutableIntStateOf(0)
        private set
    var screenWidthPx: Float by mutableFloatStateOf(1f)
    var screenHeightPx: Float by mutableFloatStateOf(1f)

    private var bw = 0
    private var bh = 0

    fun ensureSize(widthPx: Int, heightPx: Int) {
        if (widthPx <= 0 || heightPx <= 0) return
        screenWidthPx = widthPx.toFloat()
        screenHeightPx = heightPx.toFloat()
        // Slightly higher res than screen for sharper refraction
        val scale = min(1.5f, 1600f / min(widthPx, heightPx).coerceAtLeast(1))
        val tw = (widthPx * scale).toInt().coerceAtLeast(1)
        val th = (heightPx * scale).toInt().coerceAtLeast(1)
        if (bitmap != null && bw == tw && bh == th) return
        bitmap?.recycle()
        bw = tw
        bh = th
        bitmap = Bitmap.createBitmap(tw, th, Bitmap.Config.ARGB_8888)
        version++
    }

    fun paint(
        isDark: Boolean,
        accentHue: Float,
        track: Track?,
        title: String,
        artRect: android.graphics.RectF? = null,
        bgColor: Int? = null
    ) {
        val bmp = bitmap ?: return
        val c = AndroidCanvas(bmp)
        val W = bmp.width.toFloat()
        val H = bmp.height.toFloat()

        fun hs(h: Float, s: Float, l: Float, a: Float = 1f): Int {
            val col = Color.hsl(h % 360f, s.coerceIn(0f, 1f), l.coerceIn(0f, 1f), a)
            return android.graphics.Color.argb(
                (col.alpha * 255).toInt(),
                (col.red * 255).toInt(),
                (col.green * 255).toInt(),
                (col.blue * 255).toInt()
            )
        }

        val h1 = track?.hue1 ?: accentHue
        val h2 = track?.hue2 ?: (accentHue + 40f)

        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        // Plain backdrop: pure black in dark mode, soft white in light mode. No texts, rings or lines.
        c.drawColor(
            bgColor ?: if (isDark) android.graphics.Color.BLACK
            else android.graphics.Color.rgb(242, 243, 250)
        )

        artRect?.let { r ->
            val ag = LinearGradient(
                r.left, r.top, r.right, r.bottom,
                hs(h1, 0.85f, 0.55f),
                hs(h2, 0.80f, 0.38f),
                Shader.TileMode.CLAMP
            )
            p.style = Paint.Style.FILL
            p.shader = ag
            c.drawRoundRect(r, 24f * (W / 400f), 24f * (W / 400f), p)
            p.shader = null
            val acx = r.centerX()
            val acy = r.centerY()
            p.color = android.graphics.Color.argb(230, 8, 10, 28)
            c.drawCircle(acx, acy, r.width() * 0.13f, p)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 5f
            p.color = android.graphics.Color.argb(102, 255, 255, 255)
            c.drawCircle(acx, acy, r.width() * 0.13f, p)
        }

        version++
    }

    fun release() {
        bitmap?.recycle()
        bitmap = null
    }
}

val LocalBackdrop = staticCompositionLocalOf<BackdropStore?> { null }

@Composable
fun rememberBackdropStore(): BackdropStore {
    val store = remember { BackdropStore() }
    DisposableEffect(Unit) {
        onDispose { store.release() }
    }
    return store
}
