package com.dev.gymnestic.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_goals")
data class DailyGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val time: String,
    val task: String,
    val isCompleted: Boolean
)


@Entity(tableName = "liked_articles")
data class LikedArticleEntity(
    @PrimaryKey val articleId: String,
    val isLiked: Boolean
)
