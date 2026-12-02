package com.fakers.safetalkapp.core.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    // Brand Action Colors
    primary = MindfulBrown80,
    onPrimary = Color.White,

    secondary = SerenityGreen50,
    onSecondary = Color.White,
    secondaryContainer = SerenityGreen10,
    onSecondaryContainer = MindfulBrown100,

    tertiary = EmpathyOrange40,
    onTertiary = Color.White,
    tertiaryContainer = EmpathyOrange10,
    onTertiaryContainer = MindfulBrown100,

    // Base Screen & Card Layers
    background = MindfulBrown10,
    onBackground = MindfulBrown100,

    surface = Color.White,
    onSurface = MindfulBrown100,
    onSurfaceVariant = MindfulBrown80,
)

@Composable
fun SafeTalkAppTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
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