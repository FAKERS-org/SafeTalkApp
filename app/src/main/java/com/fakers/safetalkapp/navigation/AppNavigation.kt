package com.fakers.safetalkapp.navigation

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.fakers.safetalkapp.core.session.SessionViewModel
import com.fakers.safetalkapp.feature.auth.LoginScreen
import com.fakers.safetalkapp.feature.auth.SignUpScreen
import com.fakers.safetalkapp.feature.auth.WelcomeScreen
import com.fakers.safetalkapp.feature.chat.ChatDetailScreen
import com.fakers.safetalkapp.feature.chat.ChatDetailViewModel
import com.fakers.safetalkapp.feature.chat.ChatListScreen
import com.fakers.safetalkapp.feature.chat.ChatListViewModel
import com.fakers.safetalkapp.feature.chat.NewChatScreen
import com.fakers.safetalkapp.feature.chat.NewChatViewModel
import com.fakers.safetalkapp.feature.community.CommunityPostDetailScreen
import com.fakers.safetalkapp.feature.community.CommunityPostDetailViewModel
import com.fakers.safetalkapp.feature.community.CommunityScreen
import com.fakers.safetalkapp.feature.community.CommunityViewModel
import com.fakers.safetalkapp.feature.community.CommunityWelcomeScreen
import com.fakers.safetalkapp.feature.community.CreateCommunityPostScreen
import com.fakers.safetalkapp.feature.community.CreateCommunityPostViewModel
import com.fakers.safetalkapp.feature.community.SupportGroupBrowseScreen
import com.fakers.safetalkapp.feature.community.SupportGroupBrowseViewModel
import com.fakers.safetalkapp.feature.home.ActiveListeningScreen
import com.fakers.safetalkapp.feature.home.ArticleDetailScreen
import com.fakers.safetalkapp.feature.home.ArticleDetailViewModel
import com.fakers.safetalkapp.feature.home.HomeScreen
import com.fakers.safetalkapp.feature.home.HomeViewModel
import com.fakers.safetalkapp.feature.home.ResourceLibraryScreen
import com.fakers.safetalkapp.feature.home.ResourceLibraryViewModel
import com.fakers.safetalkapp.feature.journal.AnonymousSharingScreen
import com.fakers.safetalkapp.feature.journal.AnonymousSharingViewModel
import com.fakers.safetalkapp.feature.journal.JournalHistoryScreen
import com.fakers.safetalkapp.feature.journal.JournalHistoryViewModel
import com.fakers.safetalkapp.feature.notifications.NotificationsScreen
import com.fakers.safetalkapp.feature.notifications.NotificationsViewModel
import com.fakers.safetalkapp.feature.profile.EditProfileScreen
import com.fakers.safetalkapp.feature.profile.EditProfileViewModel
import com.fakers.safetalkapp.feature.profile.ProfileScreen
import com.fakers.safetalkapp.feature.profile.ProfileViewModel
import com.fakers.safetalkapp.feature.profile.SettingsScreen
import com.fakers.safetalkapp.feature.profile.SettingsViewModel
import com.fakers.safetalkapp.feature.splash.SplashScreen
import kotlin.reflect.KClass

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    sessionViewModel: SessionViewModel = viewModel(factory = SessionViewModel.Factory),
) {
    val navController = rememberNavController()

    val sessionState by sessionViewModel.uiState.collectAsStateWithLifecycle()
    val authFormState by sessionViewModel.formState.collectAsStateWithLifecycle()

    LaunchedEffect(sessionState) {
        when (sessionState) {
            SessionViewModel.UiState.Loading -> Unit
            SessionViewModel.UiState.SignedOut -> {
                if (!navController.isInGraph(AppRoute.Auth::class)) {
                    navController.resetTo(AppRoute.Auth)
                }
            }
            is SessionViewModel.UiState.SignedIn -> {
                if (!navController.isInGraph(AppRoute.Main::class)) {
                    navController.resetTo(AppRoute.Main)
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = AppRoute.Splash,
        modifier = modifier,
    ) {
        //region Splash — entry point, checks session and routes to Auth or Main
        composable<AppRoute.Splash> {
            SplashScreen()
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
                    isLoading = authFormState.isLoading,
                    errorMessage = authFormState.errorMessage,
                    onLoginClick = { identifier, password ->
                        sessionViewModel.signIn(identifier, password)
                    },
                    onDismissError = {
                        sessionViewModel.dismissError()
                    },
                    onCreateAccountClick = {
                        sessionViewModel.dismissError()
                        navController.navigate(AppRoute.SignUp)
                    },
                )
            }

            composable<AppRoute.SignUp> {
                SignUpScreen(
                    isLoading = authFormState.isLoading,
                    serverErrorMessage = authFormState.errorMessage,
                    onSignUpClick = { email, password ->
                        sessionViewModel.signUp(email, password)
                    },
                    onDismissError = {
                        sessionViewModel.dismissError()
                    },
                    onSignInClick = {
                        sessionViewModel.dismissError()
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
                val homeViewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
                val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()

                MainScaffold(navController = navController) { contentModifier ->
                    HomeScreen(
                        uiState = uiState,
                        onSearchQueryChange = homeViewModel::onSearchQueryChange,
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
                val chatListViewModel: ChatListViewModel = viewModel(factory = ChatListViewModel.Factory)
                val uiState by chatListViewModel.uiState.collectAsStateWithLifecycle()

                MainScaffold(navController = navController) { contentModifier ->
                    ChatListScreen(
                        uiState = uiState,
                        onSearchQueryChange = chatListViewModel::onSearchQueryChange,
                        modifier = contentModifier,
                        onNewMessageClick = {
                            navController.navigate(AppRoute.Feature.NewChat)
                        },
                        onRequestsClick = {
                            navController.navigate(AppRoute.MainTab.Notifications)
                        },
                        onActiveFriendClick = { friend ->
                            if (!friend.name.equals("You", ignoreCase = true)) {
                                navController.navigate(AppRoute.Feature.ChatDetail(friend.id))
                            }
                        },
                        onThreadClick = { thread ->
                            navController.navigate(AppRoute.Feature.ChatDetail(thread.id))
                        },
                    )
                }
            }

            composable<AppRoute.MainTab.Notifications> {
                val notificationsViewModel: NotificationsViewModel = viewModel(
                    factory = NotificationsViewModel.Factory,
                )
                val uiState by notificationsViewModel.uiState.collectAsStateWithLifecycle()

                MainScaffold(navController = navController) { contentModifier ->
                    NotificationsScreen(
                        uiState = uiState,
                        onFilterSelected = notificationsViewModel::onFilterSelected,
                        onMarkAllAsRead = notificationsViewModel::onMarkAllAsRead,
                        onFollowToggle = notificationsViewModel::onFollowToggle,
                        onSettingsClick = {
                            navController.navigate(AppRoute.Feature.Settings)
                        },
                        onNotificationClick = { item ->
                            notificationsViewModel.onNotificationClick(item.id)
                        },
                        modifier = contentModifier,
                    )
                }
            }

            composable<AppRoute.MainTab.Profile> {
                val profileViewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
                val uiState by profileViewModel.uiState.collectAsStateWithLifecycle()

                MainScaffold(navController = navController) { contentModifier ->
                    ProfileScreen(
                        uiState = uiState.profile,
                        savedCollections = uiState.savedCollections,
                        modifier = contentModifier,
                        onSettingsClick = {
                            navController.navigate(AppRoute.Feature.Settings)
                        },
                        onEditProfileClick = {
                            navController.navigate(AppRoute.Feature.EditProfile)
                        },
                        onViewAllMomentsClick = {
                            navController.navigate(AppRoute.Feature.ResourceLibrary)
                        },
                        onMomentClick = {
                            navController.navigate(AppRoute.Feature.ResourceLibrary)
                        },
                        onJournalsClick = {
                            navController.navigate(AppRoute.Feature.JournalHistory)
                        },
                        onSavedActivityClick = {
                            navController.navigate(AppRoute.Feature.ResourceLibrary)
                        },
                        onPrivacySafetyClick = {
                            navController.navigate(AppRoute.Feature.Settings)
                        },
                        onLogoutClick = {
                            sessionViewModel.signOut()
                        },
                    )
                }
            }
        }
        //endregion

        //region Feature graph (full-screen, pushed on top; no bottom bar)
        composable<AppRoute.Feature.ChatDetail> { backStackEntry ->
            val route: AppRoute.Feature.ChatDetail = backStackEntry.toRoute()
            val detailViewModel: ChatDetailViewModel = viewModel(
                factory = ChatDetailViewModel.factory(route.threadId),
            )
            val uiState by detailViewModel.uiState.collectAsStateWithLifecycle()

            ChatDetailScreen(
                uiState = uiState,
                onDraftChange = detailViewModel::onDraftChange,
                onSendClick = detailViewModel::sendMessage,
                onBackClick = {
                    navController.popBackStack()
                },
            )
        }

        composable<AppRoute.Feature.CreateJournal> { backStackEntry ->
            val route: AppRoute.Feature.CreateJournal = backStackEntry.toRoute()
            val journalViewModel: AnonymousSharingViewModel = viewModel(
                factory = AnonymousSharingViewModel.factory(route.topic),
            )
            val uiState by journalViewModel.uiState.collectAsStateWithLifecycle()

            AnonymousSharingScreen(
                uiState = uiState,
                onTopicChange = journalViewModel::onTopicChange,
                onEmotionSelect = journalViewModel::onEmotionSelect,
                onContentChange = journalViewModel::onContentChange,
                onBackClick = {
                    navController.popBackStack()
                },
                onCreateJournalClick = {
                    journalViewModel.submitJournal {
                        navController.navigate(AppRoute.Feature.JournalHistory) {
                            popUpTo<AppRoute.Feature.CreateJournal> { inclusive = true }
                        }
                    }
                },
                onViewHistoryClick = {
                    navController.navigate(AppRoute.Feature.JournalHistory)
                },
            )
        }

        composable<AppRoute.Feature.JournalHistory> {
            val historyViewModel: JournalHistoryViewModel = viewModel(
                factory = JournalHistoryViewModel.Factory,
            )
            val uiState by historyViewModel.uiState.collectAsStateWithLifecycle()

            JournalHistoryScreen(
                uiState = uiState,
                onBackClick = {
                    navController.popBackStack()
                },
                onNewJournalClick = {
                    navController.navigate(AppRoute.Feature.CreateJournal())
                },
                onDeleteEntry = historyViewModel::onDeleteEntry,
            )
        }

        composable<AppRoute.Feature.SupportGroupBrowse> {
            val browseViewModel: SupportGroupBrowseViewModel = viewModel(
                factory = SupportGroupBrowseViewModel.Factory,
            )
            val uiState by browseViewModel.uiState.collectAsStateWithLifecycle()

            SupportGroupBrowseScreen(
                uiState = uiState,
                onCategorySelected = browseViewModel::onCategorySelected,
                onBackClick = {
                    navController.popBackStack()
                },
                onNotificationClick = {
                    navController.navigate(AppRoute.MainTab.Notifications)
                },
                onCommunityFeedClick = {
                    navController.navigate(AppRoute.Feature.CommunityWelcome)
                },
                onNewPostClick = {
                    navController.navigate(AppRoute.Feature.CreateCommunityPost)
                },
                onLikeToggle = browseViewModel::onLikeToggle,
                onPostClick = { post ->
                    navController.navigate(AppRoute.Feature.CommunityPostDetail(post.id))
                },
            )
        }

        composable<AppRoute.Feature.CommunityWelcome> {
            CommunityWelcomeScreen(
                onStartPostingClick = {
                    navController.navigate(AppRoute.Feature.CommunityFeed) {
                        popUpTo<AppRoute.Feature.CommunityWelcome> { inclusive = true }
                    }
                },
            )
        }

        composable<AppRoute.Feature.CommunityFeed> {
            val context = LocalContext.current
            val communityViewModel: CommunityViewModel = viewModel(factory = CommunityViewModel.Factory)
            val uiState by communityViewModel.uiState.collectAsStateWithLifecycle()

            CommunityScreen(
                uiState = uiState,
                onBackClick = {
                    navController.popBackStack()
                },
                onNewPostClick = {
                    navController.navigate(AppRoute.Feature.CreateCommunityPost)
                },
                onPostClick = { post ->
                    navController.navigate(AppRoute.Feature.CommunityPostDetail(post.id))
                },
                onLikeToggle = communityViewModel::onLikeToggle,
                onBookmarkToggle = communityViewModel::onBookmarkToggle,
                onCommentClick = { post ->
                    navController.navigate(AppRoute.Feature.CommunityPostDetail(post.id))
                },
                onShareClick = { post ->
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "${post.authorName} on SafeTalk: ${post.caption}")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share post"))
                },
            )
        }

        composable<AppRoute.Feature.CreateCommunityPost> {
            val createPostViewModel: CreateCommunityPostViewModel = viewModel(
                factory = CreateCommunityPostViewModel.Factory,
            )
            val uiState by createPostViewModel.uiState.collectAsStateWithLifecycle()

            CreateCommunityPostScreen(
                uiState = uiState,
                onBodyChange = createPostViewModel::onBodyChange,
                onAttachmentSelected = createPostViewModel::onAttachmentSelected,
                onBackClick = {
                    navController.popBackStack()
                },
                onSaveDraftClick = {
                    createPostViewModel.saveDraft {
                        navController.popBackStack()
                    }
                },
                onPostClick = {
                    createPostViewModel.publishPost {
                        navController.popBackStack()
                    }
                },
            )
        }

        composable<AppRoute.Feature.CommunityPostDetail> { backStackEntry ->
            val route: AppRoute.Feature.CommunityPostDetail = backStackEntry.toRoute()
            val detailViewModel: CommunityPostDetailViewModel = viewModel(
                factory = CommunityPostDetailViewModel.factory(route.postId),
            )
            val uiState by detailViewModel.uiState.collectAsStateWithLifecycle()

            when (val state = uiState) {
                CommunityPostDetailViewModel.UiState.Loading -> Unit
                CommunityPostDetailViewModel.UiState.NotFound -> {
                    LaunchedEffect(route.postId) {
                        navController.popBackStack()
                    }
                }
                is CommunityPostDetailViewModel.UiState.Loaded -> {
                    CommunityPostDetailScreen(
                        post = state.post,
                        comments = state.comments,
                        commentDraft = state.commentDraft,
                        onCommentDraftChange = detailViewModel::onCommentDraftChange,
                        onSendComment = detailViewModel::onSendComment,
                        onLikeToggle = detailViewModel::onLikeToggle,
                        onBackClick = {
                            navController.popBackStack()
                        },
                    )
                }
            }
        }

        composable<AppRoute.Feature.ResourceLibrary> {
            val libraryViewModel: ResourceLibraryViewModel = viewModel(
                factory = ResourceLibraryViewModel.Factory,
            )
            val uiState by libraryViewModel.uiState.collectAsStateWithLifecycle()

            ResourceLibraryScreen(
                uiState = uiState,
                onSearchQueryChange = libraryViewModel::onSearchQueryChange,
                onCategorySelected = libraryViewModel::onCategorySelected,
                onBookmarkToggle = libraryViewModel::onBookmarkToggle,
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
            val detailViewModel: ArticleDetailViewModel = viewModel(
                factory = ArticleDetailViewModel.factory(route.articleId),
            )
            val uiState by detailViewModel.uiState.collectAsStateWithLifecycle()

            ArticleDetailScreen(
                uiState = uiState,
                onToggleLike = detailViewModel::onToggleLike,
                onToggleBookmark = detailViewModel::onToggleBookmark,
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
            val settingsViewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)
            val uiState by settingsViewModel.uiState.collectAsStateWithLifecycle()

            SettingsScreen(
                uiState = uiState,
                onNotificationsToggle = settingsViewModel::onNotificationsToggle,
                onDarkModeToggle = settingsViewModel::onDarkModeToggle,
                onAnonymousByDefaultToggle = settingsViewModel::onAnonymousByDefaultToggle,
                onBackClick = {
                    navController.popBackStack()
                },
                onEditProfileClick = {
                    navController.navigate(AppRoute.Feature.EditProfile)
                },
                onLogoutClick = {
                    sessionViewModel.signOut()
                },
            )
        }

        composable<AppRoute.Feature.EditProfile> {
            val editProfileViewModel: EditProfileViewModel = viewModel(
                factory = EditProfileViewModel.Factory,
            )
            val uiState by editProfileViewModel.uiState.collectAsStateWithLifecycle()

            EditProfileScreen(
                uiState = uiState,
                onNicknameChange = editProfileViewModel::onNicknameChange,
                onBioChange = editProfileViewModel::onBioChange,
                onBackClick = {
                    navController.popBackStack()
                },
                onSaveClick = {
                    editProfileViewModel.saveProfile {
                        navController.popBackStack()
                    }
                },
            )
        }

        composable<AppRoute.Feature.NewChat> {
            val newChatViewModel: NewChatViewModel = viewModel(factory = NewChatViewModel.Factory)
            val uiState by newChatViewModel.uiState.collectAsStateWithLifecycle()

            NewChatScreen(
                uiState = uiState,
                onSearchQueryChange = newChatViewModel::onSearchQueryChange,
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
 * Resets back stack and navigates to the given route.
 */
private fun NavHostController.resetTo(route: AppRoute) {
    navigate(route) {
        popUpTo(AppRoute.Splash) { inclusive = true }
        launchSingleTop = true
    }
}

/**
 * Checks if current destination hierarchy is inside a graph route.
 */
private fun NavHostController.isInGraph(graphRoute: KClass<out AppRoute>): Boolean =
    currentDestination?.hierarchy?.any { it.hasRoute(graphRoute) } == true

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
