package com.example.grabot.ui.screen.driver

import android.annotation.SuppressLint
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.platform.LocalContext
import com.example.grabot.ui.composables.LocationField
import com.example.grabot.ui.screen.passenger.DetailRow

@SuppressLint("DefaultLocale")
@Composable
fun DriverBookingDetailsScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val GreenAccept = Color(0xFF4CAF50)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F7F7)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // MAP AREA
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .background(Color(0xFFEFEFEF)),
            contentAlignment = Alignment.Center
        ) {
            Text("Map View", color = Color.Gray)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {

            // Apply top padding inside the card, just below the rounded corner
            Spacer(modifier = Modifier.height(20.dp))

            // LOCATION FIELDS
            LocationField(
                value = "Kolej Ibu Zain",
                icon = { Icon(Icons.Default.Person, null) },
                enabled = false
            )
            LocationField(
                value = "Pusanika",
                icon = { Icon(Icons.Default.LocationOn, null) },
                enabled = false
            )

            // STATIC DETAIL ROWS
            DetailRow("Price", "RM 4.00")
            DetailRow("Distance", "3.4 km")
            DetailRow("Passenger", "1 person")

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(thickness = 1.dp, color = Color(0xFFE0E0E0))


        } // End of the white details Column

        // -----------------------------------------------------------------
        // BUTTON SECTION (Moved to the bottom of the main screen Column)
        // -----------------------------------------------------------------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 20.dp)
                .padding(bottom = 1.dp, top = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            OutlinedButton(
                onClick = { /* TODO: Implement later */ },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                border = BorderStroke(2.dp, GreenAccept),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = GreenAccept
                )
            ) {
                Text("Accept", fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.width(11.dp))

            Button(
                onClick = { /* TODO: Implement later */ },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF9E9E9E),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Ignore", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun PreviewDriverBookingDetailsScreen() {
    DriverBookingDetailsScreen(
        navController = NavHostController(LocalContext.current)
    )
}