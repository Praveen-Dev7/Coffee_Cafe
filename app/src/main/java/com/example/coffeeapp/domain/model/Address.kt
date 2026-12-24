package com.example.coffeeapp.domain.model

/**
 * Customer delivery address model.
 */
data class Address(
    val id: String,
    val label: String, // Home / Work / Other
    val fullName: String,
    val phone: String,
    val houseNo: String,
    val street: String,
    val landmark: String = "",
    val city: String,
    val state: String,
    val pinCode: String,
    val isDefault: Boolean = false
) {
    val formattedAddress: String
        get() = "$houseNo, $street${if (landmark.isNotBlank()) ", Near $landmark" else ""}, $city, $state - $pinCode"
}
