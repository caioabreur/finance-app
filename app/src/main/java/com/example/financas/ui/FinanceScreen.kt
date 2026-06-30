package com.example.financas.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.financas.model.Category
import com.example.financas.model.DefaultCategories
import com.example.financas.model.Transaction
import com.example.financas.model.TransactionType
import java.text.NumberFormat
import java.time.LocalDate
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(
    transactions: List<Transaction>,
    months: List<LocalDate>,
    selectedMonth: LocalDate?,
    onMonthSelected: (LocalDate) -> Unit,
    onAddTransaction: (String, Double, Category, TransactionType, LocalDate) -> Unit,
    onUpdateTransaction: (Transaction) -> Unit,
    onDeleteTransaction: (Transaction) -> Unit,
    onMenuClick: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<Transaction?>(null) }
    
    val currentMonthDate = remember { LocalDate.now().withDayOfMonth(1) }

    // Filter logic
    val filteredTransactions = if (selectedMonth != null) {
        transactions.filter { 
            it.date.month == selectedMonth.month && it.date.year == selectedMonth.year 
        }
    } else {
        // Default: Last 3 months (including current and future if any)
        val threeMonthsAgo = currentMonthDate.minusMonths(2)
        transactions.filter { !it.date.isBefore(threeMonthsAgo) }
    }

    val totalIncome = filteredTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    val totalExpense = filteredTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    val balance = totalIncome - totalExpense

    if (showDialog || editingTransaction != null) {
        AddTransactionDialog(
            initialTransaction = editingTransaction,
            onDismiss = { 
                showDialog = false
                editingTransaction = null
            },
            onConfirm = { title, amount, category, type, date ->
                if (editingTransaction != null) {
                    onUpdateTransaction(editingTransaction!!.copy(
                        title = title,
                        amount = amount,
                        category = category,
                        type = type,
                        date = date
                    ))
                } else {
                    onAddTransaction(title, amount, category, type, date)
                }
                showDialog = false
                editingTransaction = null
            },
            onDelete = {
                if (editingTransaction != null) {
                    onDeleteTransaction(editingTransaction!!)
                    editingTransaction = null
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Minhas Finanças") },
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            MonthSelector(
                months = months,
                selectedMonth = selectedMonth,
                onMonthSelected = onMonthSelected
            )

            Spacer(modifier = Modifier.height(16.dp))

            SummarySection(
                label = if (selectedMonth == null) "Resumo: Últimos 3 Meses" else "Resumo: " + formatMonth(selectedMonth),
                balance = balance,
                income = totalIncome,
                expense = totalExpense
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Transações",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            TransactionList(
                transactions = filteredTransactions,
                onItemClick = { editingTransaction = it }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthSelector(
    months: List<LocalDate>,
    selectedMonth: LocalDate?,
    onMonthSelected: (LocalDate) -> Unit
) {
    val currentMonth = remember { LocalDate.now().withDayOfMonth(1) }
    val initialIndex = months.indexOf(currentMonth).coerceAtLeast(0)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)

    // Center the current month if not scrolled or if it's the first render
    LaunchedEffect(key1 = initialIndex) {
        listState.scrollToItem(initialIndex)
    }

    LazyRow(
        state = listState,
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(months) { month ->
            val isSelected = selectedMonth == month
            val isToday = month == currentMonth
            FilterChip(
                selected = isSelected,
                onClick = { onMonthSelected(month) },
                label = { 
                    Text(
                        text = formatMonth(month),
                        fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Normal
                    ) 
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                ),
                border = if (isToday && !isSelected) FilterChipDefaults.filterChipBorder(borderColor = MaterialTheme.colorScheme.primary, enabled = true, selected = false) else FilterChipDefaults.filterChipBorder(enabled = true, selected = isSelected)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionDialog(
    initialTransaction: Transaction? = null,
    onDismiss: () -> Unit,
    onConfirm: (String, Double, Category, TransactionType, LocalDate) -> Unit,
    onDelete: () -> Unit = {}
) {
    var title by remember { mutableStateOf(initialTransaction?.title ?: "") }
    var amount by remember { mutableStateOf(initialTransaction?.amount?.toString() ?: "") }
    var transactionType by remember { mutableStateOf(initialTransaction?.type ?: TransactionType.EXPENSE) }
    var selectedCategory by remember { mutableStateOf(initialTransaction?.category ?: DefaultCategories.first()) }
    // Always default to today's date for new transactions
    var selectedDate by remember { mutableStateOf(initialTransaction?.date ?: LocalDate.now()) }
    var expanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        selectedDate = java.time.Instant.ofEpochMilli(it)
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDate()
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialTransaction == null) "Nova Transação" else "Editar Transação") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next
                    )
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { 
                        if (it.isEmpty() || it.matches(Regex("""^\d*\.?\d*$"""))) {
                            amount = it 
                        }
                    },
                    label = { Text("Valor") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    )
                )
                
                OutlinedCard(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Data: ${selectedDate.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))}")
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    FilterChip(
                        selected = transactionType == TransactionType.INCOME,
                        onClick = { 
                            transactionType = TransactionType.INCOME
                            selectedCategory = DefaultCategories.find { it.name == "Salário" } ?: DefaultCategories.last()
                        },
                        label = { Text("Ganho") }
                    )
                    FilterChip(
                        selected = transactionType == TransactionType.EXPENSE,
                        onClick = { transactionType = TransactionType.EXPENSE },
                        label = { Text("Gasto") }
                    )
                }

                if (transactionType == TransactionType.EXPENSE) {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedCategory.name,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Categoria") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            DefaultCategories.filter { it.name != "Salário" }.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category.name) },
                                    onClick = {
                                        selectedCategory = category
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                if (initialTransaction != null) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Excluir Transação")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = amount.toDoubleOrNull() ?: 0.0
                    if (title.isNotBlank() && value > 0) {
                        onConfirm(title, value, selectedCategory, transactionType, selectedDate)
                    }
                }
            ) {
                Text(if (initialTransaction == null) "Adicionar" else "Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun SummarySection(label: String, balance: Double, income: Double, expense: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, color = Color.White.copy(alpha = 0.7f))
            Text(
                formatCurrency(balance),
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SummaryItem("Entradas", income, Icons.Default.ArrowUpward, Color(0xFF4CAF50))
                SummaryItem("Saídas", expense, Icons.Default.ArrowDownward, Color(0xFFF44336))
            }
        }
    }
}

@Composable
fun SummaryItem(label: String, amount: Double, icon: ImageVector, iconColor: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(Color.White.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
            Text(formatCurrency(amount), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable
fun TransactionList(
    transactions: List<Transaction>,
    onItemClick: (Transaction) -> Unit = {}
) {
    if (transactions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Nenhuma transação para este período.", color = Color.Gray)
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(transactions) { transaction ->
                TransactionItem(transaction, onClick = { onItemClick(transaction) })
            }
        }
    }
}

@Composable
fun TransactionItem(
    transaction: Transaction,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(transaction.category.color, CircleShape)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(transaction.title, fontWeight = FontWeight.Bold)
                Text(transaction.category.name, fontSize = 12.sp, color = Color.Gray)
                Text(transaction.date.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")), fontSize = 10.sp, color = Color.Gray)
            }
            Text(
                text = (if (transaction.type == TransactionType.EXPENSE) "- " else "+ ") + formatCurrency(transaction.amount),
                color = if (transaction.type == TransactionType.EXPENSE) Color(0xFFF44336) else Color(0xFF4CAF50),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun formatCurrency(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
    return format.format(amount)
}

fun formatMonth(date: LocalDate?): String {
    if (date == null) return ""
    return date.month.getDisplayName(java.time.format.TextStyle.SHORT, Locale("pt", "BR"))
        .replaceFirstChar { it.uppercase() } + " " + date.year
}
