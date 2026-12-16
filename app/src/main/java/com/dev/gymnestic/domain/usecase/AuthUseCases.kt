package com.dev.gymnestic.domain.usecase

import com.dev.gymnestic.domain.model.AuthResult
import com.dev.gymnestic.domain.repository.AuthRepository

class LoginUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(username: String, password: String): AuthResult {
        if (username.isBlank()) {
            return AuthResult.Error("Please enter your username")
        }
        if (password.length < 4) {
            return AuthResult.Error("Please enter your password")
        }
        return repository.login(username.trim(), password)
    }
}

class SignUpUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(username: String, password: String, email: String): AuthResult {
        if (username.isBlank()) {
            return AuthResult.Error("Please enter a username")
        }
        if (password.length < 4) {
            return AuthResult.Error("Password must be at least 4 characters")
        }
        if (email.isBlank() || !email.contains("@")) {
            return AuthResult.Error("Please enter a valid email address")
        }
        return repository.signUp(username.trim(), email.trim(), password)
    }
}
