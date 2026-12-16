package com.dev.gymnestic.domain.model

data class AuthUser(
    val id: String,
    val fullName: String,
    val email: String
)

sealed class AuthResult {
    data class Success(val user: AuthUser) : AuthResult()
    data class Error(val message: String) : AuthResult()
}
