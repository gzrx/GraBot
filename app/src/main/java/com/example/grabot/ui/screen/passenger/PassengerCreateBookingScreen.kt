package com.example.grabot.ui.screen.passenger

import android.preference.PreferenceManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavHostController
import com.example.grabot.ui.screen.auth.AuthViewModel
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.ScaleBarOverlay

@Composable
fun PassengerCreateBookingScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel,
    passengerViewModel: PassengerViewModel
) {
    // States
    var currentLocation by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var price by remember { mutableStateOf(4) }
    var passengers by remember { mutableStateOf(1) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F7F7)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {



        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(315.dp)
                .background(Color(0xFFEFEFEF))
        ) {
            OsmMapView()
        }

        Spacer(modifier = Modifier.height(16.dp))


        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .padding(20.dp)
        ) {

            OutlinedTextField(
                value = currentLocation,
                onValueChange = { currentLocation = it },
                placeholder = { Text("Current Location") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = destination,
                onValueChange = { destination = it },
                placeholder = { Text("Destination") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text("Distance", fontWeight = FontWeight.SemiBold)
            Text("0.5 miles", modifier = Modifier.padding(bottom = 16.dp))

            Text("Price", fontWeight = FontWeight.SemiBold)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Text("RM $price", Modifier.weight(1f))

                OutlinedButton(
                    onClick = { if (price > 1) price-- },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.Black),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text("- RM 1")
                }

                OutlinedButton(
                    onClick = { price++ },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.Black),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = Color.Black
                    )
                ) {
                    Text("+ RM 1")
                }
            }

            Text("Passenger", fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                (1..4).forEach { number ->
                    Button(
                        onClick = { passengers = number },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            if (passengers == number) Color.Black else Color(0xFFE0E0E0)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                            .height(40.dp)
                    ) {
                        Text(
                            "$number",
                            color = if (passengers == number) Color.White else Color.Black
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("$passengers people")

            Spacer(modifier = Modifier.height(24.dp))

            // Book Ride Button
            Button(
                onClick = { },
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


@Composable
fun OsmMapView() {


    // Use AndroidView to embed the classic Android View (MapView) into Compose
    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(), // The Box already sets the height to 315.dp
        factory = {
            // 1. Create the MapView
            val mapView = MapView(it).apply {
                setTileSource(TileSourceFactory.MAPNIK) // Choose your tile source
                setMultiTouchControls(true)
                minZoomLevel = 4.0
                maxZoomLevel = 20.0

                val mapController = controller
                mapController.setZoom(19.0)
                val startPoint = GeoPoint(2.9196857, 101.7748198)
                mapController.setCenter(startPoint)

                // 4. Optional: Add a built-in zoom control overlay
                overlays.add(ScaleBarOverlay(this))
            }
            mapView
        },
        // Optional: The update block is called when the composable is recomposed
        update = { mapView ->
            // You can update map properties here if needed based on state changes
        }
    )
}


