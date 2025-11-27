package com.example.grabot.ui.screen.auth

import com.example.grabot.model.User

data class LoginResponse(
    val message: String,
    val user: User
)