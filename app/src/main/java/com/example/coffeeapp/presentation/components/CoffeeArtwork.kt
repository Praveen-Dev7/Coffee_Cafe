package com.example.coffeeapp.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.coffeeapp.domain.model.Coffee

/**
 * Premium Coffee Artwork Composable with support for product image drawables and fallback vector graphics.
 */
@Composable
fun CoffeeArtwork(
    coffee: Coffee,
    modifier: Modifier = Modifier,
    showRoastTag: Boolean = true
) {
    val baseColor = Color(coffee.artworkColor)
    val darkGradientColor = when (coffee.category) {
        "Espresso" -> Color(0xFF3E2723)
        "Cold Brew" -> Color(0xFF1B4958)
        "Mocha" -> Color(0xFF4E342E)
        "Cappuccino" -> Color(0xFF6D4C41)
        else -> Color(0xFF5D4037)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(baseColor, darkGradientColor.copy(alpha = 0.85f))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (coffee.imageRes != null) {
            Image(
                painter = painterResource(id = coffee.imageRes),
                contentDescription = coffee.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Render stylized coffee cup with latte art using Canvas fallback
            Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val cupRadius = (size.minDimension / 2.8f).coerceAtLeast(30f)

                drawCircle(
                    color = Color.White.copy(alpha = 0.22f),
                    radius = cupRadius * 1.25f,
                    center = center
                )

                drawCircle(
                    color = Color(0xFFFFFFFF),
                    radius = cupRadius,
                    center = center
                )

                val coffeeLiquidColor = when (coffee.category) {
                    "Cold Brew" -> Color(0xFF2C1609)
                    "Espresso" -> Color(0xFF1F0D04)
                    "Mocha" -> Color(0xFF3D1F10)
                    else -> Color(0xFF4A2A18)
                }
                drawCircle(
                    color = coffeeLiquidColor,
                    radius = cupRadius * 0.88f,
                    center = center
                )

                val foamColor = Color(0xFFF7EBE1)
                when (coffee.id % 4) {
                    0 -> {
                        val heartPath = Path().apply {
                            moveTo(center.x, center.y + cupRadius * 0.35f)
                            cubicTo(
                                center.x - cupRadius * 0.7f, center.y - cupRadius * 0.1f,
                                center.x - cupRadius * 0.4f, center.y - cupRadius * 0.6f,
                                center.x, center.y - cupRadius * 0.25f
                            )
                            cubicTo(
                                center.x + cupRadius * 0.4f, center.y - cupRadius * 0.6f,
                                center.x + cupRadius * 0.7f, center.y - cupRadius * 0.1f,
                                center.x, center.y + cupRadius * 0.35f
                            )
                        }
                        drawPath(heartPath, color = foamColor.copy(alpha = 0.9f))
                    }
                    1 -> {
                        for (i in 1..4) {
                            drawCircle(
                                color = foamColor.copy(alpha = 0.85f - (i * 0.12f)),
                                radius = cupRadius * (0.6f - (i * 0.1f)),
                                center = Offset(center.x, center.y - (i * 6f))
                            )
                        }
                    }
                    2 -> {
                        drawCircle(
                            color = foamColor.copy(alpha = 0.88f),
                            radius = cupRadius * 0.55f,
                            center = center
                        )
                        drawCircle(
                            color = coffeeLiquidColor.copy(alpha = 0.9f),
                            radius = cupRadius * 0.35f,
                            center = center
                        )
                    }
                    else -> {
                        drawCircle(
                            color = foamColor.copy(alpha = 0.9f),
                            radius = cupRadius * 0.45f,
                            center = center
                        )
                    }
                }
            }
        }

        // Display Roast level badge tag on bottom left if enabled
        if (showRoastTag) {
            Text(
                text = coffee.roast,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .background(Color.White.copy(alpha = 0.92f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
