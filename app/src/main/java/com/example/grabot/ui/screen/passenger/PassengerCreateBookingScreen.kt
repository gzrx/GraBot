package com.example.grabot.ui.screen.passenger

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.grabot.model.Location
import com.example.grabot.model.LocationSearch
import com.example.grabot.ui.screen.auth.AuthViewModel
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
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


    val createBookingViewModel: CreateBookingViewModel = viewModel()
    val locationState by createBookingViewModel.locationSearchState.observeAsState(
        LocationSearchState.Idle
    )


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
            when (val result = locationState) {
                is LocationSearchState.Loading -> {
                    CircularProgressIndicator()
                }

                is LocationSearchState.Error -> {
                    Text(text = result.message)
                }

                is LocationSearchState.Success -> {
                    OsmMapView(
                        fromLocation = createBookingViewModel.fromLocation,
                        toLocation = createBookingViewModel.toLocation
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
                .background(Color.White, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .padding(20.dp)
        ) {


            val fromDestinationQuery by createBookingViewModel.fromDestinationQuery.collectAsState()
            val toDestinationQuery by createBookingViewModel.toDestinationQuery.collectAsState()
            val fromSuggestions by createBookingViewModel.fromSuggestions.collectAsState()
            val toSuggestions by createBookingViewModel.toSuggestions.collectAsState()

            SearchBox(
                value = fromDestinationQuery,
                onValueChange = {
                    createBookingViewModel.onfromDestinationQueryChange(it)
                },
                suggestions = fromSuggestions,
                onSelect = { value ->
                    createBookingViewModel.onSuggestionfromSelected(value)
                    Log.d("booking", "onselect")
                }

            )

            Spacer(modifier = Modifier.height(12.dp))

            SearchBox(
                value = toDestinationQuery,
                onValueChange = {
                    createBookingViewModel.ontoDestinationQueryChange(it)
                },
                suggestions = toSuggestions,
                onSelect = { value ->
                    createBookingViewModel.onSuggestiontoSelected(value)
                    Log.d("booking", "onselect")
                }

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

val defaultLocation = Location(
    id = "UKM",
    name = "UKM",
    latitude = 2.9290, longitude = 101.7801

)

@Composable
fun OsmMapView(fromLocation: Location? = null, toLocation: Location? = null) {

    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        factory = { context ->
            val mapView = MapView(context).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                minZoomLevel = 4.0
                maxZoomLevel = 20.0
                controller.setZoom(18.0)

                overlays.add(ScaleBarOverlay(this))
            }
            mapView
        },
        update = { mapView ->
            val controller = mapView.controller

            // Clear old markers on every update to prevent duplicates
            mapView.overlays.removeAll { it is Marker }

            // Helper to create and add a marker
            fun addMarker(location: Location, title: String) {
                val marker = Marker(mapView).apply {
                    position = GeoPoint(location.latitude, location.longitude)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    this.title = title
                }
                mapView.overlays.add(marker)
            }

            // Add markers if locations exist
            fromLocation?.let { addMarker(it, "From") }
            toLocation?.let { addMarker(it, "To") }

            // Centering logic
            when {
                fromLocation != null && toLocation != null -> {
                    val midLat = (fromLocation.latitude + toLocation.latitude) / 2
                    val midLon = (fromLocation.longitude + toLocation.longitude) / 2
                    controller.setCenter(GeoPoint(midLat, midLon))
                    controller.setZoom(16.0)
                }

                fromLocation != null -> {
                    controller.setCenter(GeoPoint(fromLocation.latitude, fromLocation.longitude))
                    controller.setZoom(18.0)
                }

                toLocation != null -> {
                    controller.setCenter(GeoPoint(toLocation.latitude, toLocation.longitude))
                    controller.setZoom(18.0)
                }

                else -> {
                    controller.setCenter(
                        GeoPoint(defaultLocation.latitude, defaultLocation.longitude)
                    )
                    controller.setZoom(17.0)

                }
            }

            mapView.invalidate()  // Refresh the map to show markers
        }
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBox(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    suggestions: List<LocationSearch>,
    onSelect: (LocationSearch) -> Unit
) {

    val isDropDownExpanded = remember {
        mutableStateOf(false)
    }

    ExposedDropdownMenuBox(
        modifier = Modifier.fillMaxWidth(),
        expanded = isDropDownExpanded.value,
        onExpandedChange = { }
    ) {

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,

            placeholder = { Text("Current Location") },
            modifier = modifier
                .fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        LaunchedEffect(value, suggestions) {
            val shouldExpand = value.isNotBlank() && suggestions.isNotEmpty()
            isDropDownExpanded.value = shouldExpand
        }

        DropdownMenu(
            expanded = isDropDownExpanded.value,
            modifier = Modifier
                .exposedDropdownSize(),
            onDismissRequest = {
                Log.d("booking", "ondismiss")
                isDropDownExpanded.value = false
            }) {

            suggestions.forEach { item ->

                val itemcopy = remember {
                    mutableStateOf(item)
                }

                DropdownMenuItem(
                    text = {
                        Text(
                            text = item.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        )
                    },
                    onClick = {
                        Log.d("booking", "onclick" + item.name)
                        onSelect(itemcopy.value) // here not running
                        isDropDownExpanded.value = false
                    }
                )
            }
        }
    }
}




