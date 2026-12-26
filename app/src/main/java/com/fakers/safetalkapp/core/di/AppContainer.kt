package com.fakers.safetalkapp.core.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.fakers.safetalkapp.SafeTalkApplication
import com.fakers.safetalkapp.core.preferences.DataStorePreferencesRepository
import com.fakers.safetalkapp.core.preferences.PreferencesRepository
import com.fakers.safetalkapp.core.preferences.appPreferencesDataStore
import com.fakers.safetalkapp.core.session.DataStoreSessionRepository
import com.fakers.safetalkapp.core.session.SessionRepository
import com.fakers.safetalkapp.core.session.sessionDataStore
import com.fakers.safetalkapp.feature.chat.ChatRepository
import com.fakers.safetalkapp.feature.chat.InMemoryChatRepository
import com.fakers.safetalkapp.feature.community.CommunityPostRepository
import com.fakers.safetalkapp.feature.community.InMemoryCommunityPostRepository
import com.fakers.safetalkapp.feature.home.ArticleRepository
import com.fakers.safetalkapp.feature.home.InMemoryArticleRepository
import com.fakers.safetalkapp.feature.journal.InMemoryJournalRepository
import com.fakers.safetalkapp.feature.journal.JournalRepository
import com.fakers.safetalkapp.feature.notifications.InMemoryNotificationRepository
import com.fakers.safetalkapp.feature.notifications.NotificationRepository
import com.fakers.safetalkapp.feature.profile.InMemoryProfileRepository
import com.fakers.safetalkapp.feature.profile.ProfileRepository

/**
 * Manual dependency container holding app-scoped repository singletons.
 *
 * Swapping any mock/in-memory repository to Room or a remote API only requires
 * changing its binding in [DefaultAppContainer].
 */
interface AppContainer {
    val sessionRepository: SessionRepository
    val preferencesRepository: PreferencesRepository
    val chatRepository: ChatRepository
    val communityRepository: CommunityPostRepository
    val journalRepository: JournalRepository
    val articleRepository: ArticleRepository
    val notificationRepository: NotificationRepository
    val profileRepository: ProfileRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val appContext = context.applicationContext

    override val sessionRepository: SessionRepository by lazy {
        DataStoreSessionRepository(appContext.sessionDataStore)
    }

    override val preferencesRepository: PreferencesRepository by lazy {
        DataStorePreferencesRepository(appContext.appPreferencesDataStore)
    }

    override val chatRepository: ChatRepository by lazy {
        InMemoryChatRepository()
    }

    override val communityRepository: CommunityPostRepository by lazy {
        InMemoryCommunityPostRepository()
    }

    override val journalRepository: JournalRepository by lazy {
        InMemoryJournalRepository()
    }

    override val articleRepository: ArticleRepository by lazy {
        InMemoryArticleRepository()
    }

    override val notificationRepository: NotificationRepository by lazy {
        InMemoryNotificationRepository()
    }

    override val profileRepository: ProfileRepository by lazy {
        InMemoryProfileRepository()
    }
}

val CreationExtras.appContainer: AppContainer
    get() = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SafeTalkApplication).container
