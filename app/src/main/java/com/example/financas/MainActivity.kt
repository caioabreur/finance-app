package com.example.financas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.financas.ui.FinanceScreen
import com.example.financas.ui.FinanceViewModel
import com.example.financas.ui.StatisticsScreen
import com.example.financas.ui.theme.FinancasTheme
import kotlinx.coroutines.launch
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FinancasTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    
    // Monthly View State shared across screens
    val currentMonthDate = remember { LocalDate.now().withDayOfMonth(1) }
    var selectedMonth by remember { mutableStateOf<LocalDate?>(null) }
    
    // Generate months: 12 months ago to 6 months in the future
    val months = remember {
        (-12..6).map { currentMonthDate.plusMonths(it.toLong()) }
    }
    
    val viewModel: FinanceViewModel = viewModel()
    val transactions by viewModel.transactions.collectAsState()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(16.dp))
                NavigationDrawerItem(
                    label = { Text("Resumo") },
                    selected = false,
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate("home")
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Estatísticas") },
                    selected = false,
                    icon = { Icon(Icons.Default.BarChart, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate("stats")
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        NavHost(navController = navController, startDestination = "home") {
            composable("home") {
                FinanceScreen(
                    transactions = transactions,
                    months = months,
                    selectedMonth = selectedMonth,
                    onMonthSelected = { 
                        selectedMonth = if (selectedMonth == it) null else it 
                    },
                    onAddTransaction = { title, amount, category, type, date ->
                        viewModel.addTransaction(title, amount, category, type, date)
                    },
                    onUpdateTransaction = { transaction ->
                        viewModel.updateTransaction(transaction)
                    },
                    onDeleteTransaction = { transaction ->
                        viewModel.deleteTransaction(transaction)
                    },
                    onMenuClick = { scope.launch { drawerState.open() } }
                )
            }
            composable("stats") {
                StatisticsScreen(
                    transactions = transactions,
                    months = months,
                    selectedMonth = selectedMonth,
                    onMonthSelected = { 
                        selectedMonth = if (selectedMonth == it) null else it 
                    },
                    onMenuClick = { scope.launch { drawerState.open() } }
                )
            }
        }
    }
}
