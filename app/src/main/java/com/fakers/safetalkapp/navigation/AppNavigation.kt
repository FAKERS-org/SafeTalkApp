package com.fakers.safetalkapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.fakers.safetalkapp.feature.chat.NewChatScreen
import com.fakers.safetalkapp.feature.community.CommunityPostDetailScreen
import com.fakers.safetalkapp.feature.community.CommunityPostRepository
import com.fakers.safetalkapp.feature.community.CommunityScreen
import com.fakers.safetalkapp.feature.community.CommunityWelcomeScreen
import com.fakers.safetalkapp.feature.community.CreateCommunityPostScreen
import com.fakers.safetalkapp.feature.community.SupportGroupBrowseScreen
import com.fakers.safetalkapp.feature.home.ActiveListeningScreen
import com.fakers.safetalkapp.feature.home.ArticleDetailScreen
import com.fakers.safetalkapp.feature.home.HomeScreen
import com.fakers.safetalkapp.feature.home.ResourceLibraryScreen
import com.fakers.safetalkapp.feature.journal.AnonymousSharingScreen
import com.fakers.safetalkapp.feature.notifications.NotificationsScreen
import com.fakers.safetalkapp.feature.profile.EditProfileScreen
import com.fakers.safetalkapp.feature.profile.ProfileScreen
import com.fakers.safetalkapp.feature.profile.SettingsScreen

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()

    // Session state placeholder — replace with real auth state (e.g., DataStore / Hilt)
    var isSignedIn by remember { mutableStateOf(false) }

    NavHost(
        navController = navController,
        startDestination = AppRoute.Splash,
        modifier = modifier,
    ) {
        //region Splash — entry point, checks session and routes to Auth or Main
        composable<AppRoute.Splash> {
            LaunchedEffect(Unit) {
                if (isSignedIn) {
                    navController.navigate(AppRoute.Main) {
                        popUpTo(AppRoute.Splash) { inclusive = true }
                    }
                } else {
                    navController.navigate(AppRoute.Welcome) {
                        popUpTo(AppRoute.Splash) { inclusive = true }
                    }
                }
            }

        }
        //endregion

        //region Auth graph (root; no bottom bar)
        navigation<AppRoute.Auth>(
            startDestination = AppRoute.Welcome,
        ) {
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
        }
        //endregion

        //region Main graph (nested; Scaffold + bottom bar hosted by MainScaffold)
        navigation<AppRoute.Main>(
            startDestination = AppRoute.MainTab.Home,
        ) {
            composable<AppRoute.MainTab.Home> {
                MainScaffold(navController = navController) { contentModifier ->
                    HomeScreen(
                        modifier = contentModifier,
                        onNotificationClick = {
                            navController.navigate(AppRoute.MainTab.Notifications)
                        },
                        onDashboardFeatureClick = { featureId ->
                            navController.navigateToDashboardFeature(featureId)
                        },
                        onSeeAllArticlesClick = {
                            navController.navigate(AppRoute.Feature.ResourceLibrary)
                        },
                        onArticleClick = { articleId ->
                            navController.navigate(AppRoute.Feature.ArticleDetail(articleId))
                        },
                    )
                }
            }

            composable<AppRoute.MainTab.ChatList> {
                MainScaffold(navController = navController) { contentModifier ->
                    ChatListScreen(
                        modifier = contentModifier,
                        onNewMessageClick = {
                            navController.navigate(AppRoute.Feature.NewChat)
                        },
                        onThreadClick = { thread ->
                            navController.navigate(AppRoute.Feature.ChatDetail(thread.id))
                        },
                    )
                }
            }

            composable<AppRoute.MainTab.Notifications> {
                MainScaffold(navController = navController) { contentModifier ->
                    NotificationsScreen(modifier = contentModifier)
                }
            }

            composable<AppRoute.MainTab.Profile> {
                MainScaffold(navController = navController) { contentModifier ->
                    ProfileScreen(
                        modifier = contentModifier,
                        onSettingsClick = {
                            navController.navigate(AppRoute.Feature.Settings)
                        },
                        onEditProfileClick = {
                            navController.navigate(AppRoute.Feature.EditProfile)
                        },
                        onLogoutClick = {
                            navController.handleLogout()
                        },
                    )
                }
            }
        }
        //endregion

        //region Feature graph (full-screen, pushed on top; no bottom bar)
        composable<AppRoute.Feature.ChatDetail> { backStackEntry ->
            val route: AppRoute.Feature.ChatDetail = backStackEntry.toRoute()
            val thread = ChatRepository.findThread(route.threadId)
            ChatDetailScreen(
                friendName = thread?.name ?: "Chat",
                statusText = if (thread?.isOnline == true) "Online now" else "Offline",
                onBackClick = {
                    navController.popBackStack()
                },
            )
        }

        composable<AppRoute.Feature.CreateJournal> { backStackEntry ->
            val route: AppRoute.Feature.CreateJournal = backStackEntry.toRoute()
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

        composable<AppRoute.Feature.SupportGroupBrowse> {
            SupportGroupBrowseScreen(
                onNotificationClick = {
                    navController.navigate(AppRoute.MainTab.Notifications)
                },
                onPostClick = { post ->
                    navController.navigate(AppRoute.Feature.CommunityPostDetail(post.id))
                },
            )
        }

        composable<AppRoute.Feature.CommunityWelcome> {
            CommunityWelcomeScreen(
                onStartPostingClick = {
                    navController.navigate(AppRoute.Feature.CommunityFeed)
                },
            )
        }

        composable<AppRoute.Feature.CommunityFeed> {
            CommunityScreen(
                onCommentClick = { post ->
                    navController.navigate(AppRoute.Feature.CommunityPostDetail(post.id))
                },
            )
        }

        composable<AppRoute.Feature.CreateCommunityPost> {
            CreateCommunityPostScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onPostClick = {
                    navController.popBackStack()
                },
            )
        }

        composable<AppRoute.Feature.CommunityPostDetail> { backStackEntry ->
            val route: AppRoute.Feature.CommunityPostDetail = backStackEntry.toRoute()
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

        composable<AppRoute.Feature.ResourceLibrary> {
            ResourceLibraryScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onArticleClick = { articleId ->
                    navController.navigate(AppRoute.Feature.ArticleDetail(articleId))
                },
            )
        }

        composable<AppRoute.Feature.ArticleDetail> { backStackEntry ->
            val route: AppRoute.Feature.ArticleDetail = backStackEntry.toRoute()
            ArticleDetailScreen(
                articleId = route.articleId,
                onBackClick = {
                    navController.popBackStack()
                },
            )
        }

        composable<AppRoute.Feature.ActiveListening> {
            ActiveListeningScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onStartSessionClick = {
                    navController.navigate(AppRoute.MainTab.ChatList)
                },
            )
        }

        composable<AppRoute.Feature.Settings> {
            SettingsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onEditProfileClick = {
                    navController.navigate(AppRoute.Feature.EditProfile)
                },
                onLogoutClick = {
                    navController.handleLogout()
                },
            )
        }

        composable<AppRoute.Feature.EditProfile> {
            EditProfileScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onSaveClick = { _, _ ->
                    navController.popBackStack()
                },
            )
        }

        composable<AppRoute.Feature.NewChat> {
            NewChatScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onPeerSelectClick = { threadId ->
                    navController.navigate(AppRoute.Feature.ChatDetail(threadId)) {
                        popUpTo(AppRoute.Feature.NewChat) { inclusive = true }
                    }
                },
            )
        }
        //endregion
    }
}

/**
 * Leaves the auth flow for good: navigates into the nested main graph and
 * pops Splash and everything above it so back cannot return to auth/splash.
 */
private fun NavHostController.navigateToMainGraph() {
    navigate(AppRoute.Main) {
        popUpTo(AppRoute.Splash) { inclusive = true }
    }
}

/**
 * Routes a Home dashboard card id to its destination.
 */
private fun NavHostController.navigateToDashboardFeature(featureId: String) {
    when (featureId) {
        "anonymous_sharing" -> navigate(AppRoute.Feature.CreateJournal())
        "support_groups" -> navigate(AppRoute.Feature.SupportGroupBrowse)
        "active_listening" -> navigate(AppRoute.Feature.ActiveListening)
        "resource_library" -> navigate(AppRoute.Feature.ResourceLibrary)
        else -> Unit
    }
}

/**
 * Signs the user out: clears the back stack and returns to the Splash screen,
 * which will re-evaluate session state and route to Auth if not signed in.
 */
private fun NavHostController.handleLogout() {
    navigate(AppRoute.Splash) {
        popUpTo(AppRoute.Splash) { inclusive = true }
    }
}
