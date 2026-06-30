package com.example.financas.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.financas.data.AppDatabase
import com.example.financas.data.TransactionEntity
import com.example.financas.model.Category
import com.example.financas.model.DefaultCategories
import com.example.financas.model.Transaction
import com.example.financas.model.TransactionType
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

class FinanceViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).transactionDao()

    val transactions: StateFlow<List<Transaction>> = dao.getAllTransactions()
        .map { entities -> 
            entities.map { it.toModel() }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addTransaction(title: String, amount: Double, category: Category, type: TransactionType, date: LocalDate) {
        viewModelScope.launch {
            val transaction = Transaction(
                title = title,
                amount = amount,
                category = category,
                type = type,
                date = date
            )
            dao.insertTransaction(transaction.toEntity())
        }
    }

    fun updateTransaction(transaction: Transaction) {
        viewModelScope.launch {
            dao.updateTransaction(transaction.toEntity())
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            dao.deleteTransaction(transaction.toEntity())
        }
    }

    private fun TransactionEntity.toModel(): Transaction {
        return Transaction(
            id = id,
            title = title,
            amount = amount,
            date = LocalDate.ofEpochDay(dateEpochDays),
            category = DefaultCategories.find { it.name == categoryName } ?: DefaultCategories.last(),
            type = type
        )
    }

    private fun Transaction.toEntity(): TransactionEntity {
        return TransactionEntity(
            id = id,
            title = title,
            amount = amount,
            dateEpochDays = date.toEpochDay(),
            categoryName = category.name,
            type = type
        )
    }
}
