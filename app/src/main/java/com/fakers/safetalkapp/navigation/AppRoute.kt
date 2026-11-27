package com.fakers.safetalkapp.navigation

import kotlinx.serialization.Serializable

sealed interface AppRoute {

    @Serializable
    data object Welcome : AppRoute

    @Serializable
    data object SignIn : AppRoute

    @Serializable
    data object SignUp : AppRoute

    @Serializable
    data object Home : AppRoute

    @Serializable
    data object CreateJournal : AppRoute

    @Serializable
    data object AnonymousSharing : AppRoute

    @Serializable
    data object SupportGroups : AppRoute

    @Serializable
    data object ResourceLibrary : AppRoute

    @Serializable
    data class ArticleDetail(val articleId: String) : AppRoute
}
