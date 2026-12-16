package com.dev.gymnestic.data.repository

import com.dev.gymnestic.data.local.SessionManager
import com.dev.gymnestic.domain.model.AuthResult
import com.dev.gymnestic.domain.model.AuthUser
import com.dev.gymnestic.domain.repository.AuthRepository
import kotlinx.coroutines.delay

class AuthRepositoryImpl(
    private val sessionManager: SessionManager
) : AuthRepository {

    override suspend fun login(email: String, password: String): AuthResult {
        delay(600)
        sessionManager.saveLoginSession(email)
        return AuthResult.Success(AuthUser("usr_01", email, email))
    }

    override suspend fun signUp(fullName: String, email: String, password: String): AuthResult {
        delay(600)
        sessionManager.saveLoginSession(fullName)
        return AuthResult.Success(AuthUser("usr_02", fullName, email))
    }
}
