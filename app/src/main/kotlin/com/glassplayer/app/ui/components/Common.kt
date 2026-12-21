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

@Composable
fun CoverArt(
    hue1: Float,
    hue2: Float,
    size: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
    rounded: androidx.compose.ui.unit.Dp = 12.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(rounded))
            .background(coverBrush(hue1, hue2))
    )
}

@Composable
fun TrackRow(
    track: Track,
    isEn: Boolean,
    isSelected: Boolean,
    isDark: Boolean,
    optics: GlassOptics,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalAccent.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlass(optics, 18.dp, isDark)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CoverArt(track.hue1, track.hue2, 46.dp, rounded = 12.dp)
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
            .liquidGlass(optics, size / 2, isDark, selected = selected, type = 1f, veil = 0f)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = if (selected) LocalAccent.current else LocalTx.current,
            modifier = Modifier.size(22.dp)
        )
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
            .liquidGlass(optics, 20.dp, isDark, selected = selected, type = 1f, veil = 0f)
            .clickable(onClick = onClick)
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
            .liquidGlass(optics, 18.dp, isDark)
            .clickable(onClick = onClick)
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
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(146.dp)
            .height(200.dp)
            .liquidGlass(optics, 26.dp, isDark)
            .clickable(onClick = onClick)
            .padding(top = 16.dp, start = 10.dp, end = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        CoverArt(hue1, hue2, 118.dp, rounded = 18.dp)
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
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.width(112.dp)
    ) {
        Box(
            modifier = Modifier
                .size(112.dp)
                .liquidGlass(optics, 56.dp, isDark)
                .clickable(onClick = onClick),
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
