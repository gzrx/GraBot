package com.example.grabot.ui.screen.passenger

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.grabot.ui.composables.OsmMapView
import com.example.grabot.ui.screen.auth.AuthViewModel

@Composable
fun PassengerBookingDetailsScreen(
    navController: NavHostController,
    modifier: Modifier,
    authViewModel: AuthViewModel,
    passengerViewModel: PassengerViewModel,
    bookingId: String?
) {

    // Booking status: "searching" or "accepted"
    var status by remember { mutableStateOf("ACCEPTED") }

    LaunchedEffect(Unit) {
        passengerViewModel.fetchBooking(bookingId?.ifEmpty { "booking_001" } ?: "booking_001" )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F7F7)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        val bookingState = passengerViewModel.bookingState.observeAsState()

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(315.dp)
                .background(Color(0xFFEFEFEF))
        ) {
            when (val result = bookingState.value) {
                is BookingState.Loading -> {
                    CircularProgressIndicator()
                }

                is BookingState.Error -> {
                    Text(text = result.message)
                }

                is BookingState.Success -> {
                    LaunchedEffect(Unit) {
                        Log.d("booking", "booking ${result.booking}")
                    }
                    OsmMapView(
                        fromLocation = result.booking.fromLocation,
                        toLocation = result.booking.toLocation
                    )
                }

                else -> {
                    OsmMapView()
                }
            }

        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .padding(20.dp)
        ) {

            Text("Current Location", fontWeight = FontWeight.SemiBold)
            when(val result = bookingState.value) {
                is BookingState.Success -> {
                    Text(result.booking.fromLocation!!.name, modifier = Modifier.padding(bottom = 16.dp))
                }
                else -> {
                    Text("KPZ", modifier = Modifier.padding(bottom = 16.dp))
                }
            }


            Text("Destination", fontWeight = FontWeight.SemiBold)
            when(val result = bookingState.value) {
                is BookingState.Success -> {
                    Text(result.booking.toLocation!!.name, modifier = Modifier.padding(bottom = 16.dp))
                }
                else -> {
                    Text("FSSK", modifier = Modifier.padding(bottom = 16.dp))
                }
            }


            Text("Distance", fontWeight = FontWeight.SemiBold)
            when(val result = bookingState.value) {
                is BookingState.Success -> {
                    Text("${result.booking.distance.toString()} km", modifier = Modifier.padding(bottom = 16.dp))
                }
                else -> {
                    Text("0.5 km", modifier = Modifier.padding(bottom = 16.dp))
                }
            }

            Text("Price", fontWeight = FontWeight.SemiBold)
            when(val result = bookingState.value) {
                is BookingState.Success -> {
                    Text("RM ${result.booking.fare}", modifier = Modifier.padding(bottom = 16.dp))
                }
                else -> {
                    Text("RM ?", modifier = Modifier.padding(bottom = 16.dp))
                }
            }


            Text("Passenger", fontWeight = FontWeight.SemiBold)
            when(val result = bookingState.value) {
                is BookingState.Success -> {
                    Text("${result.booking.passengerCount} people", modifier = Modifier.padding(bottom = 24.dp))
                }
                else -> {

                    Text("? people", modifier = Modifier.padding(bottom = 24.dp))
                }
            }

            if (status == "SEARCHING") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .background(Color(0xFFE0E0E0), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Waiting for driver...", fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { status = "cancelled" },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    border = BorderStroke(2.dp, Color.Red),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = Color.Red
                    )
                ) {
                    Text("Cancel Booking")
                }
            } else if (status == "ACCEPTED") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF0F0F0), RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        "Driver Info",
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Black,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Driver details with label bold and value normal
                    Row {
                        Text("Name: ", fontWeight = FontWeight.Bold)
                        Text("John Doe")
                    }
                    Row {
                        Text("Plate Number: ", fontWeight = FontWeight.Bold)
                        Text("ABC1234")
                    }
                    Row {
                        Text("Date & Time: ", fontWeight = FontWeight.Bold)
                        Text("26 Nov 2025, 14:00")
                    }
                    Row {
                        Text("Phone: ", fontWeight = FontWeight.Bold)
                        Text("+60123456789")
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = { status = "CANCELLED" },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        border = BorderStroke(2.dp, Color.Red),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = Color.Red
                        )
                    ) {
                        Text("Cancel Booking")
                    }
                }

            } else if (status == "CANCELLED") {
                Text(
                    "Booking cancelled.",
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Red,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Book Ride Button (fixed)
            if (status == "searching") {
                Button(
                    onClick = { /* maybe trigger searching */ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(Color.Black),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Book Ride", color = Color.White)
                }
            }
        }
    }
}
