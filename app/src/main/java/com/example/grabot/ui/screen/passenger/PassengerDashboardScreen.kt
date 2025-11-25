package com.example.grabot.ui.screen.passenger

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.example.grabot.ui.screen.auth.AuthViewModel

@Composable
fun PassengerDashboardScreen(
    navController: NavHostController,
    modifier: Modifier,
    authViewModel: AuthViewModel
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        TextButton(
            onClick = {
                navController.navigate("passenger_profile")
            }
        ) {
            Text("heelo")
        }
    }

}