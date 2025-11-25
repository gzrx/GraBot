package com.example.grabot.ui.screen.passenger

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.example.grabot.ui.screen.auth.AuthViewModel

@Composable
fun PassengerProfileScreen(
    navController: NavHostController,
    modifier: Modifier,
    authViewModel: AuthViewModel
) {
    Text("profile")
}