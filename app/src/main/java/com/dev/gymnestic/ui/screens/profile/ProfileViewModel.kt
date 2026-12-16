package com.dev.gymnestic.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.gymnestic.domain.model.UserProfile
import com.dev.gymnestic.domain.usecase.GetUserProfileUseCase
import com.dev.gymnestic.domain.usecase.UpdateUserProfileUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ProfileScreenUiState(
    val profile: UserProfile? = null,
    val isEditSheetVisible: Boolean = false
)

class ProfileViewModel(
    getUserProfileUseCase: GetUserProfileUseCase,
    private val updateUserProfileUseCase: UpdateUserProfileUseCase
) : ViewModel() {

    private val _isEditSheetVisible = MutableStateFlow(false)

    val uiState: StateFlow<ProfileScreenUiState> = combine(
        getUserProfileUseCase(),
        _isEditSheetVisible
    ) { profile, isEditing ->
        ProfileScreenUiState(profile = profile, isEditSheetVisible = isEditing)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfileScreenUiState()
    )

    fun showEditSheet(show: Boolean) {
        _isEditSheetVisible.value = show
    }

    fun saveProfile(
        fullName: String,
        role: String,
        aboutMe: String,
        weightText: String,
        heightText: String
    ) {
        val weight = weightText.toIntOrNull() ?: 68
        val height = heightText.toFloatOrNull() ?: 175f
        viewModelScope.launch {
            updateUserProfileUseCase(fullName, role, aboutMe, weight, height)
            _isEditSheetVisible.value = false
        }
    }
}
