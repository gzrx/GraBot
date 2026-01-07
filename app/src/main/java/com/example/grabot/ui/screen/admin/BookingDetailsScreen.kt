package com.example.grabot.ui.screen.admin


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.grabot.ui.screen.auth.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminBookingDetailsScreen(
    authViewModel: AuthViewModel,
    adminViewModel: AdminViewModel,
    navController: NavController,
    bookId: String
) {
    // 1. Observe the LiveData state
    val bookingState by adminViewModel.singleBookingState.observeAsState(AdminBookingState.Idle)

    // 2. Fetch data on entry
    LaunchedEffect(bookId) {
        adminViewModel.fetchBookingDetails(bookId)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Booking Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        // 3. Handle UI based on state
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val state = bookingState) {
                is AdminBookingState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                is AdminBookingState.Error -> {
                    Text(
                        text = state.message,
                        color = Color.Red,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is AdminBookingState.Success -> {
                    val booking = state.booking

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Book ID: ${booking.bookId}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        // Data rows mapping from the real booking object
                        BookingDetailItem("Date Time", booking.timestamp ?: "N/A")
                        BookingDetailItem("Price (RM)", "RM${booking.fare}")
                        BookingDetailItem("Distance (KM)", "${booking.distance} km")
                        BookingDetailItem("Passenger Count", "${booking.passengerCount}")
                        BookingDetailItem("Passenger ID", booking.passengerUsername ?: "N/A")
                        BookingDetailItem("Pickup Location", booking.fromLocation?.name ?: "Unknown")
                        BookingDetailItem("Destination", booking.toLocation?.name ?: "Unknown")
                        BookingDetailItem("Status", booking.status)
                        BookingDetailItem("Driver ID", booking.driverUsername ?: "Not Assigned")


                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { /* Implement deleteBooking(bookId) in VM */ },
                            modifier = Modifier
                                .align(Alignment.End)
                                .width(120.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                        ) {
                            Text("Delete", color = Color.White)
                        }
                    }
                }
                else -> {}
            }
        }
    }
}
@Composable
fun BookingDetailItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = Color.Gray,
            fontSize = 16.sp
        )
        Text(
            text = value,
            color = Color.Black,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal
        )
    }
}
