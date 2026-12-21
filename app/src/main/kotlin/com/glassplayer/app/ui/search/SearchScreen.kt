package com.glassplayer.app.ui.search

import com.glassplayer.app.ui.theme.LocalAccent
import com.glassplayer.app.ui.theme.LocalDim
import com.glassplayer.app.ui.theme.LocalRail
import com.glassplayer.app.ui.theme.LocalTx
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.glassplayer.app.ui.components.bouncyClick
import com.glassplayer.app.ui.components.staggerIn
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassplayer.app.data.AppLanguage
import com.glassplayer.app.data.GlassOptics
import com.glassplayer.app.data.SampleData
import com.glassplayer.app.data.Track
import com.glassplayer.app.ui.Strings
import com.glassplayer.app.ui.components.CoverArt
import com.glassplayer.app.ui.components.TrackRow
import com.glassplayer.app.ui.glass.coverBrush
import com.glassplayer.app.ui.glass.liquidGlass
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign

@Composable
fun SearchScreen(
    language: AppLanguage,
    isDark: Boolean,
    optics: GlassOptics,
    query: String,
    results: List<Track>,
    currentTrackId: Int?,
    isPlaying: Boolean = true,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    onTrackClick: (Track, List<Track>) -> Unit,
    onCategory: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEn = language == AppLanguage.EN

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            Strings.t(language, "search"),
            color = LocalTx.current,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 24.sp,
            modifier = Modifier.staggerIn(0)
        )

        // Search field
        Row(
            modifier = Modifier
                .staggerIn(1)
                .fillMaxWidth()
                .height(56.dp)
                .liquidGlass(optics, 22.dp, isDark)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Filled.Search, null, tint = LocalTx.current, modifier = Modifier.size(22.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = TextStyle(color = LocalTx.current, fontSize = 15.sp),
                cursorBrush = SolidColor(LocalTx.current),
                decorationBox = { inner ->
                    if (query.isEmpty()) {
                        Text(
                            Strings.t(language, "searchPh"),
                            color = LocalDim.current,
                            fontSize = 15.sp
                        )
                    }
                    inner()
                }
            )
            if (query.isNotEmpty()) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = null,
                    tint = LocalTx.current,
                    modifier = Modifier
                        .size(22.dp)
                        .clickable(onClick = onClear)
                )
            }
        }

        if (query.isEmpty()) {
            // Categories grid
            val cats = SampleData.categories
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                cats.chunked(2).forEachIndexed { ri, row ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        row.forEachIndexed { ci, cat ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .staggerIn(2 + ri * 2 + ci)
                                    .height(96.dp)
                                    .bouncyClick { onCategory(cat.id) }
                                    .liquidGlass(optics, 22.dp, isDark)
                                    .padding(18.dp)
                            ) {
                                Text(
                                    cat.name(isEn),
                                    color = LocalTx.current,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 8.dp, y = 14.dp)
                                        .size(62.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(coverBrush(cat.hue, cat.hue + 60f))
                                )
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        } else {
            if (results.isEmpty()) {
                Text(
                    Strings.t(language, "noResults"),
                    color = LocalDim.current,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    textAlign = TextAlign.Center
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    itemsIndexed(results) { i, track ->
                        TrackRow(
                            track = track,
                            isEn = isEn,
                            isSelected = track.id == currentTrackId,
                            isDark = isDark,
                            optics = optics,
                            playing = isPlaying,
                            modifier = Modifier.staggerIn(i.coerceAtMost(8), 40),
                            onClick = { onTrackClick(track, results) }
                        )
                    }
                }
            }
        }
    }
}
