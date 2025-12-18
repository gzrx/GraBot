package com.example.grabot.ui.screen.driver

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun DriverAcceptedBookingView(navController: NavHostController) {
    // toggle between "Active Ride" and "Completed Ride"
    var selectedTab by remember { mutableStateOf("Active") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FD)) // Light grayish background
            .padding(top = 40.dp)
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
                    Text(text = if (tab == "Active") "Active Ride" else "Completed Ride", fontSize = 14.sp)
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
            // You can add a filter icon here if needed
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
                RideCard(
                    name = "Iman Afiq",
                    phone = "+60-196535285",
                    dateTime = "April 3, 2022 | 8:00 AM",
                    price = "RM 4",
                    pickup = "Kolej Pendeta Za'ba (KPZ)",
                    dropoff = "Fakulti Teknologi Sains & Maklumat (FTSM)",
                    onDetailClick = { /* Navigate */ }
                )
            } else {
                RideCard(
                    name = "Aizek",
                    phone = "+60-19987987",
                    dateTime = "April 2, 2022 | 12:30 PM",
                    price = "RM 4",
                    pickup = "Kolej Pendeta Za'ba (KPZ)",
                    dropoff = "Pusanika",
                    onDetailClick = { /* Navigate */ }
                )
                Spacer(modifier = Modifier.height(16.dp))
                RideCard(
                    name = "Balqis",
                    phone = "+60-17525525",
                    dateTime = "April 1, 2022 | 9:00 AM",
                    price = "RM 7",
                    pickup = "Kolej Pendeta Za'ba (KPZ)",
                    dropoff = "MRT Kajang",
                    onDetailClick = { /* Navigate */ }
                )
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
    onDetailClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
                    // Replace with actual AsyncImage or Painter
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
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.LightGray)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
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
            Icon(Icons.Default.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = text, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DriverAcceptedBookingPreview() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val dummyNavController = androidx.navigation.NavHostController(context)

    MaterialTheme {
        DriverAcceptedBookingView(navController = dummyNavController)
    }
}