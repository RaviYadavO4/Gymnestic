package com.dev.gymnestic.di

import androidx.room.Room
import com.dev.gymnestic.data.local.GymnesticDatabase
import com.dev.gymnestic.data.local.SessionManager
import com.dev.gymnestic.data.repository.AuthRepositoryImpl
import com.dev.gymnestic.data.repository.GymnesticRepositoryImpl
import com.dev.gymnestic.data.repository.OnboardingRepositoryImpl
import com.dev.gymnestic.data.sensor.StepSensorManager
import com.dev.gymnestic.domain.repository.AuthRepository
import com.dev.gymnestic.domain.repository.GymnesticRepository
import com.dev.gymnestic.domain.repository.OnboardingRepository
import com.dev.gymnestic.domain.usecase.*
import com.dev.gymnestic.ui.screens.activity.ActivityDetailsViewModel
import com.dev.gymnestic.ui.screens.article.ArticleViewModel
import com.dev.gymnestic.ui.screens.auth.AuthViewModel
import com.dev.gymnestic.ui.screens.home.HomeViewModel
import com.dev.gymnestic.ui.screens.onboarding.OnboardingViewModel
import com.dev.gymnestic.ui.screens.profile.ProfileViewModel
import com.dev.gymnestic.ui.screens.statistic.StatisticViewModel
import com.dev.gymnestic.ui.screens.wellness.WellnessViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val onboardingModule = module {
    singleOf(::OnboardingRepositoryImpl) bind OnboardingRepository::class
    factoryOf(::GetOnboardingPagesUseCase)
    viewModelOf(::OnboardingViewModel)
}

val authModule = module {
    singleOf(::AuthRepositoryImpl) bind AuthRepository::class
    factoryOf(::LoginUseCase)
    factoryOf(::SignUpUseCase)
    viewModelOf(::AuthViewModel)
}

val mainFitnessModule = module {
    singleOf(::GymnesticRepositoryImpl) bind GymnesticRepository::class

    factoryOf(::GetHomeDashboardUseCase)
    factoryOf(::GetDailyGoalsUseCase)
    factoryOf(::ToggleGoalUseCase)
    factoryOf(::AddDailyGoalUseCase)
    factoryOf(::GetProgressStatsUseCase)
    factoryOf(::GetArticlesUseCase)
    factoryOf(::ToggleArticleLikeUseCase)
    factoryOf(::GetUserProfileUseCase)
    factoryOf(::GetFoodAnalyticsUseCase)
    factoryOf(::UpdateUserProfileUseCase)

    // MVVM ViewModels
    viewModelOf(::HomeViewModel)
    viewModelOf(::ActivityDetailsViewModel)
    viewModelOf(::StatisticViewModel)
    viewModelOf(::ArticleViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::WellnessViewModel)
}

val localPersistenceModule = module {
    // DataStore SessionManager
    single { SessionManager(androidContext()) }

    // Room Database & DAO
    single {
        Room.databaseBuilder(
            androidContext(),
            GymnesticDatabase::class.java,
            "gymnestic_db"
        ).build()
    }
    single { get<GymnesticDatabase>().gymnesticDao() }

    single { StepSensorManager(androidContext()) }
}

val appModules = listOf(
    localPersistenceModule,
    onboardingModule,
    authModule,
    mainFitnessModule
)
