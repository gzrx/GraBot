package com.example.grabot.ui.screen.passenger

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.grabot.model.Booking
import com.example.grabot.ui.composables.GrabotButton
import com.example.grabot.ui.screen.auth.AuthViewModel
import com.example.grabot.utils.TimeParser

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
                    BookingHistoryItem(
                        booking = booking,
                        onClick = {
                            navController.navigate("passenger_booking_details/${booking.bookId}")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BookingHistoryItem(
    booking: Booking,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = onClick
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = TimeParser().parse(booking.timestamp),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = booking.status.uppercase(),
                    style = MaterialTheme.typography.titleSmall,
                    color = when (booking.status) {
                        "completed" -> Color.Green
                        "cancelled" -> Color.Red
                        else -> Color.Gray
                    }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            // From and To Location
            Row (
                modifier = Modifier.fillMaxWidth(),
                //horizontalArrangement = Arrangement.,
                verticalAlignment = Alignment.CenterVertically
            ){
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = null,
                    modifier = Modifier
                        .size(90.dp)
                        .padding(end = 12.dp),
                    tint = Color.Black
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {

                    Text(
                        text = "From    : ${booking.fromLocation?.name ?: booking.fromLocationId}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "To  : ${booking.toLocation?.name ?: booking.toLocationId}",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        "Fare: $${"%.2f".format(booking.fare)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "Distance: ${"%.2f".format(booking.distance)} km",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        "Passengers: ${booking.passengerCount}",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    if (booking.driverUsername != null) {
                        Text(
                            "Driver: ${booking.driverUsername}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}