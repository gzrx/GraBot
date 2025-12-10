package com.example.grabot.ui.screen.passenger

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.grabot.model.Booking
import com.example.grabot.ui.composables.LocationField
import com.example.grabot.ui.composables.OsmMapView
import com.example.grabot.ui.screen.auth.AuthViewModel
import kotlinx.coroutines.delay
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext

@SuppressLint("DefaultLocale")
@Composable
fun PassengerBookingDetailsScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel,
    passengerViewModel: PassengerViewModel,
    bookingId: String?
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {

        while (true) {
            passengerViewModel.fetchBooking(bookingId?.ifEmpty { "booking_001" } ?: "booking_001")
            delay(10_000) // wait for 10 seconds
        }
    }


    val bookingState = passengerViewModel.bookingState.observeAsState()

    val stableBooking = remember { mutableStateOf<Booking?>(null) }

    LaunchedEffect(bookingState.value) {
        val current = bookingState.value
        if (current is BookingState.Success) {
            val newBooking = current.booking
            if (stableBooking.value != newBooking) {
                stableBooking.value = newBooking
                Log.d("booking", "booking updated $newBooking")
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F7F7))
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {


        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(Color(0xFFEFEFEF))
        ) {

            stableBooking.value?.let { booking ->
                OsmMapView(
                    fromLocation = booking.fromLocation,
                    toLocation = booking.toLocation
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

            stableBooking.value?.let { booking ->
                LocationField(
                    value = booking.fromLocation!!.name,
                    icon = { Icon(Icons.Default.Person, null) },
                    enabled = false
                )
                LocationField(
                    value = booking.toLocation!!.name,
                    icon = { Icon(Icons.Default.LocationOn, null) },
                    enabled = false
                )
            } ?: run {
                LocationField(
                    value = "...",
                    icon = { Icon(Icons.Default.Person, null) },
                    enabled = false
                )
                LocationField(
                    value = "...",
                    icon = { Icon(Icons.Default.LocationOn, null) },
                    enabled = false
                )
            }

            stableBooking.value?.let { booking ->
                DetailRow("Price", "RM ${booking.fare}")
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
                        val uri = Uri.parse(
                            "https://www.google.com/maps/dir/?api=1" +
                                    "&origin=$fromLat,$fromLng" +
                                    "&destination=$toLat,$toLng" +
                                    "&travelmode=driving"
                        )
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
                    ) ){
                    Text(" Google Maps", fontWeight = FontWeight.SemiBold)
                }

                Spacer(Modifier.height(10.dp))

                Button(
                    onClick = {
                        val wazeUri = Uri.parse("waze://?ll=$toLat,$toLng&navigate=yes")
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
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(thickness = 1.dp, color = Color(0xFFE0E0E0))
            Spacer(Modifier.height(10.dp))

            stableBooking.value?.let { booking ->
                when (booking.status) {
                    "SEARCHING" -> {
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
                            onClick = { passengerViewModel.canceledBooking(booking.bookId) },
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

                    "ACCEPTED" -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF5F5F5), RoundedCornerShape(14.dp))
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Column(
                                verticalArrangement = Arrangement.Top,
                            ) {
                                Text(
                                    text = "Driver",
                                    fontWeight = FontWeight.Normal,
                                    color = Color.Black,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(65.dp)
                                )

                                Box(
                                    modifier = Modifier
                                        .size(65.dp)
                                        .clip(CircleShape)
                                        .background(Color.LightGray)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(2f)
                            ) {

                                Text(
                                    text = booking.driver?.user?.name ?: "Test Driver",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )

                                Text(
                                    "${booking.driver?.platNumber ?: "ABC123"} | ${booking.driver?.carBrand} ${booking.driver?.model}",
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
                                    "Tel: ${booking.driver?.user?.phone}",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }


                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        OutlinedButton(
                            onClick = { passengerViewModel.canceledBooking(booking.bookId) },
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

                    "CANCELED" -> {
                        OutlinedButton(
                            onClick = { passengerViewModel.canceledBooking(booking.bookId) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            enabled = false,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                disabledContainerColor = Color.LightGray,
                                disabledContentColor = Color.White
                            )
                        ) {
                            Text("Booking Canceled", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    "COMPLETED" -> {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF5F5F5), RoundedCornerShape(14.dp))
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Column(
                                verticalArrangement = Arrangement.Top,
                            ) {
                                Text(
                                    text = "Driver",
                                    fontWeight = FontWeight.Normal,
                                    color = Color.Black,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(65.dp)
                                )

                                Box(
                                    modifier = Modifier
                                        .size(65.dp)
                                        .clip(CircleShape)
                                        .background(Color.LightGray)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(2f)
                            ) {

                                Text(
                                    text = booking.driver?.user?.name ?: "Test Driver",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )

                                Text(
                                    "${booking.driver?.platNumber ?: "ABC123"} | ${booking.driver?.carBrand} ${booking.driver?.model}",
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
                                    "Tel: ${booking.driver?.user?.phone}",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }

                        }

                        OutlinedButton(
                            onClick = { passengerViewModel.canceledBooking(booking.bookId) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            enabled = false,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                disabledContainerColor = Color.LightGray,
                                disabledContentColor = Color.White
                            )
                        ) {
                            Text("Booking Completed", fontWeight = FontWeight.SemiBold)
                        }
                    }

                }
            } ?: run {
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

