package com.fakers.safetalkapp.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.fakers.safetalkapp.core.ui.components.SafeTalkBottomNavBar

/**
 * Shell for the main (post-login) graph.
 *
 * This is the *only* place the bottom bar is hosted. Tab destinations render
 * their content into [content] and receive a [Modifier] that already carries
 * the Scaffold's bottom inset, so screens never build their own Scaffold just
 * to clear the bar.
 *
 * Tab selection is derived from the back stack instead of being kept in screen
 * state, which keeps the highlight correct after process death, configuration
 * changes, and back navigation. Switching tabs uses the standard
 * save-state/restore-state recipe so each tab keeps its own scroll position
 * and local UI state.
 *
 * The center "+" button is not a tab: it pushes [AppRoute.CreateJournal] on top
 * of the current tab, so back returns to wherever the user was.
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

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            SafeTalkBottomNavBar(
                selectedTabIndex = selectedTabIndex,
                onTabSelected = { index ->
                    val route = tabRoute(index) ?: return@SafeTalkBottomNavBar

                    navController.navigate(route) {
                        // Pop back to the graph start (Home) so tabs stay siblings,
                        // instead of stacking Home -> Chat -> Profile -> ...
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onCenterAddClick = {
                    navController.navigate(AppRoute.CreateJournal())
                },
            )
        },
    ) { innerPadding ->
        content(Modifier.padding(innerPadding))
    }
}

/** Index of the Home tab in [SafeTalkBottomNavBar]. */
private const val TAB_HOME = 0

/** Index of the Chat tab in [SafeTalkBottomNavBar]. */
private const val TAB_CHAT = 1

/** Index of the Notifications tab in [SafeTalkBottomNavBar]. */
private const val TAB_NOTIFICATIONS = 2

/** Index of the Profile tab in [SafeTalkBottomNavBar]. */
private const val TAB_PROFILE = 3

private fun tabRoute(index: Int): AppRoute? = when (index) {
    TAB_HOME -> AppRoute.Home
    TAB_CHAT -> AppRoute.ChatList
    TAB_NOTIFICATIONS -> AppRoute.Notifications
    TAB_PROFILE -> AppRoute.Profile
    else -> null
}
