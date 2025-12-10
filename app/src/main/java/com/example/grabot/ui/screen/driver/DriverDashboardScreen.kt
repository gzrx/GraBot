package com.example.grabot.ui.screen.driver

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.example.grabot.ui.screen.auth.AuthViewModel
import com.example.grabot.ui.screen.passenger.TopDashboardBar

@Composable
fun DriverDashboardScreen(
    navController: NavHostController,
    modifier: Modifier,
    authViewModel: AuthViewModel,
    driverViewModel: DriverViewModel
) {

    LaunchedEffect(Unit) {
        // Fetch listings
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
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "some search filters here",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

            }
        }

        Spacer(modifier = Modifier.height(24.dp))


        Text(
            text = "Rides listings here",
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



                Spacer(modifier = Modifier.height(8.dp))



            }
        }
    }
}