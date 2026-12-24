package com.example.coffeeapp.presentation.features.favourites

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coffeeapp.domain.model.Coffee
import com.example.coffeeapp.presentation.components.CoffeeCard
import com.example.coffeeapp.presentation.theme.CaramelOrange

/**
 * Favourites Screen matching tutorial design specs.
 */
@Composable
fun FavoritesScreen(
    coffees: List<Coffee>,
    favoriteIds: Set<Int>,
    onFavoriteClick: (Int) -> Unit,
    onCoffeeClick: (Coffee) -> Unit,
    onAddToCartClick: (Coffee) -> Unit,
    onExploreMenuClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Text(
            text = "Favourites",
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        if (coffees.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "☕",
                    fontSize = 64.sp
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Nothing saved yet",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Tap the heart on any coffee to keep your favorite drinks saved here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
                    fontSize = 14.sp
                )

                Button(
                    onClick = onExploreMenuClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CaramelOrange),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        text = "Explore Menu",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(coffees, key = { it.id }) { coffee ->
                    CoffeeCard(
                        coffee = coffee,
                        isFavorite = coffee.id in favoriteIds,
                        onCoffeeClick = { onCoffeeClick(coffee) },
                        onFavoriteClick = { onFavoriteClick(coffee.id) },
                        onAddToCartClick = { onAddToCartClick(coffee) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
