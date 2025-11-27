package com.example.grabot.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.grabot.model.Booking
import com.example.grabot.utils.parseTime

@Composable
fun RideRow(
    booking: Booking,
    navController: NavHostController
) {



    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF3F3F3), RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp)
            .clickable(
                onClick = {
                    navController.navigate("passenger_booking_details/${booking.bookId}")
                }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal =  16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = parseTime(booking.timestamp), fontWeight = FontWeight.Bold)

            Text(
                text = booking.status.uppercase(),
                modifier = Modifier
                    .background(
                        color = when (booking.status) {
                            "SEARCHING" -> MaterialTheme.colorScheme.onPrimaryContainer
                            "ACCEPTED" -> MaterialTheme.colorScheme.onPrimaryContainer
                            "IN_TRANSIT" -> MaterialTheme.colorScheme.onPrimaryContainer
                            "CANCELED" -> MaterialTheme.colorScheme.onErrorContainer
                            "COMPLETED" -> MaterialTheme.colorScheme.onSecondaryContainer
                            else -> Color.Red
                        },
                        shape = RoundedCornerShape(7.dp)
                    )
                    .width(80.dp),
                color = when (booking.status) {
                    "SEARCHING" -> MaterialTheme.colorScheme.onPrimary
                    "ACCEPTED" -> MaterialTheme.colorScheme.onPrimary
                    "IN_TRANSIT" -> MaterialTheme.colorScheme.onPrimary
                    "CANCELED" -> MaterialTheme.colorScheme.onError
                    "COMPLETED" -> MaterialTheme.colorScheme.onSecondary
                    else -> Color.Red
                },
                fontSize = 12.sp,
                textAlign = TextAlign.Center

            )

        }
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = Icons.Default.DirectionsCar,
                contentDescription = null,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .size(40.dp)
            )

            Column(

                modifier = Modifier.fillMaxWidth()
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth().fillMaxHeight().padding(end = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(1.dp),
                    verticalAlignment = Alignment.CenterVertically

                ) {
                    Text(
                        text = booking.fromLocation?.name ?: "Unknown Location",
                        color = Color.Gray,
                        modifier = Modifier
                            .weight(1F)
                            .fillMaxHeight(),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 16.sp

                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(16.dp)
                            .size(30.dp)
                    )
                    Text(
                        text = booking.toLocation?.name ?: "Unknown Location",
                        color = Color.Gray,
                        modifier = Modifier.weight(1F)
                            .fillMaxHeight(),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 16.sp
                    )
                }

            }

        }

    }
}