package com.glassplayer.app.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

/** Mirrors the CSS variables --tx, --dim, --ac, --rail of the HTML reference (dark / light). */
val LocalTx = compositionLocalOf { Color.White }
val LocalDim = compositionLocalOf { Color.White.copy(alpha = 0.72f) }
val LocalAccent = compositionLocalOf { Color(0xFF4FF08D) }
val LocalRail = compositionLocalOf { Color.White.copy(alpha = 0.25f) }

val TxDark = Color.White
val TxLight = Color(0xFF12142A)
val DimDark = Color.White.copy(alpha = 0.72f)
val DimLight = Color(0xFF12142A).copy(alpha = 0.62f)
val AccentDark = Color(0xFF4FF08D)
val AccentLight = Color(0xFF0B9B4B)
val RailDark = Color.White.copy(alpha = 0.25f)
val RailLight = Color(0xFF14183C).copy(alpha = 0.18f)
