package com.glassplayer.app.ui.components

import com.glassplayer.app.ui.theme.LocalAccent
import com.glassplayer.app.ui.theme.LocalDim
import com.glassplayer.app.ui.theme.LocalRail
import com.glassplayer.app.ui.theme.LocalTx
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassplayer.app.data.AppLanguage
import com.glassplayer.app.data.GlassOptics
import com.glassplayer.app.ui.Strings
import com.glassplayer.app.ui.glass.liquidGlass

@Composable
fun BottomNav(
    currentTab: Int,
    language: AppLanguage,
    isDark: Boolean,
    optics: GlassOptics,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(
        Triple(Icons.Filled.Home, Strings.t(language, "home"), 0),
        Triple(Icons.Filled.Search, Strings.t(language, "search"), 1),
        Triple(Icons.Filled.LibraryMusic, Strings.t(language, "library"), 2)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .liquidGlass(optics, 36.dp, isDark)
            .padding(6.dp)
    ) {
        Row(Modifier.fillMaxSize()) {
            tabs.forEach { (icon, label, index) ->
                val selected = currentTab == index
                val scale by animateFloatAsState(
                    targetValue = if (selected) 1.08f else 1f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "tabScale"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationY = if (selected) -3f else 0f
                        }
                        .clickable { onTabSelected(index) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        icon,
                        contentDescription = label,
                        tint = if (selected) LocalAccent.current else LocalTx.current,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        label,
                        color = if (selected) LocalAccent.current else LocalTx.current,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Normal,
                        fontSize = 11.5.sp
                    )
                }
            }
        }
    }
}
