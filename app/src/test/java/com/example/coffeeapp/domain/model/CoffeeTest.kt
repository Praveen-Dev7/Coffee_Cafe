package com.example.coffeeapp.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class CoffeeTest {
    @Test
    fun priceForSizeUsesExpectedAdjustments() {
        val coffee = Coffee(
            id = 1,
            name = "Test Coffee",
            subtitle = "Test",
            category = "Latte",
            description = "Test item",
            price = 190.0,
            rating = 4.5,
            reviewCount = 10,
            emoji = "☕",
            artworkColor = 0xFFFFE1C4L,
            roast = "Medium"
        )

        assertEquals(170.0, coffee.priceFor("Small"), 0.0)
        assertEquals(190.0, coffee.priceFor("Medium"), 0.0)
        assertEquals(220.0, coffee.priceFor("Large"), 0.0)
    }
}
