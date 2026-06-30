package com.example.financas.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.financas.model.Transaction
import com.example.financas.model.TransactionType
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    transactions: List<Transaction>,
    months: List<LocalDate>,
    selectedMonth: LocalDate?,
    onMonthSelected: (LocalDate) -> Unit,
    onMenuClick: () -> Unit
) {
    val currentMonthDate = remember { LocalDate.now().withDayOfMonth(1) }
    
    // Filter logic
    val filteredTransactions = if (selectedMonth != null) {
        transactions.filter { 
            it.date.month == selectedMonth.month && it.date.year == selectedMonth.year 
        }
    } else {
        // Default: Last 3 months
        val threeMonthsAgo = currentMonthDate.minusMonths(2)
        transactions.filter { !it.date.isBefore(threeMonthsAgo) }
    }

    val expenses = filteredTransactions.filter { it.type == TransactionType.EXPENSE }
    val totalExpense = expenses.sumOf { it.amount }
    
    val categoryTotals = expenses.groupBy { it.category }
        .mapValues { (_, trans) -> trans.sumOf { it.amount } }
        .toList()
        .sortedByDescending { it.second }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Estatísticas") },
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MonthSelector(
                months = months,
                selectedMonth = selectedMonth,
                onMonthSelected = onMonthSelected
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (totalExpense > 0) {
                Text(
                    text = if (selectedMonth == null) "Gastos: Últimos 3 Meses" else "Gastos: " + formatMonth(selectedMonth),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Simple Pie Chart
                Box(modifier = Modifier.size(200.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        var startAngle = -90f
                        categoryTotals.forEach { (category, total) ->
                            val sweepAngle = (total / totalExpense * 360).toFloat()
                            drawArc(
                                color = category.color,
                                startAngle = startAngle,
                                sweepAngle = sweepAngle,
                                useCenter = false,
                                style = Stroke(width = 40.dp.toPx())
                            )
                            startAngle += sweepAngle
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Total", fontSize = 12.sp, color = Color.Gray)
                        Text(formatCurrency(totalExpense), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Legend
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categoryTotals) { (category, total) ->
                        val percentage = (total / totalExpense * 100).toInt()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(modifier = Modifier.size(12.dp).background(category.color, MaterialTheme.shapes.small))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(category.name, modifier = Modifier.weight(1f))
                            Text(
                                "${formatCurrency(total)} ($percentage%)",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    val period = if (selectedMonth == null) "nos últimos 3 meses" else "em " + formatMonth(selectedMonth)
                    Text("Nenhum gasto registrado $period.", color = Color.Gray, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
        }
    }
}
