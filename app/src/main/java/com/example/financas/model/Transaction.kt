package com.example.financas.model

import java.time.LocalDate
import java.util.UUID

enum class TransactionType {
    INCOME, EXPENSE
}

data class Transaction(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val amount: Double,
    val date: LocalDate = LocalDate.now(),
    val category: Category,
    val type: TransactionType
)