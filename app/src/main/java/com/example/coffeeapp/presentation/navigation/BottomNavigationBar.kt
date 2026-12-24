package com.example.coffeeapp.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.coffeeapp.presentation.theme.CaramelLight
import com.example.coffeeapp.presentation.theme.CaramelOrange

/**
 * Bottom Bar Destinations definition and Composable matching design layout.
 */
sealed class BottomDestination(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    data object Home : BottomDestination("home", "Home", Icons.Outlined.Home)
    data object Favorites : BottomDestination("favorites", "Favorites", Icons.Outlined.FavoriteBorder)
    data object Cart : BottomDestination("cart", "Cart", Icons.Outlined.ShoppingBag)
    data object Profile : BottomDestination("profile", "Profile", Icons.Outlined.Person)

    companion object {
        val items = listOf(Home, Favorites, Cart, Profile)
    }
}

@Composable
fun BottomNavigationBar(
    currentRoute: String?,
    onDestinationClick: (BottomDestination) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        BottomDestination.items.forEach { destination ->
            val selected = currentRoute == destination.route
            NavigationBarItem(
                selected = selected,
                onClick = { onDestinationClick(destination) },
                icon = { Icon(destination.icon, contentDescription = destination.label) },
                label = { Text(destination.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CaramelOrange,
                    selectedTextColor = CaramelOrange,
                    indicatorColor = CaramelLight,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                )
            )
        }
    }
}
