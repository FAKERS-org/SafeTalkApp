package com.fakers.safetalkapp.navigation

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.fakers.safetalkapp.core.ui.components.SafeTalkBottomNavBar

/**
 * Shell for the main (post-login) graph.
 *
 * This is the *only* place the bottom bar is hosted. Tab destinations render
 * their content into [content] edge-to-edge so each screen's top header/background
 * extends seamlessly behind the status bar and handles its own status bar inset
 * without double padding.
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
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun MainScaffold(
    navController: NavController,
    modifier: Modifier = Modifier,
    content: @Composable (Modifier) -> Unit,
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val selectedTabIndex = when (backStackEntry?.destination?.route) {
        AppRoute.MainTab.Home::class.qualifiedName -> TAB_HOME
        AppRoute.MainTab.ChatList::class.qualifiedName -> TAB_CHAT
        AppRoute.MainTab.Notifications::class.qualifiedName -> TAB_NOTIFICATIONS
        AppRoute.MainTab.Profile::class.qualifiedName -> TAB_PROFILE
        else -> TAB_HOME
    }

    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            SafeTalkBottomNavBar(
                selectedTabIndex = selectedTabIndex,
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
                    navController.navigate(route = AppRoute.Feature.CreateJournal())
                },
            )
        },
    ) { _ ->
        // Let content extend edge-to-edge under both the status bar (so top headers
        // color the status bar seamlessly) and the floating bottom nav pill.
        content(Modifier)
    }
}

private const val TAB_HOME = 0
private const val TAB_CHAT = 1
private const val TAB_NOTIFICATIONS = 2
private const val TAB_PROFILE = 3

private fun tabRoute(index: Int): AppRoute? = when (index) {
    TAB_HOME -> AppRoute.MainTab.Home
    TAB_CHAT -> AppRoute.MainTab.ChatList
    TAB_NOTIFICATIONS -> AppRoute.MainTab.Notifications
    TAB_PROFILE -> AppRoute.MainTab.Profile
    else -> null
}
