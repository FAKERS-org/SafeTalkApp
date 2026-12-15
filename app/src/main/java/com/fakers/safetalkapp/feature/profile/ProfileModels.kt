package com.fakers.safetalkapp.feature.profile

data class UserProfileUiState(
    val displayName: String = "enie",
    val handle: String = "@enie.exe",
    val bio: String = "Collecting little moments & cat hair.",
    val postsCount: String = "48",
    val followersCount: String = "1.2k",
    val followingCount: String = "286",
    val weeklyProfileViews: String = "248",
    val weeklyGrowthNote: String = "Profile views · +18% this week",
    val weeklyChartBars: List<Float> = listOf(0.28f, 0.36f, 0.45f, 0.52f, 0.68f, 0.82f, 1.0f),
    val completionPercent: Int = 80,
    val completionHint: String = "Add a cover photo to complete your profile.",
)

data class SavedMomentCollection(
    val id: String,
    val title: String,
    val savedCountText: String,
)