package com.dev.gymnestic.domain.model

data class ActivityProgram(
    val id: String,
    val title: String,
    val rating: Int,
    val imageRes: Int
)

data class HomeDashboard(
    val userName: String,
    val currentDate: String,
    val statusPoints: List<Float>,
    val bpm: Int,
    val kkal: Int,
    val weight: Int,
    val programs: List<ActivityProgram>
)
