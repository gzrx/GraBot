package com.example.grabot.ui.screen.auth

sealed interface AuthState {
    object Idle : AuthState

    object Loading : AuthState

    data class Success(val username: String, val userRole: String) : AuthState

    data class Error(val errorMessage: String) : AuthState
}