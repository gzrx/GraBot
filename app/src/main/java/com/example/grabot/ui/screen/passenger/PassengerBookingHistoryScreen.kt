package com.example.grabot.ui.screen.passenger

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.grabot.model.Booking
import com.example.grabot.ui.screen.auth.AuthViewModel
import com.example.grabot.utils.TimeParser

@Composable
fun PassengerBookingHistoryScreen(
    navController: NavHostController,
    modifier: Modifier,
    authViewModel: AuthViewModel,
    passengerViewModel: PassengerViewModel
) {

    // Fetch bookings when the screen is first composed
    LaunchedEffect(Unit) {
        passengerViewModel.fetchBookings()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(onClick = {
            passengerViewModel.fetchBookings()
        }) {
            Text("Refresh Booking History")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (passengerViewModel.state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(passengerViewModel.state.bookings) { booking ->
                    BookingHistoryItem(booking = booking)
                }
            }
        }
    }
}

@Composable
fun BookingHistoryItem(booking: Booking) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text =  TimeParser().parse(booking.timestamp), style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "From:")
                Text(text = booking.fromLocationId)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "To:")
                Text(text = booking.toLocationId)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row {
                Text("Status: ${booking.status}", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.width(16.dp))
                Text("Fare: $${booking.fare}", style = MaterialTheme.typography.bodyMedium)
            }
            if (booking.driverUsername != null) {
                Text("Driver: ${booking.driverUsername}", style = MaterialTheme.typography.bodySmall)
            }

        }
    }
}

