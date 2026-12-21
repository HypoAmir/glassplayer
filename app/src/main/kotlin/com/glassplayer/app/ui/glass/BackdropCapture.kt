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
        artRect: android.graphics.RectF? = null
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

        val lg = LinearGradient(
            0f, 0f, W, H,
            hs(h1, if (isDark) 0.55f else 0.70f, if (isDark) 0.09f else 0.88f),
            hs(accentHue, if (isDark) 0.50f else 0.60f, if (isDark) 0.04f else 0.94f),
            Shader.TileMode.CLAMP
        )
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = lg
        c.drawRect(0f, 0f, W, H, p)
        p.shader = null

        fun blob(cx: Float, cy: Float, r: Float, color: Int) {
            val g = RadialGradient(cx, cy, r, color, android.graphics.Color.TRANSPARENT, Shader.TileMode.CLAMP)
            p.shader = g
            c.drawRect(cx - r, cy - r, cx + r, cy + r, p)
            p.shader = null
        }
        blob(W * 0.1f, H * 0.14f, W * 0.95f, hs(h1, 0.95f, if (isDark) 0.36f else 0.72f, 0.9f))
        blob(W * 0.98f, H * 0.5f, W * 0.85f, hs(h2, 0.95f, if (isDark) 0.32f else 0.70f, 0.9f))
        blob(W * 0.2f, H * 0.96f, W * 0.95f, hs(accentHue, 0.90f, if (isDark) 0.34f else 0.76f, 0.9f))

        p.style = Paint.Style.STROKE
        p.strokeWidth = 2f * (W / 400f)
        p.color = if (isDark) android.graphics.Color.argb(13, 255, 255, 255)
        else android.graphics.Color.argb(13, 20, 24, 60)
        var i = -H
        while (i < W) {
            c.drawLine(i, 0f, i + H * 0.6f, H, p)
            i += 44f * (W / 400f)
        }

        p.strokeWidth = 1f * (W / 400f)
        val cx = W * 0.5f
        val cy = H * 0.36f
        for (q in 1..14) {
            c.drawCircle(cx, cy, q * 26f * (W / 400f), p)
        }

        p.style = Paint.Style.FILL
        p.textAlign = Paint.Align.CENTER
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        p.textSize = min(W * 0.28f, 140f * (W / 400f))
        p.color = if (isDark) android.graphics.Color.argb(12, 255, 255, 255)
        else android.graphics.Color.argb(12, 20, 24, 60)
        val t = title.ifEmpty { " " }
        for (f in listOf(0.2f, 0.58f, 0.92f)) {
            c.drawText(t, W / 2f, H * f, p)
        }
        p.style = Paint.Style.STROKE
        p.strokeWidth = 2f
        p.color = if (isDark) android.graphics.Color.argb(34, 255, 255, 255)
        else android.graphics.Color.argb(30, 20, 24, 60)
        for (f in listOf(0.2f, 0.58f, 0.92f)) {
            c.drawText(t, W / 2f, H * f, p)
        }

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
