package com.example.grabot.ui.screen.passenger

import android.annotation.SuppressLint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.grabot.model.LocationSearch
import com.example.grabot.ui.composables.MinimalDialog
import com.example.grabot.ui.composables.LocationField
import com.example.grabot.ui.composables.OsmMapView
import com.example.grabot.ui.screen.auth.AuthViewModel

@SuppressLint("DefaultLocale")
@Composable
fun PassengerCreateBookingScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel,
    passengerViewModel: PassengerViewModel
) {
    // States


    val createBookingViewModel: CreateBookingViewModel = viewModel()
    val locationState by createBookingViewModel.locationSearchState.observeAsState(
        LocationSearchState.Idle
    )
    val price = createBookingViewModel.price
    val passengers = createBookingViewModel.passengers


    var showDialog by remember { mutableStateOf(false) }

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
                placeholder = "Pickup point",
                icon = { Icon(Icons.Default.Person, null) },
                onSelect = { value ->
                    createBookingViewModel.onSuggestionfromSelected(value)
                }
            )
            SearchBox(
                value = toDestinationQuery,
                onValueChange = {
                    createBookingViewModel.ontoDestinationQueryChange(it)
                },
                suggestions = toSuggestions,
                placeholder = "Destination",
                icon = { Icon(Icons.Default.LocationOn, null) },
                onSelect = { value ->
                    createBookingViewModel.onSuggestiontoSelected(value)
                }
            )


            val calculateState by createBookingViewModel.calculateBookingState.observeAsState(
                CalculateBookingState.Idle
            )

            when (val result = calculateState) {
                is CalculateBookingState.Success -> {

                    val distance = String.format("%.1f", result.calculated.distance)

                    Text("Distance", fontWeight = FontWeight.SemiBold)
                    Text("${distance} km", modifier = Modifier.padding(bottom = 16.dp))
                }

                else -> {
                    Text("Distance", fontWeight = FontWeight.SemiBold)
                    Text("? miles", modifier = Modifier.padding(bottom = 16.dp))
                }

            }

            Text("Price", fontWeight = FontWeight.SemiBold)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Text("RM ${price.value}", Modifier.weight(1f))

                OutlinedButton(
                    onClick = { if (price.value > 1) price.value-- },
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
                    onClick = { price.value++ },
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
                        onClick = { passengers.value = number },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            if (passengers.value == number) Color.Black else Color(0xFFE0E0E0)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                            .height(40.dp)
                    ) {
                        Text(
                            "${number}",
                            color = if (passengers.value == number) Color.White else Color.Black
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("${passengers.value} people")

            Spacer(modifier = Modifier.height(24.dp))

            // Book Ride Button
            Button(
                onClick = {
                    createBookingViewModel.createBooking()
                    showDialog = true
                },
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

    val createBookingState = createBookingViewModel.createBookingState.observeAsState()

    if (showDialog) {
        when (val result = createBookingState.value) {
            is CreateBookingState.Loading -> {
                MinimalDialog(
                    onDismissRequest = {

                    }
                ) {
                    CircularProgressIndicator()
                }
            }

            is CreateBookingState.Success -> {

                LaunchedEffect(Unit) {
                    navController.navigate("passenger_booking_details/${result.booking.bookId}") {
                        popUpTo("passenger_create_booking") {
                            inclusive = true
                        }
                    }
                }
            }

            is CreateBookingState.Error -> {

                MinimalDialog(
                    onDismissRequest = {
                        showDialog = false
                    }
                ) {

                    Text(
                        text = "Registration Error: ${result.message}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
            }

            else -> {

            }
        }


    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBox(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    suggestions: List<LocationSearch>,
    onSelect: (LocationSearch) -> Unit,
    placeholder: String,
    icon: @Composable (() -> Unit)?
) {

    val isDropDownExpanded = remember {
        mutableStateOf(false)
    }

    ExposedDropdownMenuBox(
        modifier = Modifier.fillMaxWidth(),
        expanded = isDropDownExpanded.value,
        onExpandedChange = { }
    ) {

        LocationField(
            value = value,
            icon = icon,
            placeholder = placeholder,
            modifier = modifier,
            onValueChange = onValueChange,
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
                isDropDownExpanded.value = false
            },
            properties = PopupProperties(
                focusable = false
            )
        ) {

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
                        onSelect(itemcopy.value)
                        isDropDownExpanded.value = false
                    }
                )
            }
        }
    }
}




