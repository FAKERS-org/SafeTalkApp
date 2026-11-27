package com.fakers.safetalkapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.fakers.safetalkapp.core.ui.theme.SafeTalkAppTheme
import com.fakers.safetalkapp.navigation.SafeTalkNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SafeTalkAppTheme { SafeTalkApp() }
        }
    }
}

@Composable
fun SafeTalkApp() {
    val navController = rememberNavController()
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        SafeTalkNavHost(
            navController = navController,
            modifier = Modifier.padding(paddingValues = innerPadding)
        )
    }
}

@Preview
@Composable
fun SafeTalkAppPreview() {
    SafeTalkAppTheme {
        SafeTalkApp()
    }
}