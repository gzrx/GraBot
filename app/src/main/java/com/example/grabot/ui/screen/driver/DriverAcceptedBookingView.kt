package com.example.grabot.ui.screen.driver

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.grabot.ui.screen.auth.AuthViewModel
import com.example.grabot.utils.getElapsedTime

@Composable
fun DriverAcceptedBookingView(
    navController: NavHostController,
    modifier: Modifier,
    authViewModel: AuthViewModel,
    driverViewModel: DriverViewModel
) {
    // toggle between "Active Ride" and "Completed Ride"
    var selectedTab by remember { mutableStateOf("Active") }

    LaunchedEffect(Unit) {
        driverViewModel.fetchAcceptedBookings()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
//            .background(Color(0xFFF8F9FD)) // Light grayish background
            .padding(top = 16.dp)
    ) {
        Text(
            text = "Accepted Ride",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Toggle Buttons (Tab Switcher)
        Row(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .background(Color(0xFFF1F1F1), RoundedCornerShape(12.dp))
                .padding(4.dp)
        ) {
            val tabs = listOf("Active", "Completed")
            tabs.forEach { tab ->
                val isSelected = selectedTab == tab
                Button(
                    onClick = { selectedTab = tab },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) Color(0xFF1A1A1A) else Color.Transparent,
                        contentColor = if (isSelected) Color.White else Color.Gray
                    ),
                    elevation = null
                ) {
                    Text(
                        text = if (tab == "Active") "Active Ride" else "Completed Ride",
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val label = if (selectedTab == "Active") "UPCOMING" else "COMPLETED"
            Text(
                text = label,
                color = Color.LightGray,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Ride List
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            if (selectedTab == "Active") {
                driverViewModel.acceptedBookingListState.bookings.forEach {
                    if (it.status == "ACCEPTED" || it.status == "IN_TRANSIT") {
                        RideCard(
                            name = it.passenger!!.username,
                            phone = it.passenger.user!!.phone,
                            dateTime = getElapsedTime(it.timestamp),
                            price = "RM${it.fare}",
                            pickup = it.fromLocation!!.name,
                            dropoff = it.toLocation!!.name,
                            onDetailClick = {
                                navController.navigate("driver_booking_details/${it.bookId}")
                            },
                            profileImageUrl = it.passenger.user.profileImageUrl
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            } else {
                driverViewModel.acceptedBookingListState.bookings.forEach {
                    if (it.status == "COMPLETED") {
                        RideCard(
                            name = it.passenger!!.username,
                            phone = it.passenger.user!!.phone,
                            dateTime = getElapsedTime(it.timestamp),
                            price = "RM ${it.fare}",
                            pickup = it.fromLocation!!.name,
                            dropoff = it.toLocation!!.name,
                            onDetailClick = {
                                navController.navigate("driver_booking_details/${it.bookId}")
                            },
                            profileImageUrl = it.passenger.user.profileImageUrl
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun RideCard(
    name: String,
    phone: String,
    dateTime: String,
    price: String,
    pickup: String,
    dropoff: String,
    onDetailClick: () -> Unit,
    profileImageUrl: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onDetailClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Profile and Info
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.LightGray)
                ) {
                    AsyncImage(
                        model = "https://128.199.120.76/$profileImageUrl",
                        contentDescription = "Selected Image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = phone, color = Color.Gray, fontSize = 12.sp)
                    }
                    Text(text = dateTime, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color.LightGray
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    LocationRow(iconColor = Color(0xFF4CAF50), text = pickup)
                    Spacer(modifier = Modifier.height(8.dp))
                    LocationRow(iconColor = Color.Black, text = dropoff)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = price, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun LocationRow(iconColor: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(iconColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Star,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(10.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = text, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
    }
}
