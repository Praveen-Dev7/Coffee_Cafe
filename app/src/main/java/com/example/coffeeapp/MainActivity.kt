package com.example.coffeeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coffeeapp.presentation.navigation.CoffeeApp
import com.example.coffeeapp.presentation.theme.CoffeeTheme
import com.example.coffeeapp.presentation.viewmodel.CoffeeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            // Shared ViewModel managing all coffee ordering state & actions.
            val coffeeViewModel: CoffeeViewModel = viewModel()
            val uiState by coffeeViewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = uiState.isDarkTheme

            // Seamless system bar styling for light & dark themes
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    },
                    navigationBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    }
                )
                onDispose {}
            }

            CoffeeTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CoffeeApp(
                        uiState = uiState,
                        onCategorySelected = coffeeViewModel::selectCategory,
                        onSearchChanged = coffeeViewModel::updateSearch,
                        onLocationSelected = coffeeViewModel::setLocation,
                        onOnboardingComplete = coffeeViewModel::setOnboardingComplete,
                        onApplyFilters = coffeeViewModel::applyFilters,
                        onResetFilters = coffeeViewModel::resetFilters,
                        onFavoriteClicked = coffeeViewModel::toggleFavorite,
                        onAddToCart = coffeeViewModel::addToCart,
                        onCartQuantityChanged = coffeeViewModel::changeCartQuantity,
                        onRemoveCartItem = coffeeViewModel::removeCartItem,
                        onPlaceOrder = coffeeViewModel::placeOrder,
                        onOrderTypeChanged = coffeeViewModel::setOrderType,
                        onPaymentMethodChanged = coffeeViewModel::setPaymentMethod,
                        onUpdateProfile = coffeeViewModel::updateProfile,
                        onAddAddress = coffeeViewModel::addAddress,
                        onDeleteAddress = coffeeViewModel::deleteAddress,
                        onSelectAddress = coffeeViewModel::selectAddress,
                        onThemeChanged = coffeeViewModel::setDarkTheme,
                        onPromoNotificationsChanged = coffeeViewModel::setPromoNotifications
                    )
                }
            }
        }
    }
}
