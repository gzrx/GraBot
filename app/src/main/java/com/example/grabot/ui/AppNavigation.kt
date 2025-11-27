package com.example.grabot.ui

import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.grabot.GlobalVM
import com.example.grabot.ui.screen.auth.AuthState
import com.example.grabot.ui.screen.auth.AuthViewModel
import com.example.grabot.ui.screen.auth.LoginScreen
import com.example.grabot.ui.screen.auth.SignUpScreen
import com.example.grabot.ui.screen.passenger.PassengerBookingDetailsScreen
import com.example.grabot.ui.screen.passenger.PassengerBookingHistoryScreen
import com.example.grabot.ui.screen.passenger.PassengerCreateBookingScreen
import com.example.grabot.ui.screen.passenger.PassengerPager
import com.example.grabot.ui.screen.passenger.PassengerViewModel
import com.example.grabot.ui.screen.passenger.TopDashboardBar
import org.osmdroid.config.Configuration

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {

    val context = LocalContext.current

    Configuration.getInstance()
        .load(context, context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))

    val navController = rememberNavController()



    GlobalVM.authViewModel = viewModel()

    val authViewModel: AuthViewModel = GlobalVM.authViewModel

    val passengerViewModel: PassengerViewModel = viewModel()

    val authState = authViewModel.authState.observeAsState()


    LaunchedEffect(authState.value?.let { it::class }) {
        when (val state = authState.value) {
            is AuthState.Error -> {
                navController.navigate("login") {
                    popUpTo(0) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }

            is AuthState.Idle -> {

                Log.d("auth", "go to login")

                navController.navigate("login") {
                    popUpTo(0) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }

            is AuthState.Success -> {
                if (state.user.userRole == "PASSENGER") {
                    navController.navigate("passenger") {
                        popUpTo(0) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                } else if (state.user.userRole == "DRIVER") {
                    navController.navigate("driver") {
                        popUpTo(0) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            }

            AuthState.Loading -> {
            }

            null -> {
            }
        }
    }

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
            startDestination = "passenger_pager",
            route = "passenger"
        ) {

            composable("passenger_pager") {
                PassengerPager(
                    navController = navController,
                    modifier = modifier,
                    authViewModel = authViewModel,
                    passengerViewModel = passengerViewModel
                )
            }

//            composable("passenger_dashboard") {
//                PassengerDashboardScreen(
//                    navController = navController,
//                    modifier = modifier,
//                    authViewModel = authViewModel,
//                    passengerViewModel = passengerViewModel
//                )
//            }
//
//            composable("passenger_profile") {
//                PassengerProfileScreen(
//                    navController = navController,
//                    modifier = modifier,
//                    authViewModel = authViewModel
//                )
//            }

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

            composable(
                route = "passenger_booking_details/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")

                PassengerBookingDetailsScreen(
                    navController = navController,
                    modifier = modifier,
                    authViewModel = authViewModel,
                    passengerViewModel = passengerViewModel,
                    bookingId = id ?: "booking_001"
                )
            }

        }
        navigation(
            startDestination = "driver_dashboard",
            route = "driver"
        ) {
            composable("driver_dashboard") {

                Column(
                    modifier = modifier.padding(16.dp)
                ) {
                    TopDashboardBar(onLogout = { authViewModel.logout() })
                }
                Text(text = "Driver Dashboard")

            }
        }


    }

}

