package com.example.spendly_.ui.reports

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spendly_.ui.components.SectionHeader
import com.example.spendly_.ui.components.SpendlyCard
import com.example.spendly_.ui.finance.FinanceViewModel
import com.example.spendly_.ui.formatMoney
import com.example.spendly_.ui.theme.ExpenseRed
import com.example.spendly_.ui.theme.IncomeGreen

@Composable
fun ReportsScreen(vm: FinanceViewModel) {
    val dash by vm.dashboard.collectAsStateWithLifecycle()
    val spend by vm.spendByCategory.collectAsStateWithLifecycle()
    val currency = dash.currency
    val totalSpend = spend.sumOf { it.amount }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Text("Reports", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }

        item {
            SpendlyCard {
                Column {
                    Text("This month", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth()) {
                        FlowSummary("Income", formatMoney(dash.monthIncome, currency), IncomeGreen, Modifier.weight(1f))
                        FlowSummary("Expenses", formatMoney(dash.monthExpense, currency), ExpenseRed, Modifier.weight(1f))
                        FlowSummary("Net", formatMoney(dash.monthIncome - dash.monthExpense, currency), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    }
                }
            }
        }

        item { SectionHeader("Spending by category") }

        if (spend.isEmpty()) {
            item {
                SpendlyCard {
                    Text("No expenses this month yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            item {
                SpendlyCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DonutChart(
                            slices = spend.map { it.amount.toFloat() to Color(it.category.colorArgb) },
                            modifier = Modifier.size(120.dp)
                        )
                        Spacer(Modifier.size(20.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Total spent", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(formatMoney(totalSpend, currency), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            items(spend, key = { it.category.id }) { cs ->
                val ratio = if (totalSpend > 0) (cs.amount / totalSpend).toFloat() else 0f
                SpendlyCard {
                    Column {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(12.dp).clip(RoundedCornerShape(4.dp)).background(Color(cs.category.colorArgb)))
                            Spacer(Modifier.size(8.dp))
                            Text(cs.category.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Text(formatMoney(cs.amount, currency), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { ratio },
                            color = Color(cs.category.colorArgb),
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }
        }
        item {
            Text(
                "Tip: export to CSV/PDF/Excel is coming in Settings → Data.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun FlowSummary(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun DonutChart(slices: List<Pair<Float, Color>>, modifier: Modifier = Modifier) {
    val total = slices.sumOf { it.first.toDouble() }.toFloat().coerceAtLeast(0.0001f)
    Canvas(modifier) {
        var startAngle = -90f
        val stroke = size.minDimension * 0.22f
        val inset = stroke / 2
        slices.forEach { (value, color) ->
            val sweep = 360f * (value / total)
            drawArc(
                color = color,
                startAngle = startAngle,
                sweepAngle = sweep - 1.5f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                size = Size(size.width - stroke, size.height - stroke),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
            )
            startAngle += sweep
        }
    }
}
