package com.example.grabot.ui.screen.auth

import com.example.grabot.model.User

sealed interface AuthState {
    object Idle : AuthState

    object Loading : AuthState

    data class Success(val user: User) : AuthState

    data class Error(val errorMessage: String) : AuthState
}