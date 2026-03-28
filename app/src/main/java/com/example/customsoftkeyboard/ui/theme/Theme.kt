package com.example.customsoftkeyboard.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

@Composable
fun CustomSoftKeyboardTheme(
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

private val HexadecimalBoardDarkColorScheme = darkColorScheme(
    primary = FrenchRoast,
    onPrimary = WhisperWhite,
    secondary = AutumnLeaf,
    onSecondary = WhisperWhite,
    outline = WhisperWhite
)

private val HexadecimalBoardLightColorScheme = lightColorScheme(
    primary = Lichen,
    onPrimary = BrightWhite,
    secondary = BrightWhite,
    onSecondary = Shiitake,
    outline = BrightWhite
)

@Composable
fun HexadecimalBoardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {//todo maybe add dynamic colors

    val colorScheme = when {
        darkTheme -> HexadecimalBoardDarkColorScheme
        else -> HexadecimalBoardLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}