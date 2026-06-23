package com.example.spendly_.ui.accounts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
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
import com.example.spendly_.data.Account
import com.example.spendly_.data.AccountType
import com.example.spendly_.ui.components.PrimaryButton
import com.example.spendly_.ui.finance.FinanceViewModel

private val accountColors = listOf(
    0xFF2A6FDB, 0xFF2BA84A, 0xFF06B6D4, 0xFF9B5DE5,
    0xFFEC4899, 0xFFF5A524, 0xFFE5484D, 0xFF64748B
)

private fun iconForAccountType(type: AccountType) = when (type) {
    AccountType.CASH -> "cash"
    AccountType.BANK, AccountType.SAVINGS -> "bank"
    AccountType.CREDIT_CARD -> "credit"
    AccountType.EWALLET -> "wallet"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddAccountScreen(
    vm: FinanceViewModel,
    accountId: Long?,
    onDone: () -> Unit
) {
    val accounts by vm.allAccounts.collectAsStateWithLifecycle()
    val editing = accounts.firstOrNull { it.id == accountId }

    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(AccountType.BANK) }
    var balance by remember { mutableStateOf("") }
    var color by remember { mutableStateOf(accountColors.first()) }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(editing) {
        if (editing != null && !initialized) {
            name = editing.name; type = editing.type
            balance = editing.balance.toString(); color = editing.colorArgb
            initialized = true
        }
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
                if (editing != null) "Edit account" else "New account",
                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = name, onValueChange = { name = it },
            label = { Text("Account name") }, singleLine = true,
            shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(14.dp))

        Text("Type", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AccountType.entries.forEach { t ->
                val selected = t == type
                Box(
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                        .clickable { type = t }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        t.name.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() },
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = balance, onValueChange = { balance = it.filter { c -> c.isDigit() || c == '.' || c == '-' } },
            label = { Text("Current balance") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(14.dp))

        Text("Color", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            accountColors.forEach { c ->
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(c))
                        .clickable { color = c },
                    contentAlignment = Alignment.Center
                ) {
                    if (c == color) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
        Spacer(Modifier.height(28.dp))

        PrimaryButton(
            text = if (editing != null) "Save changes" else "Add account",
            enabled = name.isNotBlank(),
            onClick = {
                val bal = balance.toDoubleOrNull() ?: 0.0
                vm.saveAccount(
                    Account(
                        id = editing?.id ?: 0,
                        name = name.trim(),
                        type = type,
                        balance = bal,
                        currency = editing?.currency ?: "PHP",
                        colorArgb = color,
                        iconKey = iconForAccountType(type),
                        archived = editing?.archived ?: false
                    )
                )
                onDone()
            }
        )
    }
}
