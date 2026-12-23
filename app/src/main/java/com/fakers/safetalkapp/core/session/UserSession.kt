package com.fakers.safetalkapp.core.session

data class UserSession(
    val userId: String,
    val email: String,
    val displayName: String,
    val createdAt: Long,
)
