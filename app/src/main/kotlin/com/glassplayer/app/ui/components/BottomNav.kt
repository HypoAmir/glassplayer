package com.glassplayer.app.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassplayer.app.data.AppLanguage
import com.glassplayer.app.data.GlassOptics
import com.glassplayer.app.ui.Strings
import com.glassplayer.app.ui.glass.liquidGlass
import com.glassplayer.app.ui.theme.LocalTx
import kotlin.math.abs

/**
 * Bottom tab bar. A glass "lens" bubble (zoom 1.18) slides under the selected tab on a spring
 * and stretches while it moves, like the #bub element of the HTML reference.
 */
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
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .liquidGlass(optics, 36.dp, isDark, veil = 0.25f)
            .padding(6.dp)
    ) {
        val tabW = maxWidth / 3
        // position counted from the physical left edge (the Row mirrors in RTL)
        val slot = if (rtl) 2 - currentTab else currentTab
        val targetX = tabW * slot
        val x by animateDpAsState(
            targetValue = targetX,
            animationSpec = spring(dampingRatio = 0.7f, stiffness = 340f),
            label = "bubbleX"
        )
        val stretch = (abs((targetX - x).value) * 0.3f).coerceAtMost(22f).dp

        Box(
            Modifier
                .offset(x = x - stretch / 2)
                .size(width = tabW + stretch, height = maxHeight)
                .liquidGlass(optics, 30.dp, isDark, type = 1f, zoom = 1.18f, veil = 0f)
        )

        Row(Modifier.fillMaxSize()) {
            tabs.forEach { (icon, label, index) ->
                val selected = currentTab == index
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onTabSelected(index) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        icon,
                        contentDescription = label,
                        tint = LocalTx.current,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(1.dp))
                    Text(
                        label,
                        color = LocalTx.current,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Normal,
                        fontSize = 11.5.sp
                    )
                }
            }
        }
    }
}
