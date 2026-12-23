package com.fakers.safetalkapp.feature.profile

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Single source of truth for profile metadata, bio, stats, and saved collections.
 * Identity fields (displayName, email) remain owned by SessionRepository.
 */
interface ProfileRepository {
    val profileDetails: Flow<UserProfileUiState>
    val savedCollections: Flow<List<SavedMomentCollection>>

    suspend fun updateBio(bio: String)
}

class InMemoryProfileRepository : ProfileRepository {

    private val _profileDetails = MutableStateFlow(UserProfileUiState())
    private val _savedCollections = MutableStateFlow(seedSavedCollections())

    override val profileDetails: Flow<UserProfileUiState> = _profileDetails.asStateFlow()
    override val savedCollections: Flow<List<SavedMomentCollection>> = _savedCollections.asStateFlow()

    override suspend fun updateBio(bio: String) {
        val trimmed = bio.trim()
        _profileDetails.update { it.copy(bio = trimmed) }
    }

    companion object {
        fun seedSavedCollections(): List<SavedMomentCollection> = listOf(
            SavedMomentCollection(
                id = "1",
                title = "Daily serotonin",
                savedCountText = "12 saved",
            ),
            SavedMomentCollection(
                id = "2",
                title = "Cat club",
                savedCountText = "8 saved",
            ),
        )
    }
}
