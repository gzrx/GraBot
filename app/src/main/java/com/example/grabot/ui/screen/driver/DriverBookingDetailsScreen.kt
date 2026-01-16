package com.example.grabot.ui.screen.driver

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.grabot.model.Booking
import com.example.grabot.ui.composables.LocationField
import com.example.grabot.ui.composables.OsmMapView
import kotlinx.coroutines.delay
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri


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

@SuppressLint("DefaultLocale")
@Composable
fun DriverBookingDetailsScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    driverViewModel: DriverViewModel,
    bookingId: String?
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        while (true) {
            driverViewModel.fetchBooking(bookingId?.ifEmpty { "booking_001" } ?: "booking_001")
            delay(5_000)
        }
    }

    val bookingState = driverViewModel.bookingState.observeAsState()
    val stableBooking = remember { mutableStateOf<Booking?>(null) }

    LaunchedEffect(bookingState.value) {
        val current = bookingState.value
        if (current is BookingState.Success) {
            val newBooking = current.booking
            if (stableBooking.value != newBooking) {
                stableBooking.value = newBooking
                Log.d("DriverBooking", "Booking updated $newBooking")
            }
        } else if (current is BookingState.Error) {
            Log.e("DriverBooking", "Error fetching booking: ${current.message}")
        }
    }


    Column(
        modifier = modifier
            .fillMaxSize()
//            .background(Color(0xFFF7F7F7))
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // --- Map Section ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(Color(0xFFEFEFEF))
        ) {
            stableBooking.value?.let { booking ->
                OsmMapView(
                    fromLocation = booking.fromLocation,
                    toLocation = booking.toLocation,
                    driverLocation = booking.driverLocation
                )
            } ?: OsmMapView()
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

            // Pickup/Dropoff Fields
            stableBooking.value?.let { booking ->
                LocationField(
                    value = booking.fromLocation?.name ?: "Loading...",
                    icon = { Icon(Icons.Default.Person, null, tint = Color.Black) },
                    enabled = false
                )
                LocationField(
                    value = booking.toLocation?.name ?: "Loading...",
                    icon = { Icon(Icons.Default.LocationOn, null, tint = Color.Red) },
                    enabled = false
                )
            } ?: run {
                LocationField(
                    value = "...",
                    icon = { Icon(Icons.Default.Person, null, tint = Color.Black) },
                    enabled = false
                )
                LocationField(
                    value = "...",
                    icon = { Icon(Icons.Default.LocationOn, null, tint = Color.Red) },
                    enabled = false
                )
            }

            // Price/Distance Details
            stableBooking.value?.let { booking ->
                DetailRow("Price", "RM ${String.format("%.2f", booking.fare)}")
                DetailRow("Distance", "${String.format("%.1f", booking.distance)} km")
                DetailRow("Passenger", "${booking.passengerCount} people")
            } ?: run {
                DetailRow("Price", "RM ?")
                DetailRow("Distance", "? km")
                DetailRow("Passenger", "? people")
            }
            stableBooking.value?.let { booking ->

                val fromLat = booking.fromLocation?.latitude ?: 0.0
                val fromLng = booking.fromLocation?.longitude ?: 0.0
                val toLat = booking.toLocation?.latitude ?: 0.0
                val toLng = booking.toLocation?.longitude ?: 0.0

                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp) // ruang antara button
                ) {
                    Button(
                        onClick = {
                            val uri = ("https://www.google.com/maps/dir/?api=1" +
                                    "&origin=$fromLat,$fromLng" +
                                    "&destination=$toLat,$toLng" +
                                    "&travelmode=driving").toUri()
                            val intent = Intent(Intent.ACTION_VIEW, uri)
                            context.startActivity(intent)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),

                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Black,
                            contentColor = Color.White
                        )
                    ) {
                        Text(" Google Maps", fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(Modifier.height(10.dp))

                    Button(
                        onClick = {
                            val wazeUri = "waze://?ll=$toLat,$toLng&navigate=yes".toUri()
                            val intent = Intent(Intent.ACTION_VIEW, wazeUri)
                            context.startActivity(intent)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),

                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Black,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Waze", fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            // Map/Navigation Buttons (Removed for this minimalist flow as they aren't needed pre-acceptance)

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(thickness = 1.dp, color = Color(0xFFE0E0E0))
            Spacer(Modifier.height(10.dp))

            // --- Action Buttons (Only for SEARCHING/PENDING_ACCEPTANCE) ---
            stableBooking.value?.let { booking ->
                when (booking.status) {
                    "SEARCHING" -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    driverViewModel.acceptBooking(booking.bookId)
                                    driverViewModel.fetchBooking(booking.bookId)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                border = BorderStroke(2.dp, Color(0xFF4CAF50)), // Green Outline
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF4CAF50) // Green Text
                                )
                            ) {
                                Text("Accept", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                            }

                            // 2. Ignore Button
                            Button(
                                onClick = {
                                    driverViewModel.rejectBooking(booking.bookId)
                                    navController.popBackStack()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFC0C0C0), // Filled Grey
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Ignore", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                            }
                        }
                    }

                    "ACCEPTED" -> {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    driverViewModel.pickupBooking(booking.bookId)
                                    driverViewModel.fetchBooking(booking.bookId)

                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                border = BorderStroke(2.dp, Color(0xFF3921D2)), // Green Outline
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF2427D2) // Green Text
                                )
                            ) {
                                Text("Pickup", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                            }

                        }

                    }

                    "IN_TRANSIT" -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    driverViewModel.dropoffBooking(booking.bookId)
                                    driverViewModel.fetchBooking(booking.bookId)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                border = BorderStroke(2.dp, Color(0xFF3921D2)), // Green Outline
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF2427D2) // Green Text
                                )
                            ) {
                                Text("Drop off", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                            }
                        }


                    }

                    "CANCELED" -> {

                    }

                    "COMPLETED" -> {


                    }

                    else -> {


                    }
                }
            } ?: run {
                if (bookingState.value is BookingState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(16.dp)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}