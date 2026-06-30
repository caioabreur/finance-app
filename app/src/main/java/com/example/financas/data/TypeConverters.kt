package com.example.financas.data

import androidx.room.TypeConverter
import com.example.financas.model.TransactionType

class TypeConverters {
    @TypeConverter
    fun fromTransactionType(value: TransactionType): String {
        return value.name
    }

    @TypeConverter
    fun toTransactionType(value: String): TransactionType {
        return TransactionType.valueOf(value)
    }
}
