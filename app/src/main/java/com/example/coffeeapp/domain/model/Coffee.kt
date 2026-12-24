package com.example.coffeeapp.domain.model

import androidx.annotation.DrawableRes

/**
 * Coffee Data Model representing single catalogue drink.
 * Supports S/M/L size price calculation and hot/iced options.
 */
data class Coffee(
    val id: Int,
    val name: String,
    val subtitle: String,
    val category: String,
    val description: String,
    val price: Double,
    val rating: Double,
    val reviewCount: Int,
    val emoji: String,
    val artworkColor: Long,
    val roast: String,
    val isHotAllowed: Boolean = true,
    val isIcedAllowed: Boolean = true,
    @DrawableRes val imageRes: Int? = null
) {
    /**
     * Size ke hisaab se pricing calculate hoti hai (S, M, L ya Small, Medium, Large).
     */
    fun priceFor(size: String): Double = when (size) {
        "S", "Small" -> (price - 20.0).coerceAtLeast(10.0)
        "L", "Large" -> price + 30.0
        else -> price
    }
}
