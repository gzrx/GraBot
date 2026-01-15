package com.example.grabot.ui

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.grabot.GlobalVM
import com.example.grabot.service.LocationTrackingService
import com.example.grabot.ui.screen.admin.AdminBookingDetailsScreen
import com.example.grabot.ui.screen.admin.AdminPager
import com.example.grabot.ui.screen.admin.AdminUserDetails
import com.example.grabot.ui.screen.admin.AdminViewModel
import com.example.grabot.ui.screen.auth.AuthState
import com.example.grabot.ui.screen.auth.AuthViewModel
import com.example.grabot.ui.screen.auth.AuthViewModelFactory
import com.example.grabot.ui.screen.auth.LoginScreen
import com.example.grabot.ui.screen.auth.RecoveryScreen
import com.example.grabot.ui.screen.auth.SignUpScreen
import com.example.grabot.ui.screen.auth.UserRepository
import com.example.grabot.ui.screen.driver.DriverAcceptedBookingView
import com.example.grabot.ui.screen.driver.DriverDashboardScreen
import com.example.grabot.ui.screen.driver.DriverViewModel
import com.example.grabot.ui.screen.passenger.PassengerBookingDetailsScreen
import com.example.grabot.ui.screen.passenger.PassengerBookingHistoryScreen
import com.example.grabot.ui.screen.passenger.PassengerCreateBookingScreen
import com.example.grabot.ui.screen.passenger.PassengerPager
import com.example.grabot.ui.screen.passenger.PassengerViewModel
import com.example.grabot.ui.screen.driver.DriverBookingDetailsScreen
import com.example.grabot.ui.screen.driver.DriverIncomeScreen
import com.example.grabot.ui.screen.driver.DriverProfileScreen
import org.osmdroid.config.Configuration

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {

    val context = LocalContext.current

    Configuration.getInstance()
        .load(context, context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))

    val navController = rememberNavController()

    val authVM: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(UserRepository(context))
    )

    GlobalVM.authViewModel = authVM

    val authViewModel: AuthViewModel = GlobalVM.authViewModel

    val passengerViewModel: PassengerViewModel = viewModel()

    val driverViewModel: DriverViewModel = viewModel()

    val adminViewModel: AdminViewModel = viewModel()

    val authState = authViewModel.authState.observeAsState()

    LaunchedEffect(authState.value) {
        when (val state = authState.value) {
            is AuthState.Error, is AuthState.Idle -> {
                navController.navigate("login") {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }

                if (LocationTrackingService.isServiceRunning) {
                    val intent = Intent(context, LocationTrackingService::class.java)
                    context.stopService(intent)
                    LocationTrackingService.isServiceRunning = false
                    Log.i("AppNavigation", "stop Location Service")
                }

            }

            is AuthState.Success -> {

                Log.d("AppNavigation", "User Role: ${state.user}")

                when (state.user.userRole) {
                    "PASSENGER" -> navController.navigate("passenger") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }

                    "DRIVER" -> {
                        if (!LocationTrackingService.isServiceRunning) {
                            val intent = Intent(context, LocationTrackingService::class.java)
                            context.startForegroundService(intent)
                            LocationTrackingService.isServiceRunning = true
                            Log.i("AppNavigation", "start Location Service")
                        }

                        navController.navigate("driver") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true

                    }
                    }

                    "MANAGER" -> navController.navigate("admin") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            else -> Unit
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

        composable("recovery") {
            RecoveryScreen(
                modifier = modifier,
                authViewModel = authViewModel,
                navController = navController,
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
        }

        navigation(
            startDestination = "driver_dashboard",
            route = "driver"
        ) {
            composable("driver_dashboard") {
                DriverDashboardScreen(
                    navController = navController,
                    modifier = modifier,
                    authViewModel = authViewModel,
                    driverViewModel = driverViewModel
                )
            }
            composable(
                route = "driver_booking_details/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")
                DriverBookingDetailsScreen(
                    navController = navController,
                    modifier = modifier,
                    driverViewModel = driverViewModel,
                    bookingId = id ?: "booking_001"
                )
            }
            composable("driver_profile") {
                DriverProfileScreen(
                    navController = navController,
                    modifier = modifier,
                    authViewModel = authViewModel,
                    driverViewModel = driverViewModel
                )
            }
            composable("driver_accepted_booking") {
                DriverAcceptedBookingView(
                    navController = navController,
                    modifier = modifier,
                    authViewModel = authViewModel,
                    driverViewModel = driverViewModel
                )
            }
            composable("driver_income") {
                DriverIncomeScreen(
                    navController = navController,
                    modifier = modifier,
                    authViewModel = authViewModel,
                    driverViewModel = driverViewModel
                )
            }
        }

        navigation(
            startDestination = "admin_pager",
            route = "admin"
        ) {
            composable("admin_pager") {
                AdminPager(
                    navController = navController,
                    authViewModel = authViewModel,
                    adminViewModel = adminViewModel
                )
            }
            composable("admin_booking_details/{id}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")
                AdminBookingDetailsScreen(
                    navController = navController,
                    authViewModel = authViewModel,
                    adminViewModel = adminViewModel,
                    bookId = id ?: "booking_001"

                )

            }
            composable("admin_user_details/{id}") {backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")
                AdminUserDetails(
                    navController = navController,
                    authViewModel = authViewModel,
                    adminViewModel = adminViewModel,
                    userId = id ?: "user_001"
                )
            }
        }
    }
}