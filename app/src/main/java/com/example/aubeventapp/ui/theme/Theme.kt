package com.example.aubeventapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightPinkColorScheme = lightColorScheme(
    primary              = Pink500,
    onPrimary            = Color.White,
    primaryContainer     = Pink100,
    onPrimaryContainer   = TextPrimary,
    secondary            = Pink300,
    onSecondary          = TextPrimary,
    secondaryContainer   = Pink50,
    onSecondaryContainer = TextPrimary,
    background           = BgBase,
    onBackground         = TextPrimary,      // black text on bg
    surface              = BgSurface,
    onSurface            = TextPrimary,      // black text on cards/surfaces
    // ↓ drives unselected nav labels + input hint text — now near-black
    surfaceVariant       = BgSurface2,
    onSurfaceVariant     = TextSecond,       // was 0xFF2E2E2E → now 0xFF1A1A1A
    outline              = BorderLight,
    outlineVariant       = BorderMid,
    error                = RedError,
    onError              = Color.White,
    errorContainer       = Color(0xFFFFDAD6),
    onErrorContainer     = RedError
)

@Composable
fun AUBEventAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightPinkColorScheme,
        typography  = Typography,
        content     = content
    )
}