package com.example.coffeeapp.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.coffeeapp.domain.model.Address
import com.example.coffeeapp.domain.model.CartItem
import com.example.coffeeapp.domain.model.Coffee
import com.example.coffeeapp.domain.model.CoffeeNotification
import com.example.coffeeapp.domain.model.Order
import com.example.coffeeapp.domain.model.UserProfile
import com.example.coffeeapp.data.repository.CoffeePreferencesRepository
import com.example.coffeeapp.data.repository.CoffeeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Screen ko required saara UI state ek jagah store aur update hota hai.
 * Persistent data (Favourites, Orders, Profile, Addresses, Theme) local disk se automatically load & save hota hai.
 */
data class CoffeeUiState(
    val coffees: List<Coffee> = emptyList(),
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val favoriteIds: Set<Int> = emptySet(),
    val cartItems: List<CartItem> = emptyList(),
    val userProfile: UserProfile = UserProfile(),
    val addresses: List<Address> = emptyList(),
    val selectedAddressId: String = "",
    val orders: List<Order> = emptyList(),
    val orderType: String = "Deliver",
    val paymentMethod: String = "Online Payment (Demo)",
    val selectedLocation: String = "Bengaluru, India",
    val isDarkTheme: Boolean = false,
    val promoNotificationsEnabled: Boolean = true,
    val hasOnboarded: Boolean = false,
    val filterSort: String = "Popularity",
    val filterMinRating: Double = 0.0,
    val notifications: List<CoffeeNotification> = listOf(
        CoffeeNotification("1", "20% OFF Special Offer", "Get 20% OFF on all Lattes and Macchiatos today! Code: BREW20", "2 hours ago", isPromotional = true),
        CoffeeNotification("2", "Order Delivered", "Your order #BB-94812 has been delivered. Enjoy your fresh brew!", "Yesterday", isPromotional = false),
        CoffeeNotification("3", "Buy 1 Get 1 FREE", "Buy any Medium Cappuccino and get another drink FREE!", "2 days ago", isPromotional = true)
    )
) {
    val filteredCoffees: List<Coffee>
        get() {
            val list = coffees.filter { coffee ->
                val categoryMatches = selectedCategory == "All" || coffee.category.equals(selectedCategory, ignoreCase = true)
                val queryMatches = coffee.name.contains(searchQuery, ignoreCase = true) ||
                        coffee.subtitle.contains(searchQuery, ignoreCase = true) ||
                        coffee.category.contains(searchQuery, ignoreCase = true)
                val ratingMatches = coffee.rating >= filterMinRating
                categoryMatches && queryMatches && ratingMatches
            }

            return when (filterSort) {
                "Price: Low to High" -> list.sortedBy { it.price }
                "Price: High to Low" -> list.sortedByDescending { it.price }
                "Highest Rated" -> list.sortedByDescending { it.rating }
                else -> list
            }
        }

    val favoriteCoffees: List<Coffee>
        get() = coffees.filter { it.id in favoriteIds }

    val activeNotifications: List<CoffeeNotification>
        get() = if (promoNotificationsEnabled) notifications else notifications.filterNot { it.isPromotional }

    val selectedAddress: Address?
        get() = addresses.firstOrNull { it.id == selectedAddressId } ?: addresses.firstOrNull()
}

class CoffeeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CoffeeRepository()
    private val prefsRepository = CoffeePreferencesRepository(application)

    private val savedAddresses = prefsRepository.getAddresses() ?: repository.getInitialAddresses()
    private val savedOrders = prefsRepository.getOrders() ?: repository.getInitialOrders()

    private val _uiState = MutableStateFlow(
        CoffeeUiState(
            coffees = repository.getCoffees(),
            favoriteIds = prefsRepository.getFavoriteIds(),
            addresses = savedAddresses,
            selectedAddressId = savedAddresses.firstOrNull()?.id ?: "",
            orders = savedOrders,
            userProfile = prefsRepository.getUserProfile(),
            isDarkTheme = prefsRepository.getIsDarkTheme(),
            promoNotificationsEnabled = prefsRepository.getPromoNotificationsEnabled(),
            hasOnboarded = prefsRepository.getHasOnboarded(),
            selectedLocation = prefsRepository.getSelectedLocation()
        )
    )
    val uiState = _uiState.asStateFlow()

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setLocation(location: String) {
        prefsRepository.saveSelectedLocation(location)
        _uiState.update { it.copy(selectedLocation = location) }
    }

    fun setOnboardingComplete() {
        prefsRepository.saveHasOnboarded(true)
        _uiState.update { it.copy(hasOnboarded = true) }
    }

    fun applyFilters(category: String, sort: String, minRating: Double) {
        _uiState.update {
            it.copy(
                selectedCategory = category,
                filterSort = sort,
                filterMinRating = minRating
            )
        }
    }

    fun resetFilters() {
        _uiState.update {
            it.copy(
                selectedCategory = "All",
                filterSort = "Popularity",
                filterMinRating = 0.0,
                searchQuery = ""
            )
        }
    }

    fun toggleFavorite(coffeeId: Int) {
        _uiState.update { state ->
            val updated = state.favoriteIds.toMutableSet()
            if (coffeeId in updated) updated.remove(coffeeId) else updated.add(coffeeId)
            prefsRepository.saveFavoriteIds(updated)
            state.copy(favoriteIds = updated)
        }
    }

    fun addToCart(coffeeId: Int, size: String = "M", quantity: Int = 1, temperature: String = "Hot") {
        if (quantity < 1) return
        _uiState.update { state ->
            val existing = state.cartItems.firstOrNull {
                it.coffeeId == coffeeId && it.size == size && it.temperature == temperature
            }
            val updated = if (existing == null) {
                state.cartItems + CartItem(coffeeId, size, quantity, temperature)
            } else {
                state.cartItems.map {
                    if (it.coffeeId == coffeeId && it.size == size && it.temperature == temperature) {
                        it.copy(quantity = it.quantity + quantity)
                    } else it
                }
            }
            state.copy(cartItems = updated)
        }
    }

    fun changeCartQuantity(coffeeId: Int, size: String, change: Int) {
        _uiState.update { state ->
            val updated = state.cartItems.mapNotNull { item ->
                if (item.coffeeId != coffeeId || item.size != size) {
                    item
                } else {
                    val nextQuantity = item.quantity + change
                    if (nextQuantity > 0) item.copy(quantity = nextQuantity) else null
                }
            }
            state.copy(cartItems = updated)
        }
    }

    fun removeCartItem(coffeeId: Int, size: String) {
        _uiState.update { state ->
            state.copy(
                cartItems = state.cartItems.filterNot {
                    it.coffeeId == coffeeId && it.size == size
                }
            )
        }
    }

    fun clearCart() {
        _uiState.update { it.copy(cartItems = emptyList()) }
    }

    fun placeOrder(order: Order) {
        _uiState.update { state ->
            val updatedOrders = listOf(order) + state.orders
            prefsRepository.saveOrders(updatedOrders)
            state.copy(
                orders = updatedOrders,
                cartItems = emptyList()
            )
        }
    }

    fun setOrderType(type: String) {
        _uiState.update { it.copy(orderType = type) }
    }

    fun setPaymentMethod(method: String) {
        _uiState.update { it.copy(paymentMethod = method) }
    }

    fun updateProfile(name: String, email: String, phone: String) {
        _uiState.update { state ->
            val newProfile = state.userProfile.copy(name = name, email = email, phone = phone)
            prefsRepository.saveUserProfile(newProfile)
            state.copy(userProfile = newProfile)
        }
    }

    fun addAddress(address: Address) {
        _uiState.update { state ->
            val updatedAddresses = state.addresses + address
            prefsRepository.saveAddresses(updatedAddresses)
            state.copy(
                addresses = updatedAddresses,
                selectedAddressId = address.id
            )
        }
    }

    fun deleteAddress(addressId: String) {
        _uiState.update { state ->
            val updated = state.addresses.filterNot { it.id == addressId }
            val nextSelected = if (state.selectedAddressId == addressId) updated.firstOrNull()?.id ?: "" else state.selectedAddressId
            prefsRepository.saveAddresses(updated)
            state.copy(addresses = updated, selectedAddressId = nextSelected)
        }
    }

    fun selectAddress(addressId: String) {
        _uiState.update { it.copy(selectedAddressId = addressId) }
    }

    fun setDarkTheme(enabled: Boolean) {
        prefsRepository.saveIsDarkTheme(enabled)
        _uiState.update { it.copy(isDarkTheme = enabled) }
    }

    fun setPromoNotifications(enabled: Boolean) {
        prefsRepository.savePromoNotificationsEnabled(enabled)
        _uiState.update { it.copy(promoNotificationsEnabled = enabled) }
    }
}
