package com.fakers.safetalkapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.fakers.safetalkapp.feature.auth.LoginScreen
import com.fakers.safetalkapp.feature.auth.SignUpScreen
import com.fakers.safetalkapp.feature.auth.WelcomeScreen
import com.fakers.safetalkapp.feature.chat.ChatDetailScreen
import com.fakers.safetalkapp.feature.chat.ChatListScreen
import com.fakers.safetalkapp.feature.chat.ChatRepository
import com.fakers.safetalkapp.feature.community.CommunityPostDetailScreen
import com.fakers.safetalkapp.feature.community.CommunityPostRepository
import com.fakers.safetalkapp.feature.community.CommunityWelcomeScreen
import com.fakers.safetalkapp.feature.community.CreateCommunityPostScreen
import com.fakers.safetalkapp.feature.community.SupportGroupBrowseScreen
import com.fakers.safetalkapp.feature.home.HomeScreen
import com.fakers.safetalkapp.feature.journal.AnonymousSharingScreen
import com.fakers.safetalkapp.feature.notifications.NotificationsScreen
import com.fakers.safetalkapp.feature.profile.ProfileScreen

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoute.Welcome,
        modifier = modifier,
    ) {
        //region Auth (no bottom bar)
        composable<AppRoute.Welcome> {
            WelcomeScreen(
                onGetStartedClick = {
                    navController.navigate(AppRoute.SignUp)
                },
                onSignInClick = {
                    navController.navigate(AppRoute.SignIn)
                },
            )
        }

        composable<AppRoute.SignIn> {
            LoginScreen(
                onLoginClick = {
                    navController.navigateToMainGraph()
                },
                onCreateAccountClick = {
                    navController.navigate(AppRoute.SignUp)
                },
            )
        }

        composable<AppRoute.SignUp> {
            SignUpScreen(
                onSignUpSuccess = {
                    navController.navigateToMainGraph()
                },
                onSignInClick = {
                    navController.navigate(AppRoute.SignIn)
                },
            )
        }
        //endregion

        //region Main graph (Scaffold + bottom bar hosted by MainScaffold)
        navigation<AppRoute.Main>(
            startDestination = AppRoute.Home,
        ) {
            composable<AppRoute.Home> {
                MainScaffold(navController = navController) { contentModifier ->
                    HomeScreen(
                        modifier = contentModifier,
                        onNotificationClick = {
                            navController.navigate(AppRoute.Notifications)
                        },
                        onDashboardFeatureClick = { featureId ->
                            navController.navigateToDashboardFeature(featureId)
                        },
                    )
                }
            }

            composable<AppRoute.ChatList> {
                MainScaffold(navController = navController) { contentModifier ->
                    ChatListScreen(
                        modifier = contentModifier,
                        onThreadClick = { thread ->
                            navController.navigate(AppRoute.ChatDetail(thread.id))
                        },
                    )
                }
            }

            composable<AppRoute.Notifications> {
                MainScaffold(navController = navController) { contentModifier ->
                    NotificationsScreen(modifier = contentModifier)
                }
            }

            composable<AppRoute.Profile> {
                MainScaffold(navController = navController) { contentModifier ->
                    ProfileScreen(modifier = contentModifier)
                }
            }
        }
        //endregion

        //region Pushed destinations (full-screen, above the main graph)

        composable<AppRoute.ChatDetail> { backStackEntry ->
            val route: AppRoute.ChatDetail = backStackEntry.toRoute()
            val thread = ChatRepository.findThread(route.threadId)
            ChatDetailScreen(
                friendName = thread?.name ?: "Chat",
                statusText = if (thread?.isOnline == true) "Online now" else "Offline",
                onBackClick = {
                    navController.popBackStack()
                },
            )
        }

        composable<AppRoute.CreateJournal> { backStackEntry ->
            val route: AppRoute.CreateJournal = backStackEntry.toRoute()
            AnonymousSharingScreen(
                initialTopic = route.topic,
                onBackClick = {
                    navController.popBackStack()
                },
                onCreateJournalClick = { _, _, _ ->
                    navController.popBackStack()
                },
            )
        }

        composable<AppRoute.SupportGroupBrowse> {
            SupportGroupBrowseScreen(
                onNotificationClick = {
                    navController.navigate(AppRoute.Notifications)
                },
                onPostClick = { post ->
                    navController.navigate(AppRoute.CommunityPostDetail(post.id))
                },
            )
        }

        composable<AppRoute.CommunityWelcome> {
            CommunityWelcomeScreen(
                onStartPostingClick = {
                    navController.navigate(AppRoute.CreateCommunityPost)
                },
            )
        }

        composable<AppRoute.CreateCommunityPost> {
            CreateCommunityPostScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onPostClick = {
                    navController.popBackStack()
                },
            )
        }

        composable<AppRoute.CommunityPostDetail> { backStackEntry ->
            val route: AppRoute.CommunityPostDetail = backStackEntry.toRoute()
            val post = CommunityPostRepository.findPost(route.postId)
            if (post != null) {
                CommunityPostDetailScreen(
                    post = post,
                    onBackClick = {
                        navController.popBackStack()
                    },
                )
            } else {
                navController.popBackStack()
            }
        }

        //endregion
    }
}

/**
 * Leaves the auth flow for good: navigates into the nested main graph and
 * pops Welcome (and everything above it) so back cannot return to auth.
 */
private fun NavHostController.navigateToMainGraph() {
    navigate(AppRoute.Main) {
        popUpTo(AppRoute.Welcome) { inclusive = true }
    }
}

/**
 * Routes a Home dashboard card id to its destination.
 *
 * Ids without a destination yet ("active_listening", "resource_library")
 * intentionally do nothing: the card stays a visual placeholder until its
 * screen exists, instead of navigating to a route that has no composable.
 */
private fun NavHostController.navigateToDashboardFeature(featureId: String) {
    when (featureId) {
        "anonymous_sharing" -> navigate(AppRoute.CreateJournal())
        "support_groups" -> navigate(AppRoute.SupportGroupBrowse)
        else -> Unit
    }
}
