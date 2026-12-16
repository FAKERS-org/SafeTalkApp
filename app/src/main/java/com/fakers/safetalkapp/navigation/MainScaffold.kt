package com.fakers.safetalkapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController

@Composable
fun MainScaffold(
    navController: NavController,
    modifier: Modifier = Modifier,
    content: @Composable (Modifier) -> Unit,
) {
    // TEMP: Removed Scaffold wrapper to test if it causes outer container/black
    content(modifier)
}

