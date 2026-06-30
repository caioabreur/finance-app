package com.example.financas.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.financas.model.TransactionType

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val amount: Double,
    val dateEpochDays: Long,
    val categoryName: String,
    val type: TransactionType
)
