package com.example.spendly_.ui.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spendly_.data.CategoryType
import com.example.spendly_.data.Recurrence
import com.example.spendly_.data.Txn
import com.example.spendly_.data.TxnType
import com.example.spendly_.ui.components.IconBadge
import com.example.spendly_.ui.components.PrimaryButton
import com.example.spendly_.ui.finance.FinanceViewModel
import com.example.spendly_.ui.formatDate
import com.example.spendly_.ui.iconForKey

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddTransactionScreen(
    vm: FinanceViewModel,
    txnId: Long?,
    onDone: () -> Unit
) {
    val accounts by vm.accounts.collectAsStateWithLifecycle()
    val allTxns by vm.transactions.collectAsStateWithLifecycle()
    val categories by vm.categories.collectAsStateWithLifecycle()
    val editing = allTxns.firstOrNull { it.id == txnId }

    var type by remember { mutableStateOf(TxnType.EXPENSE) }
    var amount by remember { mutableStateOf("") }
    var accountId by remember { mutableStateOf<Long?>(null) }
    var toAccountId by remember { mutableStateOf<Long?>(null) }
    var categoryId by remember { mutableStateOf<Long?>(null) }
    var note by remember { mutableStateOf("") }
    var recurrence by remember { mutableStateOf(Recurrence.NONE) }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(editing, accounts) {
        if (!initialized) {
            if (editing != null) {
                type = editing.type; amount = editing.amount.toString()
                accountId = editing.accountId; toAccountId = editing.toAccountId
                categoryId = editing.categoryId; note = editing.note; recurrence = editing.recurrence
            } else if (accounts.isNotEmpty()) {
                accountId = accounts.first().id
            }
            if (accounts.isNotEmpty()) initialized = true
        }
    }

    val visibleCategories = categories.filter {
        it.type == if (type == TxnType.INCOME) CategoryType.INCOME else CategoryType.EXPENSE
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDone) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text(
                if (editing != null) "Edit transaction" else "Add transaction",
                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            if (editing != null) {
                IconButton(onClick = { vm.deleteTransaction(editing); onDone() }) {
                    Icon(Icons.Filled.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
        Spacer(Modifier.height(8.dp))

        // Type selector
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(4.dp)
        ) {
            TxnType.entries.forEach { t ->
                val selected = t == type
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { type = t; categoryId = null }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        t.name.lowercase().replaceFirstChar { it.uppercase() },
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
            label = { Text("Amount") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(14.dp))

        Text(if (type == TxnType.TRANSFER) "From account" else "Account", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            accounts.forEach { acc ->
                Chip(acc.name, accountId == acc.id) { accountId = acc.id }
            }
        }

        if (type == TxnType.TRANSFER) {
            Spacer(Modifier.height(14.dp))
            Text("To account", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                accounts.filter { it.id != accountId }.forEach { acc ->
                    Chip(acc.name, toAccountId == acc.id) { toAccountId = acc.id }
                }
            }
        } else {
            Spacer(Modifier.height(14.dp))
            Text("Category", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                visibleCategories.forEach { cat ->
                    val selected = categoryId == cat.id
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                            .clickable { categoryId = cat.id }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconBadge(iconForKey(cat.iconKey), Color(cat.colorArgb), Color(cat.colorArgb).copy(alpha = 0.18f), sizeDp = 24)
                        Spacer(Modifier.size(6.dp))
                        Text(
                            cat.name,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = note, onValueChange = { note = it },
            label = { Text("Note (optional)") },
            shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(14.dp))

        Text("Repeat", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Recurrence.entries.forEach { r ->
                Chip(
                    if (r == Recurrence.NONE) "One-time" else r.name.lowercase().replaceFirstChar { it.uppercase() },
                    recurrence == r
                ) { recurrence = r }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Date: ${formatDate(editing?.dateMillis ?: System.currentTimeMillis())}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))

        val valid = (amount.toDoubleOrNull() ?: 0.0) > 0 && accountId != null &&
            (type == TxnType.TRANSFER || categoryId != null) &&
            (type != TxnType.TRANSFER || (toAccountId != null && toAccountId != accountId))

        PrimaryButton(
            text = if (editing != null) "Save changes" else "Save",
            enabled = valid,
            onClick = {
                val txn = Txn(
                    id = editing?.id ?: 0,
                    type = type,
                    amount = amount.toDouble(),
                    accountId = accountId!!,
                    toAccountId = if (type == TxnType.TRANSFER) toAccountId else null,
                    categoryId = if (type == TxnType.TRANSFER) null else categoryId,
                    note = note.trim(),
                    dateMillis = editing?.dateMillis ?: System.currentTimeMillis(),
                    recurrence = recurrence
                )
                if (editing != null) vm.updateTransaction(txn) else vm.addTransaction(txn)
                onDone()
            }
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            label,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
