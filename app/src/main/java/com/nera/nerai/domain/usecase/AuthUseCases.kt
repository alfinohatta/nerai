package com.nera.nerai.domain.usecase

import com.nera.nerai.data.model.AuthResponse
import com.nera.nerai.data.repository.AuthRepository

class LoginUseCase(private val authRepository: AuthRepository = AuthRepository()) {
    suspend operator fun invoke(email: String, password: String): Result<AuthResponse> {
        if (email.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Email and password cannot be empty"))
        }
        return authRepository.login(email, password)
    }
}

class RegisterUseCase(private val authRepository: AuthRepository = AuthRepository()) {
    suspend operator fun invoke(fullName: String, email: String, password: String): Result<AuthResponse> {
        if (fullName.isBlank() || email.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("All fields are required for registration"))
        }
        return authRepository.register(fullName, email, password)
    }
}
