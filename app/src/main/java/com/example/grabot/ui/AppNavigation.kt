package com.example.grabot.ui

import android.preference.PreferenceManager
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
import com.example.grabot.ui.screen.passenger.PassengerDashboardScreen
import com.example.grabot.ui.screen.passenger.PassengerPager
import com.example.grabot.ui.screen.passenger.PassengerProfileScreen
import com.example.grabot.ui.screen.passenger.PassengerViewModel
import com.example.grabot.ui.screen.passenger.TopDashboardBar
import org.osmdroid.config.Configuration

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {

    val context = LocalContext.current

    // Set up the configuration for OSMdroid (important!)
    // This is generally done once, preferably in your Application class or a setup block.
    // For this example, we'll configure it inside the composable for simplicity,
    // but be aware of potential performance/lifecycle issues if repeated unnecessarily.
    Configuration.getInstance()
        .load(context, PreferenceManager.getDefaultSharedPreferences(context))

    val navController = rememberNavController()



    GlobalVM.authViewModel = viewModel()

    val authViewModel: AuthViewModel = GlobalVM.authViewModel

    val passengerViewModel: PassengerViewModel = viewModel()

    val authState = authViewModel.authState.observeAsState()

    LaunchedEffect(authState.value) {
        if (authState.value is AuthState.Error) {
            navController.navigate("login") {
                popUpTo(0) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
        if (authState.value is AuthState.Idle) {

            Log.d("auth", "go to login")

            navController.navigate("login") {
                popUpTo(0) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
        if (authState.value is AuthState.Success) {
            if ((authState.value as AuthState.Success).user.userRole == "PASSENGER") {
                navController.navigate("passenger") {
                    popUpTo(0) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }else if ((authState.value as AuthState.Success).user.userRole == "DRIVER"){
                navController.navigate("driver") {
                    popUpTo(0) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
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

