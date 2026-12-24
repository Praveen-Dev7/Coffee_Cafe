package com.example.coffeeapp.presentation.components

import java.text.NumberFormat
import java.util.Locale

/** INR currency ko ek hi format mein dikhane ke liye reusable helper. */
fun formatPrice(amount: Double): String =
    NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(amount)
