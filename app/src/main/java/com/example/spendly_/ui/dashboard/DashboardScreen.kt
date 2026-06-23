package com.example.spendly_.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spendly_.data.Txn
import com.example.spendly_.data.TxnType
import com.example.spendly_.ui.components.IconBadge
import com.example.spendly_.ui.components.SectionHeader
import com.example.spendly_.ui.components.SpendlyCard
import com.example.spendly_.ui.finance.FinanceViewModel
import com.example.spendly_.ui.formatMoney
import com.example.spendly_.ui.iconForKey
import com.example.spendly_.ui.theme.ExpenseRed
import com.example.spendly_.ui.theme.IncomeGreen

@Composable
fun DashboardScreen(
    vm: FinanceViewModel,
    userName: String,
    onSeeAllTransactions: () -> Unit,
    onGoals: () -> Unit,
    onTransactionClick: (Long) -> Unit
) {
    val dash by vm.dashboard.collectAsStateWithLifecycle()
    val recent by vm.recent.collectAsStateWithLifecycle()
    val currency = dash.currency

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Hi${if (userName.isNotBlank()) ", ${userName.substringBefore(' ')}" else ""} 👋",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Here's your money this month",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item { BalanceCard(dash.totalBalance, currency) }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    "Income", dash.monthIncome, currency, IncomeGreen,
                    Icons.Filled.ArrowDownward, Modifier.weight(1f)
                )
                StatCard(
                    "Expenses", dash.monthExpense, currency, ExpenseRed,
                    Icons.Filled.ArrowUpward, Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickAction("Goals", Icons.Filled.Savings, Modifier.weight(1f), onGoals)
                QuickAction("All transactions", Icons.AutoMirrored.Filled.ArrowForward, Modifier.weight(1f), onSeeAllTransactions)
            }
        }

        item {
            SectionHeader("Recent transactions") {
                TextButton(onClick = onSeeAllTransactions) { Text("See all") }
            }
        }

        if (recent.isEmpty()) {
            item {
                SpendlyCard {
                    Text(
                        "No transactions yet. Tap + to add your first one.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(recent, key = { it.id }) { txn ->
                TransactionRow(txn, vm, currency) { onTransactionClick(txn.id) }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun BalanceCard(balance: Double, currency: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.primary)
            .padding(24.dp)
    ) {
        Column {
            Text("Total balance", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                formatMoney(balance, currency),
                color = Color.White,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun QuickAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    SpendlyCard(modifier.clip(RoundedCornerShape(18.dp))) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }) {
            IconBadge(icon, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer, sizeDp = 36)
            Spacer(Modifier.size(10.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    amount: Double,
    currency: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    SpendlyCard(modifier) {
        Column {
            IconBadge(icon, accent, accent.copy(alpha = 0.15f), sizeDp = 36)
            Spacer(Modifier.height(10.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(formatMoney(amount, currency), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun TransactionRow(
    txn: Txn,
    vm: FinanceViewModel,
    currency: String,
    onClick: () -> Unit
) {
    val category = vm.categoryById(txn.categoryId)
    val account = vm.accountById(txn.accountId)
    val accent = when (txn.type) {
        TxnType.INCOME -> IncomeGreen
        TxnType.EXPENSE -> ExpenseRed
        TxnType.TRANSFER -> MaterialTheme.colorScheme.primary
    }
    val title = when (txn.type) {
        TxnType.TRANSFER -> "Transfer"
        else -> category?.name ?: "Uncategorized"
    }
    val subtitle = when (txn.type) {
        TxnType.TRANSFER -> "${account?.name ?: "?"} → ${vm.accountById(txn.toAccountId)?.name ?: "?"}"
        else -> account?.name ?: ""
    }
    val sign = if (txn.type == TxnType.EXPENSE) "-" else if (txn.type == TxnType.INCOME) "+" else ""

    SpendlyCard(Modifier.clip(RoundedCornerShape(18.dp))) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }) {
            IconBadge(
                icon = if (txn.type == TxnType.TRANSFER) Icons.AutoMirrored.Filled.ArrowForward
                else iconForKey(category?.iconKey ?: "money"),
                tint = accent,
                background = accent.copy(alpha = 0.15f)
            )
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                if (txn.note.isNotBlank() || subtitle.isNotBlank()) {
                    Text(
                        txn.note.ifBlank { subtitle },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            Text(
                "$sign${formatMoney(txn.amount, currency)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (txn.type == TxnType.EXPENSE) ExpenseRed else if (txn.type == TxnType.INCOME) IncomeGreen else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
