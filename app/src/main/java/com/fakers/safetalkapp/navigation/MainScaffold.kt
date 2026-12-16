package com.fakers.safetalkapp.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.fakers.safetalkapp.core.ui.components.SafeTalkBottomNavBar

/**
 * Shell for the main (post-login) graph.
 *
 * Renders tab content directly without a Scaffold wrapper, and hosts the
 * bottom nav bar at the bottom. Tab destinations render their content into
 * [content] and receive a [Modifier].
 *
 * Tab selection is derived from the back stack.
 */
@Composable
fun MainScaffold(
    navController: NavController,
    modifier: Modifier = Modifier,
    content: @Composable (Modifier) -> Unit,
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val selectedTabIndex = when (backStackEntry?.destination?.route) {
        AppRoute.Home::class.qualifiedName -> TAB_HOME
        AppRoute.ChatList::class.qualifiedName -> TAB_CHAT
        AppRoute.Notifications::class.qualifiedName -> TAB_NOTIFICATIONS
        AppRoute.Profile::class.qualifiedName -> TAB_PROFILE
        else -> TAB_HOME
    }

    // Content fills the available space; bottom nav bar overlays at the bottom
    Box(modifier = modifier.fillMaxSize()) {
        // Add bottom padding so content scrolls above the nav bar, not under it
        content(modifier.padding(bottom = 108.dp))

        SafeTalkBottomNavBar(
            selectedTabIndex = selectedTabIndex,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp),
            onTabSelected = { index ->
                val route = tabRoute(index) ?: return@SafeTalkBottomNavBar

                navController.navigate(route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            onCenterAddClick = {
                navController.navigate(route = AppRoute.CreateJournal())
            },
        )
    }
}

private const val TAB_HOME = 0
private const val TAB_CHAT = 1
private const val TAB_NOTIFICATIONS = 2
private const val TAB_PROFILE = 3

private fun tabRoute(index: Int): AppRoute? = when (index) {
    TAB_HOME -> AppRoute.Home
    TAB_CHAT -> AppRoute.ChatList
    TAB_NOTIFICATIONS -> AppRoute.Notifications
    TAB_PROFILE -> AppRoute.Profile
    else -> null
}
