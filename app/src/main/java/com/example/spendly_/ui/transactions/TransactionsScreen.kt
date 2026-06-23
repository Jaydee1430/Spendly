package com.example.spendly_.ui.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spendly_.data.TxnType
import com.example.spendly_.ui.dashboard.TransactionRow
import com.example.spendly_.ui.finance.FinanceViewModel

@Composable
fun TransactionsScreen(
    vm: FinanceViewModel,
    onTransactionClick: (Long) -> Unit
) {
    val txns by vm.transactions.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf<TxnType?>(null) }

    val filtered = txns.filter { t ->
        (filter == null || t.type == filter) &&
            (query.isBlank() || run {
                val cat = vm.categoryById(t.categoryId)?.name ?: ""
                val acc = vm.accountById(t.accountId)?.name ?: ""
                t.note.contains(query, true) || cat.contains(query, true) || acc.contains(query, true)
            })
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Text("Transactions", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            placeholder = { Text("Search notes, category, account") },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            singleLine = true, shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = filter == null, onClick = { filter = null }, label = { Text("All") })
            FilterChip(selected = filter == TxnType.EXPENSE, onClick = { filter = TxnType.EXPENSE }, label = { Text("Expense") })
            FilterChip(selected = filter == TxnType.INCOME, onClick = { filter = TxnType.INCOME }, label = { Text("Income") })
            FilterChip(selected = filter == TxnType.TRANSFER, onClick = { filter = TxnType.TRANSFER }, label = { Text("Transfer") })
        }
        Spacer(Modifier.height(8.dp))

        if (filtered.isEmpty()) {
            Text(
                "No transactions match.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 24.dp)
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.id }) { txn ->
                    TransactionRow(txn, vm, currency) { onTransactionClick(txn.id) }
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}
