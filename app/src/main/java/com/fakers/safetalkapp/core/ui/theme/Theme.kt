package com.fakers.safetalkapp.core.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFEBE2DC),
    onPrimary = Color(0xFF261D18),
    secondary = Color(0xFFADC27B),
    onSecondary = Color(0xFF1F2712),
    secondaryContainer = Color(0xFF2B3322),
    onSecondaryContainer = Color(0xFFE2EDD0),
    tertiary = Color(0xFFFF9B6E),
    onTertiary = Color(0xFF381709),
    tertiaryContainer = Color(0xFF3C261D),
    onTertiaryContainer = Color(0xFFFFE1D2),
    background = Color(0xFF181412),
    onBackground = Color(0xFFF2ECE8),
    surface = Color(0xFF241E1B),
    onSurface = Color(0xFFF2ECE8),
    onSurfaceVariant = Color(0xFFC0B3AB),
)

private val LightColorScheme = lightColorScheme(
    primary = MindfulBrown100,
    onPrimary = Color.White,
    secondary = SerenityGreen50,
    onSecondary = Color.White,
    secondaryContainer = SerenityGreen10,
    onSecondaryContainer = MindfulBrown100,
    tertiary = EmpathyOrange40,
    onTertiary = Color.White,
    tertiaryContainer = EmpathyOrange10,
    onTertiaryContainer = MindfulBrown100,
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
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(
        LocalSemanticColors provides semanticColors,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}

// Accessor object so any screen can call
object SafeTalkAppTheme {
    val semanticColors: SafeTalkSemanticColors
        @Composable
        get() = LocalSemanticColors.current
}