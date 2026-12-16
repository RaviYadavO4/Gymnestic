package com.dev.gymnestic.domain.model

data class FoodItem(
    val name: String,
    val status: String, // "GOOD" or "BAD"
    val imageRes: Int,
    val leftNutrients: List<String>,
    val rightNutrients: List<String>
)
