package com.fakers.safetalkapp.navigation

import kotlinx.serialization.Serializable

/**
 * Every destination in the app graph, organized by navigation graph:
 *
 * - [Splash] — entry point; checks session and routes to Auth or Main
 * - [Auth] — root graph, no bottom bar (Welcome, SignIn, SignUp)
 * - [Main] — nested graph root; owns [MainScaffold] + bottom bar
 * - [MainTab] — tab destinations inside [Main] (Home, ChatList, Notifications, Profile)
 * - [Feature] — full-screen pushed destinations outside [Main] (no bottom bar)
 */
sealed interface AppRoute {

    /** Entry point: checks session state and routes to Auth or Main. */
    @Serializable
    data object Splash : AppRoute

    //region Auth graph (root; no bottom bar)

    /** Graph route for the auth nested navigation graph. */
    @Serializable
    data object Auth : AppRoute

    @Serializable
    data object Welcome : AppRoute

    @Serializable
    data object SignIn : AppRoute

    @Serializable
    data object SignUp : AppRoute

    //endregion

    //region Main graph (nested; Scaffold + bottom bar owned by [MainScaffold])

    /** Route of the nested main graph itself. Never navigated to directly. */
    @Serializable
    data object Main : AppRoute

    sealed interface MainTab : AppRoute {

        @Serializable
        data object Home : MainTab

        @Serializable
        data object ChatList : MainTab

        @Serializable
        data object Notifications : MainTab

        @Serializable
        data object Profile : MainTab
    }

    //endregion

    //region Feature graph (full-screen pushed destinations; no bottom bar)

    sealed interface Feature : AppRoute {

        @Serializable
        data class ChatDetail(val threadId: String) : Feature

        @Serializable
        data class CreateJournal(val topic: String = "") : Feature

        @Serializable
        data object JournalHistory : Feature

        @Serializable
        data object SupportGroupBrowse : Feature

        @Serializable
        data object CreateCommunityPost : Feature

        @Serializable
        data object CommunityWelcome : Feature

        @Serializable
        data object CommunityFeed : Feature

        @Serializable
        data class CommunityPostDetail(val postId: String) : Feature

        @Serializable
        data object ResourceLibrary : Feature

        @Serializable
        data class ArticleDetail(val articleId: String) : Feature

        @Serializable
        data object ActiveListening : Feature

        @Serializable
        data object Settings : Feature

        @Serializable
        data object EditProfile : Feature

        @Serializable
        data object NewChat : Feature
    }

    //endregion
}
