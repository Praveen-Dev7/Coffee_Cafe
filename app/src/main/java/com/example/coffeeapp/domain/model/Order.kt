package com.example.coffeeapp.domain.model

/**
 * Customer Order model for order history and confirmation.
 */
data class Order(
    val id: String,
    val items: List<CartItem>,
    val subtotal: Double,
    val deliveryFee: Double,
    val total: Double,
    val paymentMethod: String,
    val deliveryAddress: Address?,
    val orderDate: String,
    val status: String = "Delivered",
    val orderType: String = "Deliver"
)
