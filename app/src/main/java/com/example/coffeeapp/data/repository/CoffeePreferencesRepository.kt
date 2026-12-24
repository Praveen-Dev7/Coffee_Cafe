package com.example.coffeeapp.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.coffeeapp.domain.model.Address
import com.example.coffeeapp.domain.model.CartItem
import com.example.coffeeapp.domain.model.Order
import com.example.coffeeapp.domain.model.UserProfile
import org.json.JSONArray
import org.json.JSONObject

/**
 * Local SharedPreferences Data Repository for permanent data persistence.
 * Persists Favourites, Orders, Addresses, User Profile, Theme & Onboarding state across app restarts.
 */
class CoffeePreferencesRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("coffee_app_prefs", Context.MODE_PRIVATE)

    // --- FAVOURITES PERSISTENCE ---
    fun getFavoriteIds(): Set<Int> {
        val stringSet = prefs.getStringSet("favorite_ids", null) ?: return emptySet()
        return stringSet.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun saveFavoriteIds(ids: Set<Int>) {
        prefs.edit().putStringSet("favorite_ids", ids.map { it.toString() }.toSet()).apply()
    }

    // --- ORDERS PERSISTENCE ---
    fun getOrders(): List<Order>? {
        val jsonString = prefs.getString("saved_orders", null) ?: return null
        return try {
            val jsonArray = JSONArray(jsonString)
            val list = mutableListOf<Order>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val itemsArray = obj.getJSONArray("items")
                val itemsList = mutableListOf<CartItem>()
                for (j in 0 until itemsArray.length()) {
                    val itemObj = itemsArray.getJSONObject(j)
                    itemsList.add(
                        CartItem(
                            coffeeId = itemObj.getInt("coffeeId"),
                            size = itemObj.optString("size", "M"),
                            quantity = itemObj.optInt("quantity", 1),
                            temperature = itemObj.optString("temperature", "Hot")
                        )
                    )
                }

                val addressObj = obj.optJSONObject("deliveryAddress")
                val address = if (addressObj != null) parseAddress(addressObj) else null

                list.add(
                    Order(
                        id = obj.getString("id"),
                        items = itemsList,
                        subtotal = obj.getDouble("subtotal"),
                        deliveryFee = obj.getDouble("deliveryFee"),
                        total = obj.getDouble("total"),
                        paymentMethod = obj.getString("paymentMethod"),
                        deliveryAddress = address,
                        orderDate = obj.getString("orderDate"),
                        status = obj.optString("status", "Delivered"),
                        orderType = obj.optString("orderType", "Deliver")
                    )
                )
            }
            list
        } catch (e: Exception) {
            null
        }
    }

    fun saveOrders(orders: List<Order>) {
        try {
            val jsonArray = JSONArray()
            for (order in orders) {
                val obj = JSONObject().apply {
                    put("id", order.id)
                    put("subtotal", order.subtotal)
                    put("deliveryFee", order.deliveryFee)
                    put("total", order.total)
                    put("paymentMethod", order.paymentMethod)
                    put("orderDate", order.orderDate)
                    put("status", order.status)
                    put("orderType", order.orderType)

                    val itemsArray = JSONArray()
                    for (item in order.items) {
                        itemsArray.put(JSONObject().apply {
                            put("coffeeId", item.coffeeId)
                            put("size", item.size)
                            put("quantity", item.quantity)
                            put("temperature", item.temperature)
                        })
                    }
                    put("items", itemsArray)

                    order.deliveryAddress?.let { addr ->
                        put("deliveryAddress", addressToJSONObject(addr))
                    }
                }
                jsonArray.put(obj)
            }
            prefs.edit().putString("saved_orders", jsonArray.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- ADDRESSES PERSISTENCE ---
    fun getAddresses(): List<Address>? {
        val jsonString = prefs.getString("saved_addresses", null) ?: return null
        return try {
            val jsonArray = JSONArray(jsonString)
            val list = mutableListOf<Address>()
            for (i in 0 until jsonArray.length()) {
                list.add(parseAddress(jsonArray.getJSONObject(i)))
            }
            list
        } catch (e: Exception) {
            null
        }
    }

    fun saveAddresses(addresses: List<Address>) {
        try {
            val jsonArray = JSONArray()
            for (addr in addresses) {
                jsonArray.put(addressToJSONObject(addr))
            }
            prefs.edit().putString("saved_addresses", jsonArray.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- USER PROFILE PERSISTENCE ---
    fun getUserProfile(): UserProfile {
        val name = prefs.getString("profile_name", "Coffee Lover") ?: "Coffee Lover"
        val email = prefs.getString("profile_email", "coffee.lover@example.com") ?: "coffee.lover@example.com"
        val phone = prefs.getString("profile_phone", "+91 98765 43210") ?: "+91 98765 43210"
        return UserProfile(name = name, email = email, phone = phone)
    }

    fun saveUserProfile(profile: UserProfile) {
        prefs.edit()
            .putString("profile_name", profile.name)
            .putString("profile_email", profile.email)
            .putString("profile_phone", profile.phone)
            .apply()
    }

    // --- SETTINGS PERSISTENCE ---
    fun getIsDarkTheme(): Boolean = prefs.getBoolean("is_dark_theme", false)

    fun saveIsDarkTheme(isDark: Boolean) {
        prefs.edit().putBoolean("is_dark_theme", isDark).apply()
    }

    fun getPromoNotificationsEnabled(): Boolean = prefs.getBoolean("promo_notifications_enabled", true)

    fun savePromoNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("promo_notifications_enabled", enabled).apply()
    }

    fun getHasOnboarded(): Boolean = prefs.getBoolean("has_onboarded", false)

    fun saveHasOnboarded(onboarded: Boolean) {
        prefs.edit().putBoolean("has_onboarded", onboarded).apply()
    }

    fun getSelectedLocation(): String = prefs.getString("selected_location", "Bengaluru, India") ?: "Bengaluru, India"

    fun saveSelectedLocation(location: String) {
        prefs.edit().putString("selected_location", location).apply()
    }

    // Helpers
    private fun parseAddress(obj: JSONObject): Address = Address(
        id = obj.getString("id"),
        label = obj.getString("label"),
        fullName = obj.getString("fullName"),
        phone = obj.getString("phone"),
        houseNo = obj.getString("houseNo"),
        street = obj.getString("street"),
        landmark = obj.optString("landmark", ""),
        city = obj.getString("city"),
        state = obj.getString("state"),
        pinCode = obj.getString("pinCode"),
        isDefault = obj.optBoolean("isDefault", false)
    )

    private fun addressToJSONObject(addr: Address): JSONObject = JSONObject().apply {
        put("id", addr.id)
        put("label", addr.label)
        put("fullName", addr.fullName)
        put("phone", addr.phone)
        put("houseNo", addr.houseNo)
        put("street", addr.street)
        put("landmark", addr.landmark)
        put("city", addr.city)
        put("state", addr.state)
        put("pinCode", addr.pinCode)
        put("isDefault", addr.isDefault)
    }
}
