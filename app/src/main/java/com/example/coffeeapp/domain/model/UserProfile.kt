package com.example.coffeeapp.domain.model

/**
 * User Profile information data class.
 */
data class UserProfile(
    val name: String = "Coffee Lover",
    val email: String = "coffee.lover@example.com",
    val phone: String = "+91 98765 43210",
    val avatarUrl: String? = null
)
