package com.example.grabot.ui.screen.driver

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.grabot.model.Booking
import com.example.grabot.ui.composables.NumberInput
import com.example.grabot.ui.composables.SingleChoiceSegmentedButtons
import com.example.grabot.ui.screen.auth.AuthViewModel
import com.example.grabot.ui.screen.passenger.TopDashboardBar
import kotlinx.coroutines.delay

val PRICE_CONSTRAINTS_RM = 1..100
val DISTANCE_CONSTRAINTS_KM = 0..100

@Composable
fun DriverDashboardScreen(
    navController: NavHostController,
    modifier: Modifier,
    authViewModel: AuthViewModel,
    driverViewModel: DriverViewModel
) {

    var priceRange by remember { mutableStateOf(1..20) }
    var distanceRange by remember { mutableStateOf(0..20) }
    var passengers by remember { mutableIntStateOf(6) }

    LaunchedEffect(Unit) {

        while (true) {
            driverViewModel.fetchAvailableBookings(
                minPrice = priceRange.first,
                maxPrice = priceRange.last,
                minDistance = distanceRange.first,
                maxDistance = distanceRange.last,
                maxPassenger = passengers
            )
            delay(10_000) // wait for 10 seconds
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)

    ) {

        TopDashboardBar(onLogout = { authViewModel.logout() })

        Column( // search filters section
            modifier = Modifier.padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(    // price range filter row
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(8.dp)
            ) {
                Text(
                    text = "Price",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.weight(.5f))
                NumberInput(
                    initialValue = priceRange.first,
                    intRange = PRICE_CONSTRAINTS_RM,
                    visualTransformation = PrefixTransformation("RM "),
                    onValueChange = {
                        priceRange = it..priceRange.last
                        driverViewModel.fetchAvailableBookings(
                            minPrice = priceRange.first,
                            maxPrice = priceRange.last,
                            minDistance = distanceRange.first,
                            maxDistance = distanceRange.last,
                            maxPassenger = passengers
                        )
                    }
                )
                Text(
                    text = "—",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                NumberInput(
                    initialValue = priceRange.last,
                    intRange = PRICE_CONSTRAINTS_RM,
                    visualTransformation = PrefixTransformation("RM "),
                    onValueChange = {
                        priceRange = priceRange.first..it
                        driverViewModel.fetchAvailableBookings(
                            minPrice = priceRange.first,
                            maxPrice = priceRange.last,
                            minDistance = distanceRange.first,
                            maxDistance = distanceRange.last,
                            maxPassenger = passengers
                        )
                    }
                )
            }
            HorizontalDivider()
            Row(    // distance range filter row
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(8.dp)
            ) {
                Text(
                    text = "Price",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.weight(.5f))
                NumberInput(
                    initialValue = distanceRange.first,
                    intRange = DISTANCE_CONSTRAINTS_KM,
                    visualTransformation = SuffixTransformation(" KM"),
                    onValueChange = {
                        distanceRange = it..distanceRange.last
                        driverViewModel.fetchAvailableBookings(
                            minPrice = priceRange.first,
                            maxPrice = priceRange.last,
                            minDistance = distanceRange.first,
                            maxDistance = distanceRange.last,
                            maxPassenger = passengers
                        )
                    }
                )
                Text(
                    text = "—",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                NumberInput(
                    initialValue = distanceRange.last,
                    intRange = DISTANCE_CONSTRAINTS_KM,
                    visualTransformation = SuffixTransformation(" KM"),
                    onValueChange = {
                        distanceRange = distanceRange.first..it
                        driverViewModel.fetchAvailableBookings(
                            minPrice = priceRange.first,
                            maxPrice = priceRange.last,
                            minDistance = distanceRange.first,
                            maxDistance = distanceRange.last,
                            maxPassenger = passengers
                        )
                    }
                )
            }
            HorizontalDivider()
            Row(    // number of passengers filter row
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(8.dp)
            ) {
                Text(
                    text = "Passengers",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.weight(.5f))
                SingleChoiceSegmentedButtons(
                    options = listOf("1", "2", "3", "4","5","6"),
                    selectedIndex = passengers - 1,
                    onOptionSelected = {
                        passengers = it + 1
                        driverViewModel.fetchAvailableBookings(
                            minPrice = priceRange.first,
                            maxPrice = priceRange.last,
                            minDistance = distanceRange.first,
                            maxDistance = distanceRange.last,
                            maxPassenger = passengers
                        )
                    }
                )
            }
            HorizontalDivider()
        }


        Spacer(modifier = Modifier.height(8.dp))


        Card(
            modifier = Modifier.fillMaxWidth().weight(1f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.Transparent // card fully transparent
            ),
            elevation = CardDefaults.cardElevation(0.dp) // remove shadow
        )
        {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
            ) {

                driverViewModel.state.bookings.forEach { booking ->
                    DriverBookingRow(
                        booking,
                        onClick = {
                            navController.navigate("driver_booking_details/${booking.bookId}")
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                driverViewModel.state.bookings.ifEmpty {
                    Text("No rides available")
                }



            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black
                ),
            ) {
                Text("Monthly Income", fontSize = 12.sp)
            }

            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black
                ),
            ) {
                Text("Accepted Ride", fontSize = 12.sp)
            }

            Button(
                onClick = {
                    navController.navigate("driver_profile")
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White
                ),
                border = BorderStroke(1.dp, Color.Black),
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Logout",
                    tint = Color.Black
                )
            }
        }
    }
}

class PrefixTransformation(private val prefix: String) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val out = prefix + text.text

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int = offset + prefix.length
            override fun transformedToOriginal(offset: Int): Int {
                if (offset < prefix.length) return 0
                return offset - prefix.length
            }
        }

        return TransformedText(AnnotatedString(out), offsetMapping)
    }
}

class SuffixTransformation(private val suffix: String) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val result = text + AnnotatedString(suffix)
        val textLength = text.length

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return offset
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset > textLength) return textLength
                return offset
            }
        }

        return TransformedText(result, offsetMapping)
    }
}

@Composable
fun DriverBookingRow(
    booking: Booking,
    onClick: () -> Unit = {}
){
    Row(
        modifier = Modifier.padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.BottomEnd,
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .border(1.dp, Color.Black, CircleShape)
        ) {
            AsyncImage(
                model = "https://128.199.120.76/${booking.passenger!!.user!!.profileImageUrl}",
                contentDescription = "Selected Image",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Column(
            modifier = Modifier
                .weight(12f)
                .padding(start = 16.dp)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceAround,
        ) {

            Row(
                verticalAlignment = Alignment.Bottom
            ) {
                Text(booking.passenger!!.username, fontWeight = FontWeight.Bold)
                Spacer(Modifier.size(8.dp))
                Text("Just now", fontSize = 10.sp)
            }

            Column {
                Text(booking.fromLocation!!.name, overflow = TextOverflow.Ellipsis, maxLines = 1)
                Text(booking.toLocation!!.name, overflow = TextOverflow.Ellipsis, maxLines = 1)
            }

        }

        Button(
            modifier = Modifier.height(40.dp),
            onClick = onClick,
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(0.dp),
            border = BorderStroke(1.dp,Color.Black),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = Color.Black
            )
        ) {
            Text("Details", fontSize = 12.sp)
        }
    }
}
