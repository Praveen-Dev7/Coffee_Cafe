package com.example.coffeeapp.presentation.features.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coffeeapp.domain.model.Address
import com.example.coffeeapp.domain.model.CartItem
import com.example.coffeeapp.domain.model.Coffee
import com.example.coffeeapp.domain.model.Order
import com.example.coffeeapp.presentation.components.CoffeeArtwork
import com.example.coffeeapp.presentation.components.EmptyState
import com.example.coffeeapp.presentation.components.QuantitySelector
import com.example.coffeeapp.presentation.components.formatPrice
import com.example.coffeeapp.presentation.theme.CaramelLight
import com.example.coffeeapp.presentation.theme.CaramelOrange
import com.example.coffeeapp.presentation.theme.StatusGreen

/**
 * Order / Cart Screen matching the tutorial reference screenshots.
 * Supports Deliver/Pick Up toggle, address management, payment selector and demo checkout.
 */
@Composable
fun CartScreen(
    cartItems: List<CartItem>,
    coffees: List<Coffee>,
    selectedAddress: Address?,
    orderType: String,
    paymentMethod: String,
    onOrderTypeChanged: (String) -> Unit,
    onPaymentMethodChanged: (String) -> Unit,
    onQuantityChange: (Int, String, Int) -> Unit,
    onRemoveItem: (Int, String) -> Unit,
    onEditAddressClick: () -> Unit,
    onPlaceOrder: (Order) -> Unit,
    onViewOrderHistoryClick: () -> Unit = {}
) {
    var confirmedOrder by remember { mutableStateOf<Order?>(null) }
    var showPaymentMenu by remember { mutableStateOf(false) }

    val subtotal = cartItems.sumOf { item ->
        val coffee = coffees.firstOrNull { it.id == item.coffeeId }
        (coffee?.priceFor(item.size) ?: 0.0) * item.quantity
    }

    val deliveryFee = if (cartItems.isEmpty() || orderType == "Pick Up") 0.0 else 25.0
    val total = subtotal + deliveryFee

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp)
    ) {
        // Header
        Text(
            text = "Order",
            modifier = Modifier.padding(top = 20.dp, bottom = 12.dp),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        if (cartItems.isEmpty()) {
            EmptyState(
                title = "Your cart is empty",
                message = "Pick a coffee from Home and it will appear here in your order."
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Deliver / Pick Up Segmented Switch
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(4.dp)
                    ) {
                        listOf("Deliver", "Pick Up").forEach { type ->
                            val isSelected = orderType == type
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) CaramelOrange else Color.Transparent)
                                    .clickable { onOrderTypeChanged(type) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = type,
                                    color = if (isSelected) Color.White else Color.Gray,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }

                // Delivery Address Section (if Deliver type selected)
                if (orderType == "Deliver") {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.LocationOn,
                                            contentDescription = "Address",
                                            tint = CaramelOrange,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Delivery Address",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = onEditAddressClick,
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = "Edit",
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("Change", fontSize = 12.sp)
                                    }
                                }

                                Text(
                                    text = selectedAddress?.fullName ?: "Select Address",
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(top = 6.dp),
                                    fontSize = 14.sp
                                )

                                Text(
                                    text = selectedAddress?.formattedAddress ?: "No address selected. Tap Change to add.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 2.dp),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Cart Line Items
                items(cartItems, key = { "${it.coffeeId}_${it.size}_${it.temperature}" }) { item ->
                    val coffee = coffees.firstOrNull { it.id == item.coffeeId }
                    if (coffee != null) {
                        CartLine(
                            coffee = coffee,
                            item = item,
                            onQuantityChange = { change -> onQuantityChange(item.coffeeId, item.size, change) },
                            onRemove = { onRemoveItem(item.coffeeId, item.size) }
                        )
                    }
                }

                // Payment Summary Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Payment Summary",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            SummaryRow("Price Subtotal", formatPrice(subtotal))
                            SummaryRow("Delivery Fee", if (orderType == "Pick Up") "FREE" else formatPrice(deliveryFee))
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color.LightGray.copy(alpha = 0.4f))
                            SummaryRow("Total Payment", formatPrice(total), emphasize = true)
                        }
                    }
                }

                // Payment Method Dropdown Selector
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Payment Method",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CaramelLight)
                                    .clickable { showPaymentMenu = !showPaymentMenu }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (paymentMethod.contains("Online")) Icons.Outlined.CreditCard else Icons.Outlined.Payments,
                                        contentDescription = null,
                                        tint = CaramelOrange,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = paymentMethod,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                }
                                Text("Select", color = CaramelOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            if (showPaymentMenu) {
                                Column(
                                    modifier = Modifier.padding(top = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("Online Payment (Demo)", "Cash on Delivery").forEach { method ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    onPaymentMethodChanged(method)
                                                    showPaymentMenu = false
                                                }
                                                .padding(horizontal = 8.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = method,
                                                fontSize = 13.sp,
                                                color = if (paymentMethod == method) CaramelOrange else MaterialTheme.colorScheme.onSurface,
                                                fontWeight = if (paymentMethod == method) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Place Order Action Button
                item {
                    Button(
                        onClick = {
                            val orderId = "#BB-${(10000..99999).random()}"
                            val newOrder = Order(
                                id = orderId,
                                items = cartItems,
                                subtotal = subtotal,
                                deliveryFee = deliveryFee,
                                total = total,
                                paymentMethod = paymentMethod,
                                deliveryAddress = selectedAddress,
                                orderDate = "Just now",
                                status = "Order Placed",
                                orderType = orderType
                            )
                            onPlaceOrder(newOrder)
                            confirmedOrder = newOrder
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CaramelOrange)
                    ) {
                        Text(
                            text = "Place Order",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // Order Success Confirmation Dialog
    confirmedOrder?.let { order ->
        AlertDialog(
            onDismissRequest = { confirmedOrder = null },
            icon = {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Success",
                    tint = StatusGreen,
                    modifier = Modifier.size(54.dp)
                )
            },
            title = {
                Text(
                    text = "Order Placed Successfully!",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Order ID: ${order.id}", fontWeight = FontWeight.Bold, color = CaramelOrange)
                    Text("Total Paid: ${formatPrice(order.total)} (${order.paymentMethod})")
                    Text("Thank you for ordering with Brew & Bean!")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmedOrder = null
                        onViewOrderHistoryClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CaramelOrange)
                ) {
                    Text("View Orders")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmedOrder = null }) {
                    Text("Done")
                }
            }
        )
    }
}

@Composable
private fun CartLine(
    coffee: Coffee,
    item: CartItem,
    onQuantityChange: (Int) -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CoffeeArtwork(
                coffee = coffee,
                showRoastTag = false,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(
                    text = coffee.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${item.size} • ${item.temperature}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = formatPrice(coffee.priceFor(item.size) * item.quantity),
                    style = MaterialTheme.typography.titleSmall,
                    color = CaramelOrange,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                QuantitySelector(
                    quantity = item.quantity,
                    onDecrease = { onQuantityChange(-1) },
                    onIncrease = { onQuantityChange(1) }
                )

                IconButton(onClick = onRemove, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Remove",
                        tint = Color.Red.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, emphasize: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = if (emphasize) 15.sp else 13.sp,
            fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Normal,
            color = if (emphasize) MaterialTheme.colorScheme.onSurface else Color.Gray
        )

        Text(
            text = value,
            fontSize = if (emphasize) 16.sp else 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (emphasize) CaramelOrange else MaterialTheme.colorScheme.onSurface
        )
    }
}
