package com.dev.gymnestic.data.repository

import com.dev.gymnestic.domain.model.AuthResult
import com.dev.gymnestic.domain.model.AuthUser
import com.dev.gymnestic.domain.repository.AuthRepository
import kotlinx.coroutines.delay

class AuthRepositoryImpl : AuthRepository {

    override suspend fun login(email: String, password: String): AuthResult {
        delay(800) // Simulated API call
        return AuthResult.Success(
            AuthUser(
                id = "usr_01",
                fullName = "Roberto Luigie",
                email = email
            )
        )
    }

    override suspend fun signUp(fullName: String, email: String, password: String): AuthResult {
        delay(800) // Simulated API call
        return AuthResult.Success(
            AuthUser(
                id = "usr_02",
                fullName = fullName,
                email = email
            )
        )
    }
}
