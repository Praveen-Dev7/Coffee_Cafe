package com.example.coffeeapp.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.coffeeapp.domain.model.Address
import com.example.coffeeapp.domain.model.Coffee
import com.example.coffeeapp.domain.model.Order
import com.example.coffeeapp.data.repository.CoffeeRepository
import com.example.coffeeapp.presentation.components.FilterBottomSheet
import com.example.coffeeapp.presentation.components.LocationBottomSheet
import com.example.coffeeapp.presentation.features.profile.AboutScreen
import com.example.coffeeapp.presentation.features.profile.AddressScreen
import com.example.coffeeapp.presentation.features.cart.CartScreen
import com.example.coffeeapp.presentation.features.detail.CoffeeDetailScreen
import com.example.coffeeapp.presentation.features.profile.EditProfileScreen
import com.example.coffeeapp.presentation.features.favourites.FavoritesScreen
import com.example.coffeeapp.presentation.features.profile.HelpSupportScreen
import com.example.coffeeapp.presentation.features.home.HomeScreen
import com.example.coffeeapp.presentation.features.notifications.NotificationsScreen
import com.example.coffeeapp.presentation.features.order.OrderHistoryScreen
import com.example.coffeeapp.presentation.features.profile.ProfileScreen
import com.example.coffeeapp.presentation.features.splash.SplashScreen
import com.example.coffeeapp.presentation.theme.CoffeeTheme
import com.example.coffeeapp.presentation.viewmodel.CoffeeUiState

/**
 * Main CoffeeApp Navigation Host connecting all screens and sharing application state.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoffeeApp(
    uiState: CoffeeUiState,
    onCategorySelected: (String) -> Unit,
    onSearchChanged: (String) -> Unit,
    onLocationSelected: (String) -> Unit,
    onOnboardingComplete: () -> Unit,
    onApplyFilters: (String, String, Double) -> Unit,
    onResetFilters: () -> Unit,
    onFavoriteClicked: (Int) -> Unit,
    onAddToCart: (Int, String, Int, String) -> Unit,
    onCartQuantityChanged: (Int, String, Int) -> Unit,
    onRemoveCartItem: (Int, String) -> Unit,
    onPlaceOrder: (Order) -> Unit,
    onOrderTypeChanged: (String) -> Unit,
    onPaymentMethodChanged: (String) -> Unit,
    onUpdateProfile: (String, String, String) -> Unit,
    onAddAddress: (Address) -> Unit,
    onDeleteAddress: (String) -> Unit,
    onSelectAddress: (String) -> Unit,
    onThemeChanged: (Boolean) -> Unit,
    onPromoNotificationsChanged: (Boolean) -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = BottomDestination.items.any { it.route == currentRoute }

    var showLocationSheet by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }
    val locationSheetState = rememberModalBottomSheetState()
    val filterSheetState = rememberModalBottomSheetState()

    val startDestination = if (uiState.hasOnboarded) BottomDestination.Home.route else "splash"

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavigationBar(currentRoute = currentRoute) { destination ->
                    navController.navigate(destination.route) {
                        popUpTo(BottomDestination.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Splash / Welcome Screen
            composable("splash") {
                SplashScreen(
                    onGetStartedClick = {
                        onOnboardingComplete()
                        navController.navigate(BottomDestination.Home.route) {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                )
            }

            // Home Screen
            composable(BottomDestination.Home.route) {
                HomeScreen(
                    state = uiState,
                    onCategorySelected = onCategorySelected,
                    onSearchChanged = onSearchChanged,
                    onFavoriteClick = onFavoriteClicked,
                    onAddToCartClick = { coffee -> onAddToCart(coffee.id, "M", 1, "Hot") },
                    onCoffeeClick = { coffee -> navController.navigate("detail/${coffee.id}") },
                    onLocationClick = { showLocationSheet = true },
                    onNotificationClick = { navController.navigate("notifications") },
                    onFilterClick = { showFilterSheet = true }
                )
            }

            // Favorites Screen
            composable(BottomDestination.Favorites.route) {
                FavoritesScreen(
                    coffees = uiState.favoriteCoffees,
                    favoriteIds = uiState.favoriteIds,
                    onFavoriteClick = onFavoriteClicked,
                    onCoffeeClick = { coffee -> navController.navigate("detail/${coffee.id}") },
                    onAddToCartClick = { coffee -> onAddToCart(coffee.id, "M", 1, "Hot") },
                    onExploreMenuClick = {
                        navController.navigate(BottomDestination.Home.route) {
                            popUpTo(BottomDestination.Home.route)
                            launchSingleTop = true
                        }
                    }
                )
            }

            // Order / Cart Screen
            composable(BottomDestination.Cart.route) {
                CartScreen(
                    cartItems = uiState.cartItems,
                    coffees = uiState.coffees,
                    selectedAddress = uiState.selectedAddress,
                    orderType = uiState.orderType,
                    paymentMethod = uiState.paymentMethod,
                    onOrderTypeChanged = onOrderTypeChanged,
                    onPaymentMethodChanged = onPaymentMethodChanged,
                    onQuantityChange = onCartQuantityChanged,
                    onRemoveItem = onRemoveCartItem,
                    onEditAddressClick = { navController.navigate("address") },
                    onPlaceOrder = onPlaceOrder,
                    onViewOrderHistoryClick = { navController.navigate("order_history") }
                )
            }

            // Profile & Settings Screen
            composable(BottomDestination.Profile.route) {
                ProfileScreen(
                    userProfile = uiState.userProfile,
                    defaultAddress = uiState.selectedAddress,
                    ordersCount = uiState.orders.size,
                    isDarkTheme = uiState.isDarkTheme,
                    promoNotificationsEnabled = uiState.promoNotificationsEnabled,
                    onThemeChanged = onThemeChanged,
                    onPromoNotificationsChanged = onPromoNotificationsChanged,
                    onEditProfileClick = { navController.navigate("edit_profile") },
                    onManageAddressesClick = { navController.navigate("address") },
                    onViewOrdersClick = { navController.navigate("order_history") },
                    onAboutClick = { navController.navigate("about") },
                    onHelpSupportClick = { navController.navigate("help_support") }
                )
            }

            // Coffee Details Screen
            composable(
                route = "detail/{coffeeId}",
                arguments = listOf(navArgument("coffeeId") { type = NavType.IntType })
            ) { entry ->
                val coffeeId = entry.arguments?.getInt("coffeeId")
                val coffee: Coffee? = uiState.coffees.firstOrNull { it.id == coffeeId }
                if (coffee != null) {
                    CoffeeDetailScreen(
                        coffee = coffee,
                        isFavorite = coffee.id in uiState.favoriteIds,
                        onBack = { navController.popBackStack() },
                        onFavoriteClick = { onFavoriteClicked(coffee.id) },
                        onAddToCart = { size, quantity, temperature ->
                            onAddToCart(coffee.id, size, quantity, temperature)
                            navController.navigate(BottomDestination.Cart.route) {
                                popUpTo(BottomDestination.Home.route)
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }

            // Notifications Screen
            composable("notifications") {
                NotificationsScreen(
                    notifications = uiState.activeNotifications,
                    onBack = { navController.popBackStack() }
                )
            }

            // Delivery Address Management Screen
            composable("address") {
                AddressScreen(
                    addresses = uiState.addresses,
                    selectedAddressId = uiState.selectedAddressId,
                    onBack = { navController.popBackStack() },
                    onSelectAddress = onSelectAddress,
                    onAddAddress = onAddAddress,
                    onDeleteAddress = onDeleteAddress
                )
            }

            // My Order History Screen
            composable("order_history") {
                OrderHistoryScreen(
                    orders = uiState.orders,
                    coffees = uiState.coffees,
                    onBack = { navController.popBackStack() }
                )
            }

            // Edit Profile Screen
            composable("edit_profile") {
                EditProfileScreen(
                    userProfile = uiState.userProfile,
                    onBack = { navController.popBackStack() },
                    onSaveProfile = onUpdateProfile
                )
            }

            // About Screen
            composable("about") {
                AboutScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            // Help & Support Screen
            composable("help_support") {
                HelpSupportScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }

    // Location Bottom Sheet Dialog
    if (showLocationSheet) {
        LocationBottomSheet(
            sheetState = locationSheetState,
            selectedLocation = uiState.selectedLocation,
            onLocationSelected = onLocationSelected,
            onDismiss = { showLocationSheet = false }
        )
    }

    // Filter Bottom Sheet Dialog
    if (showFilterSheet) {
        FilterBottomSheet(
            sheetState = filterSheetState,
            currentCategory = uiState.selectedCategory,
            currentSort = uiState.filterSort,
            currentMinRating = uiState.filterMinRating,
            onApplyFilters = onApplyFilters,
            onResetFilters = onResetFilters,
            onDismiss = { showFilterSheet = false }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CoffeeAppPreview() {
    val sampleCoffees = CoffeeRepository().getCoffees()
    CoffeeTheme {
        CoffeeApp(
            uiState = CoffeeUiState(coffees = sampleCoffees),
            onCategorySelected = {},
            onSearchChanged = {},
            onLocationSelected = {},
            onOnboardingComplete = {},
            onApplyFilters = { _, _, _ -> },
            onResetFilters = {},
            onFavoriteClicked = {},
            onAddToCart = { _, _, _, _ -> },
            onCartQuantityChanged = { _, _, _ -> },
            onRemoveCartItem = { _, _ -> },
            onPlaceOrder = {},
            onOrderTypeChanged = {},
            onPaymentMethodChanged = {},
            onUpdateProfile = { _, _, _ -> },
            onAddAddress = {},
            onDeleteAddress = {},
            onSelectAddress = {},
            onThemeChanged = {},
            onPromoNotificationsChanged = {}
        )
    }
}
