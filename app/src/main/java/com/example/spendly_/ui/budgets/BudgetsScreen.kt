package com.example.spendly_.ui.budgets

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spendly_.data.Budget
import com.example.spendly_.data.BudgetPeriod
import com.example.spendly_.ui.components.SpendlyCard
import com.example.spendly_.ui.finance.FinanceViewModel
import com.example.spendly_.ui.formatMoney
import com.example.spendly_.ui.theme.ExpenseRed
import com.example.spendly_.ui.theme.IncomeGreen
import com.example.spendly_.ui.theme.WarnAmber

@Composable
fun BudgetsScreen(vm: FinanceViewModel) {
    val budgets by vm.budgets.collectAsStateWithLifecycle()
    vm.transactions.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Budgets", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = { showDialog = true }) {
                    Box(
                        Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Filled.Add, "Add budget", tint = Color.White) }
                }
            }
        }
        if (budgets.isEmpty()) {
            item {
                SpendlyCard {
                    Text("No budgets yet. Add one to start tracking your spending limits.",
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        items(budgets, key = { it.id }) { b ->
            BudgetCard(b, vm, currency)
        }
        item { Spacer(Modifier.height(72.dp)) }
    }

    if (showDialog) {
        AddBudgetDialog(vm, onDismiss = { showDialog = false })
    }
}

@Composable
private fun BudgetCard(budget: Budget, vm: FinanceViewModel, currency: String) {
    val spent = vm.spentThisMonth(budget.categoryId)
    val ratio = if (budget.amount > 0) (spent / budget.amount).toFloat() else 0f
    val over = spent > budget.amount
    val name = budget.categoryId?.let { vm.categoryById(it)?.name } ?: "Overall budget"
    val barColor = when {
        over -> ExpenseRed
        ratio > 0.8f -> WarnAmber
        else -> IncomeGreen
    }
    SpendlyCard {
        Column {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(
                    budget.period.name.lowercase().replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { ratio.coerceIn(0f, 1f) },
                color = barColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(6.dp))
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "${formatMoney(spent, currency)} of ${formatMoney(budget.amount, currency)}" +
                    if (over) "  •  Over budget!" else "",
                style = MaterialTheme.typography.bodyMedium,
                color = if (over) ExpenseRed else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddBudgetDialog(vm: FinanceViewModel, onDismiss: () -> Unit) {
    val categories = vm.expenseCategories()
    var amount by remember { mutableStateOf("") }
    var categoryId by remember { mutableStateOf<Long?>(null) }
    var period by remember { mutableStateOf(BudgetPeriod.MONTHLY) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New budget") },
        text = {
            Column {
                OutlinedTextField(
                    value = amount, onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Amount") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Text("Category", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill("Overall", categoryId == null) { categoryId = null }
                    categories.forEach { c -> Pill(c.name, categoryId == c.id) { categoryId = c.id } }
                }
                Spacer(Modifier.height(12.dp))
                Text("Period", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BudgetPeriod.entries.forEach { p ->
                        Pill(p.name.lowercase().replaceFirstChar { it.uppercase() }, period == p) { period = p }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = (amount.toDoubleOrNull() ?: 0.0) > 0,
                onClick = {
                    vm.saveBudget(Budget(categoryId = categoryId, period = period, amount = amount.toDouble()))
                    onDismiss()
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun Pill(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(label, color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium)
    }
}
