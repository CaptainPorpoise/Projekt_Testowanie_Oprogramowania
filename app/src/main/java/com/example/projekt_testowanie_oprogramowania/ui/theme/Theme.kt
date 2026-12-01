package com.example.projekt_testowanie_oprogramowania.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF285445),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCECE2),
    onPrimaryContainer = Color(0xFF203D33),
    secondaryContainer = Color(0xFFDCECE2),
    onSecondaryContainer = Color(0xFF203D33),
    background = Color(0xFFF8F7F1),
    onBackground = Color(0xFF202C25),
    surface = Color(0xFFFFFEF8),
    onSurface = Color(0xFF202C25),
    surfaceVariant = Color(0xFFE9EDE5),
    onSurfaceVariant = Color(0xFF4F5C53),
    outline = Color(0xFF778479),
    outlineVariant = Color(0xFFDDE4DB),
    error = Color(0xFF9B3D36),
    errorContainer = Color(0xFFF5E3DC),
    onErrorContainer = Color(0xFF78342D),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFAADCBE),
    onPrimary = Color(0xFF15382A),
    primaryContainer = Color(0xFF2C493B),
    onPrimaryContainer = Color(0xFFDBF0E3),
    secondaryContainer = Color(0xFF31493E),
    onSecondaryContainer = Color(0xFFDDEEE2),
    background = Color(0xFF171E19),
    onBackground = Color(0xFFE7EDE5),
    surface = Color(0xFF212B24),
    onSurface = Color(0xFFE7EDE5),
    surfaceVariant = Color(0xFF323E34),
    onSurfaceVariant = Color(0xFFBCCABE),
    outline = Color(0xFF8A9B8D),
    outlineVariant = Color(0xFF455248),
    error = Color(0xFFFFB4A9),
    errorContainer = Color(0xFF59322D),
    onErrorContainer = Color(0xFFFBD6CE),
)

@Composable
fun Projekt_Testowanie_OprogramowaniaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content,
    )
}
