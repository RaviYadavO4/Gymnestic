package com.dev.gymnestic.domain.repository

import com.dev.gymnestic.domain.model.AuthResult

interface AuthRepository {
    suspend fun login(email: String, password: String): AuthResult
    suspend fun signUp(fullName: String, email: String, password: String): AuthResult
}
