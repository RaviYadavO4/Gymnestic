package com.dev.gymnestic.domain.usecase

import com.dev.gymnestic.domain.model.ArticleItem
import com.dev.gymnestic.domain.model.UserProfile
import com.dev.gymnestic.domain.repository.GymnesticRepository
import kotlinx.coroutines.flow.Flow

class GetArticlesUseCase(
    private val repository: GymnesticRepository
) {
    operator fun invoke(): Flow<List<ArticleItem>> = repository.getArticles()
}

class ToggleArticleLikeUseCase(
    private val repository: GymnesticRepository
) {
    suspend operator fun invoke(articleId: String) = repository.toggleArticleLike(articleId)
}

class GetUserProfileUseCase(
    private val repository: GymnesticRepository
) {
    operator fun invoke(): Flow<UserProfile> = repository.getUserProfile()
}

class UpdateUserProfileUseCase(
    private val repository: GymnesticRepository
) {
    suspend operator fun invoke(
        fullName: String,
        role: String,
        aboutMe: String,
        weightKg: Int,
        heightCm: Float
    ) {
        repository.updateUserProfile(fullName, role, aboutMe, weightKg, heightCm)
    }
}
