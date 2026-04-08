package dev.mobile.tpsae.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = AccentGreen,
    secondary = BgCard,
    tertiary = StarYellow,
    background = BgDeep,
    surface = BgCard,
    onPrimary = Color.Black,
    onSecondary = TextPrimary,
    onTertiary = Color.Black,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    outline = Border,
    surfaceVariant = BgInput,
    onSurfaceVariant = TextMuted
)

// private val LightColorScheme = DarkColorScheme

@Composable
fun LetterBoxTheme(
    // darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme // else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
