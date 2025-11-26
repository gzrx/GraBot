package com.example.grabot.ui.screen.passenger

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.grabot.ui.composables.OsmMapView
import com.example.grabot.ui.screen.auth.AuthViewModel

@Composable
fun PassengerBookingDetailsScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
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
                .background(
                    Color.White,
                    RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                )
                .padding(20.dp)
        ) {

            when(val result = bookingState.value) {
                is BookingState.Success -> {
                    OutlinedTextField(
                        value = result.booking.fromLocation!!.name,
                        onValueChange = {},
                        leadingIcon = { Icon(Icons.Default.Person, null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = result.booking.toLocation!!.name,
                        onValueChange = {},
                        leadingIcon = { Icon(Icons.Default.LocationOn, null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 20.dp),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
                else -> {
                    OutlinedTextField(
                        value = "KPZ",
                        onValueChange = {},
                        leadingIcon = { Icon(Icons.Default.Person, null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = "FSSK",
                        onValueChange = {},
                        leadingIcon = { Icon(Icons.Default.LocationOn, null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 20.dp),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }

            OutlinedTextField(
                value = "KPZ",
                onValueChange = {},
                leadingIcon = { Icon(Icons.Default.Person, null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = "FSSK",
                onValueChange = {},
                leadingIcon = { Icon(Icons.Default.LocationOn, null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                shape = RoundedCornerShape(14.dp)
            )

            when(val result = bookingState.value) {
                is BookingState.Success -> {
                    DetailRow("Price", "RM ${result.booking.fare}")
                    DetailRow("Distance", "${result.booking.distance} km")
                    DetailRow("Passenger", "${result.booking.passengerCount} people")
                }
                else -> {
                    DetailRow("Price", "RM ?")
                    DetailRow("Distance", "? km")
                    DetailRow("Passenger", "? people")
                }
            }



            Spacer(Modifier.height(10.dp))
            HorizontalDivider(thickness = 1.dp, color = Color(0xFFE0E0E0))
            Spacer(Modifier.height(16.dp))
            if (status == "SEARCHING") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color(0xFFF0F0F0),
                            RoundedCornerShape(14.dp)
                        )
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Searching for driver...",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SearchingDots()
                }

                Spacer(modifier = Modifier.height(20.dp))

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
                    Text("Cancel Booking", fontWeight = FontWeight.SemiBold)
                }
            }

            if (status == "ACCEPTED") {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF5F5F5), RoundedCornerShape(14.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        "Driver",
                        fontWeight = FontWeight.Normal,
                        color = Color.Black,
                        modifier = Modifier.weight(0.7f)
                    )

                    Box(
                        modifier = Modifier
                            .size(55.dp)
                            .clip(CircleShape)
                            .background(Color.LightGray)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(2f)
                    ) {

                        Text(
                            "Afiqah Syafinas",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )

                        Text(
                            "VNF 847 | Silver Merc AMG",
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            "April 3, 2022 | 08:00 AM",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )

                        Text(
                            "Tel: 011-31072155",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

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
                    Text("Cancel Booking", fontWeight = FontWeight.SemiBold)
                }
            }


        }
    }
}

@Composable
fun SearchingDots() {
    val dot1 = rememberInfiniteTransition().animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(600, easing = LinearEasing),
            RepeatMode.Reverse
        )
    )

    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        repeat(3) { index ->
            val alpha = when (index) {
                0 -> dot1.value
                1 -> 1 - dot1.value
                else -> (dot1.value + 0.5f) % 1f
            }
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(Color.Gray.copy(alpha = alpha))
                    .padding(4.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.Normal,
            color = Color.Black,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black
        )
    }
}
