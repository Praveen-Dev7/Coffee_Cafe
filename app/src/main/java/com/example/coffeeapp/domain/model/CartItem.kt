package com.example.coffeeapp.domain.model

/**
 * Cart Item model with size, temperature and quantity.
 */
data class CartItem(
    val coffeeId: Int,
    val size: String = "M",
    val quantity: Int = 1,
    val temperature: String = "Hot"
)
