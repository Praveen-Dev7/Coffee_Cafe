package com.example.coffeeapp.domain.model

/**
 * Coffee Shop Notification model.
 */
data class CoffeeNotification(
    val id: String,
    val title: String,
    val message: String,
    val time: String,
    val isPromotional: Boolean = false,
    val isRead: Boolean = false
)
