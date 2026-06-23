package com.example.spendly_.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.vector.ImageVector
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Currency
import java.util.Date
import java.util.Locale

private val currencySymbols = mapOf(
    "PHP" to "₱",
    "USD" to "$",
    "EUR" to "€",
    "GBP" to "£",
    "JPY" to "¥",
    "INR" to "₹"
)

fun currencySymbol(code: String): String = currencySymbols[code] ?: runCatching {
    Currency.getInstance(code).symbol
}.getOrDefault(code)

fun formatMoney(amount: Double, currency: String = "PHP"): String {
    val nf = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    val sign = if (amount < 0) "-" else ""
    return "$sign${currencySymbol(currency)}${nf.format(kotlin.math.abs(amount))}"
}

fun formatDate(millis: Long, pattern: String = "MMM d, yyyy"): String =
    SimpleDateFormat(pattern, Locale.getDefault()).format(Date(millis))

fun iconForKey(key: String): ImageVector = when (key) {
    "restaurant" -> Icons.Filled.Fastfood
    "cart" -> Icons.Filled.ShoppingCart
    "car" -> Icons.Filled.DirectionsCar
    "bag" -> Icons.Filled.ShoppingBag
    "receipt" -> Icons.AutoMirrored.Filled.ReceiptLong
    "movie" -> Icons.Filled.Movie
    "health" -> Icons.Filled.HealthAndSafety
    "school" -> Icons.Filled.School
    "wallet" -> Icons.Filled.AccountBalanceWallet
    "work" -> Icons.Filled.Work
    "gift" -> Icons.Filled.CardGiftcard
    "money" -> Icons.Filled.AttachMoney
    "cash" -> Icons.Filled.Payments
    "bank" -> Icons.Filled.AccountBalance
    "credit" -> Icons.Filled.CreditCard
    else -> Icons.Filled.Category
}
