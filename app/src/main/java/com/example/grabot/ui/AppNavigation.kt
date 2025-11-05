package com.example.grabot.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.grabot.ui.screen.auth.AuthViewModel
import com.example.grabot.ui.screen.auth.LoginScreen
import com.example.grabot.ui.screen.auth.SignUpScreen

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {

    val navController = rememberNavController()

    val authViewModel: AuthViewModel = viewModel()

    NavHost(navController = navController, startDestination = "login") {


        composable("login") {

            LoginScreen(
                navController = navController,
                modifier = modifier,
                authViewModel = authViewModel
            )

        }

        composable("signup") {

            SignUpScreen(
                navController = navController,
                modifier = modifier,
                authViewModel = authViewModel
            )

        }

        composable("passenger") {



        }


    }

}

