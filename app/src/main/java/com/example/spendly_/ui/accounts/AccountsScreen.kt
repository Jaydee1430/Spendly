package com.example.spendly_.ui.accounts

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spendly_.data.Account
import com.example.spendly_.ui.components.IconBadge
import com.example.spendly_.ui.components.SpendlyCard
import com.example.spendly_.ui.finance.FinanceViewModel
import com.example.spendly_.ui.formatMoney
import com.example.spendly_.ui.iconForKey

@Composable
fun AccountsScreen(
    vm: FinanceViewModel,
    onAddAccount: () -> Unit,
    onEditAccount: (Long) -> Unit
) {
    val accounts by vm.allAccounts.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()
    val total = accounts.filter { !it.archived }.sumOf { it.balance }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Accounts", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "Net worth ${formatMoney(total, currency)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onAddAccount) {
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Filled.Add, "Add account", tint = Color.White) }
                }
            }
        }
        items(accounts, key = { it.id }) { acc ->
            AccountCard(acc, currency, onClick = { onEditAccount(acc.id) },
                onArchiveToggle = { vm.setAccountArchived(acc.id, !acc.archived) })
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun AccountCard(
    account: Account,
    currency: String,
    onClick: () -> Unit,
    onArchiveToggle: () -> Unit
) {
    var menu by remember { mutableStateOf(false) }
    SpendlyCard(Modifier.clip(RoundedCornerShape(18.dp))) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }) {
            IconBadge(
                icon = iconForKey(account.iconKey),
                tint = Color(account.colorArgb),
                background = Color(account.colorArgb).copy(alpha = 0.15f)
            )
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    account.name + if (account.archived) "  (archived)" else "",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    account.type.name.replace('_', ' ').lowercase()
                        .replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(formatMoney(account.balance, account.currency), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Box {
                IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, "More") }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(
                        text = { Text(if (account.archived) "Unarchive" else "Archive") },
                        leadingIcon = {
                            Icon(if (account.archived) Icons.Filled.Unarchive else Icons.Filled.Archive, null)
                        },
                        onClick = { menu = false; onArchiveToggle() }
                    )
                }
            }
        }
    }
}
