package com.fakers.safetalkapp.navigation

import kotlinx.serialization.Serializable

/**
 * Every destination in the app graph.
 *
 * Auth destinations live directly on the root graph. Everything after login
 * lives inside the nested [Main] graph, whose Scaffold owns the bottom bar:
 *
 *  - the four tab destinations ([Home] is the start destination, so back from
 *    any tab lands here and exits the graph), and
 *  - pushed destinations such as [CreateJournal], [ChatDetail], and
 *    community/support-group screens, which are declared *outside* [Main]
 *    so they render full-screen with no bottom bar.
 */
sealed interface AppRoute {

    //region Auth (root graph)

    @Serializable
    data object Welcome : AppRoute

    @Serializable
    data object SignIn : AppRoute

    @Serializable
    data object SignUp : AppRoute

    //endregion

    //region Main graph (nested; Scaffold + bottom bar owned by the shell)

    /** Route of the nested main graph itself. Never navigated to directly. */
    @Serializable
    data object Main : AppRoute

    @Serializable
    data object Home : AppRoute

    @Serializable
    data object ChatList : AppRoute

    @Serializable
    data object Notifications : AppRoute

    @Serializable
    data object Profile : AppRoute

    //endregion

    //region Pushed destinations (outside the main graph: no bottom bar)

    @Serializable
    data class ChatDetail(val threadId: String) : AppRoute

    @Serializable
    data class CreateJournal(val topic: String = "") : AppRoute

    @Serializable
    data object SupportGroupBrowse : AppRoute

    @Serializable
    data object CreateCommunityPost : AppRoute

    @Serializable
    data object CommunityWelcome : AppRoute

    @Serializable
    data class CommunityPostDetail(val postId: String) : AppRoute

    //endregion
}
