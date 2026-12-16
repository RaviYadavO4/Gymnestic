package com.dev.gymnestic.data.model

import androidx.annotation.DrawableRes

data class ActivityCardItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val duration: String,
    @DrawableRes val imageRes: Int
)

data class HomeDashboardData(
    val userName: String,
    val statusPoints: List<Float>,
    val statusLabels: List<String>,
    val activities: List<ActivityCardItem>
)

