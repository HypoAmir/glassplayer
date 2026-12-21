package com.glassplayer.app.ui.components

import com.glassplayer.app.ui.theme.LocalAccent
import com.glassplayer.app.ui.theme.LocalDim
import com.glassplayer.app.ui.theme.LocalRail
import com.glassplayer.app.ui.theme.LocalTx
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.foundation.Image
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassplayer.app.data.GlassOptics
import com.glassplayer.app.data.Track
import com.glassplayer.app.ui.Strings
import com.glassplayer.app.ui.glass.coverBrush
import com.glassplayer.app.ui.glass.liquidGlass
import com.glassplayer.app.data.AppLanguage
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri

@Composable
fun rememberArtworkColors(
    artworkUri: String?,
    fallbackHue: Float,
    secondFallbackHue: Float
): Pair<Color, Color> {
    val context = LocalContext.current
    val fallback = Color.hsl(fallbackHue, 0.68f, 0.48f) to
        Color.hsl(secondFallbackHue, 0.62f, 0.36f)

    val palette by produceState(initialValue = fallback, artworkUri, fallbackHue, secondFallbackHue) {
        value = fallback
        if (!artworkUri.isNullOrBlank()) {
            value = withContext(Dispatchers.IO) {
                runCatching {
                    val bitmap = context.contentResolver.openInputStream(Uri.parse(artworkUri))?.use { stream ->
                        val options = BitmapFactory.Options().apply { inSampleSize = 16 }
                        BitmapFactory.decodeStream(stream, null, options)
                    } ?: return@runCatching fallback

                    try {
                        var red = 0.0
                        var green = 0.0
                        var blue = 0.0
                        var weightSum = 0.0
                        val stepX = (bitmap.width / 32).coerceAtLeast(1)
                        val stepY = (bitmap.height / 32).coerceAtLeast(1)
                        for (y in 0 until bitmap.height step stepY) {
                            for (x in 0 until bitmap.width step stepX) {
                                val pixel = bitmap.getPixel(x, y)
                                val r = android.graphics.Color.red(pixel) / 255.0
                                val g = android.graphics.Color.green(pixel) / 255.0
                                val b = android.graphics.Color.blue(pixel) / 255.0
                                val hsv = FloatArray(3)
                                android.graphics.Color.RGBToHSV(
                                    (r * 255).toInt(), (g * 255).toInt(), (b * 255).toInt(), hsv
                                )
                                if (hsv[2] < 0.12f || hsv[2] > 0.96f) continue
                                val weight = 0.25 + hsv[1].toDouble()
                                red += r * weight
                                green += g * weight
                                blue += b * weight
                                weightSum += weight
                            }
                        }
                        if (weightSum <= 0.0) fallback else {
                            val dominant = Color(
                                (red / weightSum).toFloat().coerceIn(0f, 1f),
                                (green / weightSum).toFloat().coerceIn(0f, 1f),
                                (blue / weightSum).toFloat().coerceIn(0f, 1f)
                            )
                            val hsv = FloatArray(3)
                            android.graphics.Color.RGBToHSV(
                                (dominant.red * 255).toInt(),
                                (dominant.green * 255).toInt(),
                                (dominant.blue * 255).toInt(),
                                hsv
                            )
                            val companion = Color.hsl(
                                (hsv[0] + 34f) % 360f,
                                (hsv[1] * 0.82f).coerceIn(0.35f, 0.85f),
                                (hsv[2] * 0.72f).coerceIn(0.22f, 0.58f)
                            )
                            dominant to companion
                        }
                    } finally {
                        bitmap.recycle()
                    }
                }.getOrDefault(fallback)
            }
        }
    }
    return palette
}

@Composable
fun CoverArt(
    hue1: Float,
    hue2: Float,
    size: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
    rounded: androidx.compose.ui.unit.Dp = 12.dp,
    artworkUri: String? = null
) {
    val context = LocalContext.current
    val artwork by produceState<Bitmap?>(initialValue = null, artworkUri) {
        value = if (artworkUri.isNullOrBlank()) null else withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(artworkUri))?.use {
                    val options = BitmapFactory.Options().apply { inSampleSize = 2 }
                    BitmapFactory.decodeStream(it, null, options)
                }
            }.getOrNull()
        }
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(rounded))
            .background(coverBrush(hue1, hue2))
    ) {
        artwork?.let { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Album artwork",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun TrackRow(
    track: Track,
    isEn: Boolean,
    isSelected: Boolean,
    isDark: Boolean,
    optics: GlassOptics,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    playing: Boolean = true
) {
    val accent = LocalAccent.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .bouncyClick(onClick)
            .liquidGlass(optics, 18.dp, isDark)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CoverArt(track.hue1, track.hue2, 46.dp, rounded = 12.dp, artworkUri = track.artworkUri)
        Column(Modifier.weight(1f)) {
            Text(
                track.title(isEn),
                color = if (isSelected) accent else LocalTx.current,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                track.artist(isEn),
                color = LocalDim.current,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (isSelected) EqualizerBars(playing = playing, color = accent)
        Text(
            Strings.formatTime(track.durationSec, isEn),
            color = LocalDim.current,
            fontSize = 12.sp
        )
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    optics: GlassOptics,
    isDark: Boolean,
    selected: Boolean = false,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 46.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .glassLift(selected)
            .bouncyClick(onClick)
            .liquidGlass(optics, size / 2, isDark, selected = selected, type = 1f, veil = 0f),
        contentAlignment = Alignment.Center
    ) {
        val tintC = if (selected) LocalAccent.current else LocalTx.current
        androidx.compose.animation.AnimatedContent(
            targetState = icon,
            transitionSpec = {
                (androidx.compose.animation.scaleIn(
                    androidx.compose.animation.core.spring(0.5f, androidx.compose.animation.core.Spring.StiffnessMedium),
                    initialScale = 0.3f
                ) + androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(140))) togetherWith
                    (androidx.compose.animation.scaleOut(
                        androidx.compose.animation.core.tween(120), targetScale = 0.3f
                    ) + androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(100)))
            },
            label = "iconSwap"
        ) { ic ->
            Icon(
                ic,
                contentDescription = contentDescription,
                tint = tintC,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun Chip(
    text: String,
    selected: Boolean,
    optics: GlassOptics,
    isDark: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(38.dp)
            .glassLift(selected)
            .bouncyClick(onClick)
            .liquidGlass(optics, 20.dp, isDark, selected = selected, type = 1f, veil = 0f)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = LocalTx.current,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = 13.sp
        )
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text,
        color = LocalTx.current,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 18.sp,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
fun PlaylistTile(
    name: String,
    hue1: Float,
    hue2: Float,
    optics: GlassOptics,
    isDark: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .height(58.dp)
            .fillMaxWidth()
            .bouncyClick(onClick)
            .liquidGlass(optics, 18.dp, isDark)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CoverArt(hue1, hue2, 42.dp, rounded = 12.dp)
        Text(
            name,
            color = LocalTx.current,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun PlaylistCard(
    name: String,
    desc: String,
    hue1: Float,
    hue2: Float,
    optics: GlassOptics,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    artworkUri: String? = null
) {
    Column(
        modifier = modifier
            .width(146.dp)
            .height(200.dp)
            .bouncyClick(onClick)
            .liquidGlass(optics, 26.dp, isDark)
            .padding(top = 16.dp, start = 10.dp, end = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        CoverArt(hue1, hue2, 118.dp, rounded = 18.dp, artworkUri = artworkUri)
        Text(
            name,
            color = LocalTx.current,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            desc,
            color = LocalDim.current,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ArtistDisc(
    name: String,
    hue: Float,
    optics: GlassOptics,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.width(112.dp)
    ) {
        Box(
            modifier = Modifier
                .size(112.dp)
                .bouncyClick(onClick)
                .liquidGlass(optics, 56.dp, isDark),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(coverBrush(hue, hue + 50f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    name.take(1),
                    color = LocalTx.current,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp
                )
            }
        }
        Text(
            name,
            color = LocalTx.current,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Press/selected lift of the HTML `.btn.sel`: translateY(-3px) scale(1.08) with a springy settle. */
@Composable
fun Modifier.glassLift(selected: Boolean): Modifier {
    val s by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = 0.5f,
            stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow
        ),
        label = "glassLift"
    )
    return this.graphicsLayer {
        val k = 1f + 0.08f * s
        scaleX = k
        scaleY = k
        translationY = -3.dp.toPx() * s
    }
}
