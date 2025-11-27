package com.example.grabot.ui.screen.passenger

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.grabot.ui.composables.GrabotButton
import com.example.grabot.ui.composables.RideRow
import com.example.grabot.ui.screen.auth.AuthViewModel

@Composable
fun PassengerBookingHistoryScreen(
    navController: NavHostController,
    modifier: Modifier,
    authViewModel: AuthViewModel,
    passengerViewModel: PassengerViewModel
) {

    LaunchedEffect(Unit) {
        passengerViewModel.fetchBookings()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {


        GrabotButton(
            onClick = { passengerViewModel.fetchBookings() },
        ) {
            Text("Refresh Booking History")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (passengerViewModel.state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(passengerViewModel.state.bookings) { booking ->
                    RideRow(
                        booking = booking,
                        navController = navController,
                    )
                }
            }
        }
    }
}