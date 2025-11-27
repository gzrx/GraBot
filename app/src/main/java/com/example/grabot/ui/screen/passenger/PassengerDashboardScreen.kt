package com.example.grabot.ui.screen.passenger

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.example.grabot.ui.composables.RideRow
import com.example.grabot.ui.screen.auth.AuthViewModel

@Composable
fun PassengerDashboardScreen(
    navController: NavHostController,
    modifier: Modifier,
    authViewModel: AuthViewModel,
    passengerViewModel: PassengerViewModel
) {

    LaunchedEffect(Unit) {
        passengerViewModel.fetchBookings(4)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)

    ) {


        TopDashboardBar(onLogout = { authViewModel.logout() })


        Spacer(modifier = Modifier.height(20.dp))


        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.Transparent // card fully transparent
            ),
            elevation = CardDefaults.cardElevation(0.dp) // remove shadow
        )

        {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = { navController.navigate("passenger_create_booking") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,  // instead of backgroundColor
                        contentColor = Color.White
                    )
                ) {
                    Text("Book New Ride")
                }

            }
        }

        Spacer(modifier = Modifier.height(24.dp))


        Text(
            text = "Recent Rides",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(12.dp))


        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.Transparent // card fully transparent
            ),
            elevation = CardDefaults.cardElevation(0.dp) // remove shadow
        )
        {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState())
            ) {

                passengerViewModel.state.bookings.forEach { ride ->
                    RideRow(ride, navController)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { navController.navigate("passenger_booking_history") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(45.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.LightGray,
                        contentColor = Color.Black
                    )
                ) {
                    Text("View all history")
                }

            }
        }

        Spacer(
            modifier = Modifier.weight(1f)
        )

        Row {
            Button(
                onClick = {navController.navigate("passenger_profile")},
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black
                ),
                border = BorderStroke(1.dp, Color.Black)
            ) {
                Text("Profile")
            }
        }

    }
}

@Composable
fun TopDashboardBar(
    onLogout: () -> Unit
){
    Row(
        verticalAlignment = Alignment.CenterVertically
    ){
        Text(
            text = "GraBot",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier= Modifier.weight(1f))
        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White
            ),
            border = BorderStroke(1.dp, Color.Black),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = "Logout",
                tint = Color.Black
            )
        }
    }

}
