package com.fakers.safetalkapp

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fakers.safetalkapp.core.preferences.AppPreferences
import com.fakers.safetalkapp.core.ui.theme.SafeTalkAppTheme
import com.fakers.safetalkapp.navigation.AppNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applySystemBarStyle(darkTheme = false)
        setContent {
            val preferences by (application as SafeTalkApplication)
                .container
                .preferencesRepository
                .preferences
                .collectAsStateWithLifecycle(initialValue = AppPreferences())

            LaunchedEffect(preferences.darkModeEnabled) {
                applySystemBarStyle(darkTheme = preferences.darkModeEnabled)
            }

            SafeTalkAppTheme(darkTheme = preferences.darkModeEnabled) {
                AppNavigation()
            }
        }
    }

    private fun applySystemBarStyle(darkTheme: Boolean) {
        val barStyle = if (darkTheme) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT,
            )
        }
        enableEdgeToEdge(
            statusBarStyle = barStyle,
            navigationBarStyle = barStyle,
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
    }
}

@Preview
@Composable
fun SafeTalkAppPreview() {
    SafeTalkAppTheme {
        AppNavigation()
    }
}