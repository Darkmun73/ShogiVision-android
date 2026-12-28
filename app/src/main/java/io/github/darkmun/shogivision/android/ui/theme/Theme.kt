package io.github.darkmun.shogivision.android.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

@Immutable
data class BoardColors(
    val squaresBorder: Color,
    val pieceBorder: Color,
    val pieceKanji: Color,
    val promotedPieceKanji: Color
)

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

private val LightBoardColors = BoardColors(
    squaresBorder = Color.Black,
    pieceBorder = Sandstone82,
    pieceKanji = Color.Black,
    promotedPieceKanji = Scarlet60
)

private val DarkBoardColors = BoardColors(
    squaresBorder = Color.White,
    pieceBorder = Sandstone82,
    pieceKanji = Color.White,
    promotedPieceKanji = Scarlet80
)

private val LocalBoardColors = staticCompositionLocalOf {
    BoardColors(
        Color.Unspecified,
        Color.Unspecified,
        Color.Unspecified,
        Color.Unspecified
    )
}

@Composable
fun ShogiVisionAndroidTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val boardColors = when {
        darkTheme -> DarkBoardColors
        else -> LightBoardColors
    }
    CompositionLocalProvider(
        LocalBoardColors provides boardColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

object ShogiVisionAndroidTheme {
    val boardColors: BoardColors
        @Composable
        @ReadOnlyComposable
        get() = LocalBoardColors.current
}