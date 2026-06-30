package com.example.financas.model

import androidx.compose.ui.graphics.Color

data class Category(
    val name: String,
    val color: Color
)

val DefaultCategories = listOf(
    Category("Alimentação", Color(0xFFF44336)),
    Category("Delivery", Color(0xFFFF9800)),
    Category("Transporte", Color(0xFF2196F3)),
    Category("Compras", Color(0xFFE91E63)),
    Category("Lazer", Color(0xFFFFEB3B)),
    Category("Saúde", Color(0xFF4CAF50)),
    Category("Educação", Color(0xFF9C27B0)),
    Category("Salário", Color(0xFF00BCD4)),
    Category("Outros", Color(0xFF9E9E9E))
)