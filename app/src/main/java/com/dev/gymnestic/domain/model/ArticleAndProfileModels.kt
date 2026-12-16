package com.dev.gymnestic.domain.model

data class ArticleItem(
    val id: String,
    val title: String,
    val author: String,
    val views: String,
    val date: String,
    val isLiked: Boolean,
    val thumbnailRes: Int,
    val headerImageRes: Int,
    val summary: String,
    val fullContent: String
)

data class UserProfile(
    val fullName: String,
    val role: String,
    val phone: String,
    val level: String,
    val avatarRes: Int,
    val aboutMe: String,
    val weightKg: Int,
    val heightCm: Float,
    val bmiScore: Float,
    val bmiCategory: String,
    val skills: List<String>,
    val facebookHandle: String,
    val twitterHandle: String,
    val youtubeHandle: String
)
