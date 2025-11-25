package com.example.grabot.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.example.grabot.ui.screen.auth.AuthViewModel
import com.example.grabot.ui.screen.auth.LoginScreen
import com.example.grabot.ui.screen.auth.SignUpScreen
import com.example.grabot.ui.screen.passenger.PassengerBookingDetailsScreen
import com.example.grabot.ui.screen.passenger.PassengerBookingHistoryScreen
import com.example.grabot.ui.screen.passenger.PassengerCreateBookingScreen
import com.example.grabot.ui.screen.passenger.PassengerDashboardScreen
import com.example.grabot.ui.screen.passenger.PassengerProfileScreen
import com.example.grabot.ui.screen.passenger.PassengerViewModel

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {

    val navController = rememberNavController()

    val authViewModel: AuthViewModel = viewModel()

    val passengerViewModel: PassengerViewModel = viewModel()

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

        navigation(
            startDestination = "passenger_dashboard",
            route = "passenger"
        ) {


            composable("passenger_dashboard") {
                PassengerDashboardScreen(
                    navController = navController,
                    modifier = modifier,
                    authViewModel = authViewModel,
                    passengerViewModel = passengerViewModel
                )
            }

            composable("passenger_profile") {
                PassengerProfileScreen(
                    navController = navController,
                    modifier = modifier,
                    authViewModel = authViewModel
                )
            }

            composable("passenger_booking_history") {
                PassengerBookingHistoryScreen(
                    navController = navController,
                    modifier = modifier,
                    authViewModel = authViewModel,
                    passengerViewModel = passengerViewModel
                )
            }

            composable("passenger_create_booking") {
                PassengerCreateBookingScreen(
                    navController = navController,
                    modifier = modifier,
                    authViewModel = authViewModel,
                    passengerViewModel = passengerViewModel
                )
            }

            composable("passenger_booking_details") {
                PassengerBookingDetailsScreen(
                    navController = navController,
                    modifier = modifier,
                    authViewModel = authViewModel,
                    passengerViewModel = passengerViewModel
                )
            }

        }


    }

}

