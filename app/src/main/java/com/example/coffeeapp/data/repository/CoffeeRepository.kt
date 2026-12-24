package com.example.coffeeapp.data.repository

import com.example.coffeeapp.R
import com.example.coffeeapp.domain.model.Address
import com.example.coffeeapp.domain.model.CartItem
import com.example.coffeeapp.domain.model.Coffee
import com.example.coffeeapp.domain.model.Order

/**
 * Coffee catalogue and demo data repository.
 * Maps exact PNG drawables (coffee_1.png, coffee_2.png, coffee_3.png, etc.) to products.
 */
class CoffeeRepository {
    fun getCoffees(): List<Coffee> = listOf(
        Coffee(
            id = 1,
            name = "Caramel Macchiato",
            subtitle = "with Caramel",
            category = "Latte",
            description = "Rich espresso blended with silky steamed milk and finished with a smooth caramel drizzle. Crafted to perfection for sweet coffee lovers.",
            price = 190.0,
            rating = 4.9,
            reviewCount = 128,
            emoji = "☕",
            artworkColor = 0xFFFFE1C4L,
            roast = "Medium roast",
            isHotAllowed = true,
            isIcedAllowed = true,
            imageRes = R.drawable.coffee_1
        ),
        Coffee(
            id = 2,
            name = "Classic Cappuccino",
            subtitle = "with Foam",
            category = "Cappuccino",
            description = "A balanced classic made with bold espresso, warm milk and a soft, thick cloud of velvety milk foam.",
            price = 160.0,
            rating = 4.8,
            reviewCount = 96,
            emoji = "🥛",
            artworkColor = 0xFFE8D5C0L,
            roast = "Medium roast",
            isHotAllowed = true,
            isIcedAllowed = false,
            imageRes = R.drawable.coffee_2
        ),
        Coffee(
            id = 3,
            name = "Espresso",
            subtitle = "Deep Blend",
            category = "Espresso",
            description = "A strong, concentrated shot of pure dark roast coffee beans with a golden cream layer on top.",
            price = 130.0,
            rating = 4.9,
            reviewCount = 210,
            emoji = "⚡",
            artworkColor = 0xFFDCC9B4L,
            roast = "Dark roast",
            isHotAllowed = true,
            isIcedAllowed = false,
            imageRes = R.drawable.coffee_3
        ),
        Coffee(
            id = 4,
            name = "Caffe Latte",
            subtitle = "with Condensed Milk",
            category = "Latte",
            description = "Smooth espresso balanced perfectly with rich steamed milk and a hint of sweet condensed milk.",
            price = 175.0,
            rating = 4.7,
            reviewCount = 114,
            emoji = "🥛",
            artworkColor = 0xFFE9DCC8L,
            roast = "Medium roast",
            isHotAllowed = true,
            isIcedAllowed = true,
            imageRes = R.drawable.coffee_4
        ),
        Coffee(
            id = 5,
            name = "Mocha",
            subtitle = "with Chocolate",
            category = "Mocha",
            description = "A comforting blend of bold espresso, premium cocoa chocolate syrup, and silky warm milk.",
            price = 205.0,
            rating = 4.8,
            reviewCount = 142,
            emoji = "🍫",
            artworkColor = 0xFFE9C9B6L,
            roast = "Dark roast",
            isHotAllowed = true,
            isIcedAllowed = true,
            imageRes = R.drawable.coffee_5
        ),
        Coffee(
            id = 6,
            name = "Cold Brew",
            subtitle = "Ice Brewed",
            category = "Cold Brew",
            description = "Signature coffee steeped slowly in cold water for 16 hours for an extra smooth, low-acid refreshing taste.",
            price = 180.0,
            rating = 4.8,
            reviewCount = 156,
            emoji = "🧊",
            artworkColor = 0xFFD8E7E4L,
            roast = "Light roast",
            isHotAllowed = false,
            isIcedAllowed = true,
            imageRes = R.drawable.coffee_6
        ),
        Coffee(
            id = 7,
            name = "Americano",
            subtitle = "with Hot Water",
            category = "Espresso",
            description = "A clean, rich coffee shot combined with hot water, opening up the full aromatics of our medium roast beans.",
            price = 140.0,
            rating = 4.6,
            reviewCount = 88,
            emoji = "☕",
            artworkColor = 0xFFD9E5F0L,
            roast = "Medium roast",
            isHotAllowed = true,
            isIcedAllowed = true,
            imageRes = R.drawable.default_bean
        ),
        Coffee(
            id = 8,
            name = "Flat White",
            subtitle = "Steamed Milk",
            category = "Latte",
            description = "Double shot espresso poured under micro-foamed milk for a velvety texture and intense coffee flavor.",
            price = 185.0,
            rating = 4.9,
            reviewCount = 99,
            emoji = "☕",
            artworkColor = 0xFFE3C6B8L,
            roast = "Medium roast",
            isHotAllowed = true,
            isIcedAllowed = false,
            imageRes = R.drawable.coffee_2
        )
    )

    fun getInitialAddresses(): List<Address> = listOf(
        Address(
            id = "addr_1",
            label = "Home",
            fullName = "Praveen Kumar",
            phone = "+91 98765 43210",
            houseNo = "Flat 402, Oakwood Towers",
            street = "Koramangala 5th Block",
            landmark = "Opposite Forum Mall",
            city = "Bengaluru",
            state = "Karnataka",
            pinCode = "560095",
            isDefault = true
        ),
        Address(
            id = "addr_2",
            label = "Work",
            fullName = "Praveen Kumar",
            phone = "+91 98765 43210",
            houseNo = "Building 3, Tech Park",
            street = "Outer Ring Road, Bellandur",
            landmark = "Near EcoSpace",
            city = "Bengaluru",
            state = "Karnataka",
            pinCode = "560103",
            isDefault = false
        )
    )

    fun getInitialOrders(): List<Order> = listOf(
        Order(
            id = "#BB-94812",
            items = listOf(
                CartItem(coffeeId = 1, size = "M", quantity = 2, temperature = "Hot"),
                CartItem(coffeeId = 2, size = "L", quantity = 1, temperature = "Hot")
            ),
            subtotal = 570.0,
            deliveryFee = 25.0,
            total = 595.0,
            paymentMethod = "Online Payment",
            deliveryAddress = getInitialAddresses().first(),
            orderDate = "24 Feb 2026, 10:30 AM",
            status = "Delivered"
        )
    )
}
