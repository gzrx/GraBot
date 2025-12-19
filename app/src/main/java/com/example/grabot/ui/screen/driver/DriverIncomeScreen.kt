package com.example.grabot.ui.screen.driver

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.grabot.model.Booking
import com.example.grabot.ui.screen.auth.AuthViewModel
import java.time.LocalDate
import java.time.YearMonth


data class DailyIncome(
    val day: Int,
    val total: Double
)

data class MonthIncome(
    val name: String,
    val income: Double,
    val changePercentage: Int
)


fun parseBookingDate(timestamp: String): LocalDate {
    return LocalDate.parse(timestamp.substring(0, 10))
}


val dummyBookings = listOf(
    Booking(
        bookId = "B001",
        passengerUsername = "user1",
        timestamp = "2025-01-01T10:15:00",
        passengerCount = 1,
        status = "COMPLETED",
        fare = 50f,
        fromLocationId = "L1",
        toLocationId = "L2",
        distance = 5.0f,
        driverUsername = "driver1",
        driver = null,
        passenger = null,
        toLocation = null,
        fromLocation = null
    ),
    Booking(
        bookId = "B002",
        passengerUsername = "user2",
        timestamp = "2025-01-03T12:20:00",
        passengerCount = 2,
        status = "COMPLETED",
        fare = 80f,
        fromLocationId = "L1",
        toLocationId = "L3",
        distance = 8.0f,
        driverUsername = "driver1",
        driver = null,
        passenger = null,
        toLocation = null,
        fromLocation = null
    ),
    Booking(
        bookId = "B003",
        passengerUsername = "user3",
        timestamp = "2025-01-05T09:00:00",
        passengerCount = 1,
        status = "COMPLETED",
        fare = 60f,
        fromLocationId = "L2",
        toLocationId = "L3",
        distance = 4.0f,
        driverUsername = "driver1",
        driver = null,
        passenger = null,
        toLocation = null,
        fromLocation = null
    )
)


fun calculateDailyIncome(
    bookings: List<Booking>,
    month: Int,
    year: Int
): List<DailyIncome> {

    val completedBookings = bookings.filter {
        val date = parseBookingDate(it.timestamp)
        date.monthValue == month &&
                date.year == year &&
                it.status == "COMPLETED"
    }

    val daysInMonth = YearMonth.of(year, month).lengthOfMonth()

    return (1..daysInMonth).map { day ->
        val total = completedBookings
            .filter { parseBookingDate(it.timestamp).dayOfMonth == day }
            .sumOf { it.fare.toDouble() }

        DailyIncome(day, total)
    }
}

fun getMonthlyStats(bookings: List<Booking>, month: Int): Pair<String, Float> {
    val monthBookings = bookings.filter {
        parseBookingDate(it.timestamp).monthValue == month && it.status == "COMPLETED"
    }

    val totalKm = monthBookings.sumOf { it.distance.toDouble() }.toFloat()

    val mostFreqDest = monthBookings.groupingBy { it.toLocationId }
        .eachCount()
        .maxByOrNull { it.value }?.key ?: "N/A"

    return mostFreqDest to totalKm
}


@Composable
fun DriverIncomeScreen(
    navController: NavHostController,
    modifier: Modifier,
    authViewModel: AuthViewModel,
    driverViewModel: DriverViewModel
) {
    var selectedMonth by remember { mutableStateOf(1) }
    val year = 2025

    val months = listOf(
        MonthIncome("January", 101.0, 20),
        MonthIncome("February", 147.0, 45),
        MonthIncome("March", 120.0, 15),
        MonthIncome("April", 90.0, -10),
        MonthIncome("May", 130.0, 5),
        MonthIncome("June", 110.0, -8),
        MonthIncome("July", 140.0, 12),
        MonthIncome("August", 160.0, 18),
        MonthIncome("September", 125.0, -5),
        MonthIncome("October", 135.0, 10),
        MonthIncome("November", 145.0, 22),
        MonthIncome("December", 150.0, 30)
    )


    val dailyIncomeList = calculateDailyIncome(
        bookings = dummyBookings,
        month = selectedMonth,
        year = year
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {

        Text(
            text = "Monthly Income",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.DarkGray,
            modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(months) { month ->
                Card(
                    modifier = Modifier
                        .width(220.dp)
                        .height(120.dp)
                        .clickable { selectedMonth = months.indexOf(month) + 1 }
                        .border(1.dp, Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedMonth == months.indexOf(month) + 1)
                            Color.Gray else Color.LightGray.copy(alpha = 0.4f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(month.name, fontSize = 14.sp)
                        Text("RM ${month.income.toInt()}", fontSize = 20.sp)
                        Text(
                            "${if (month.changePercentage >= 0) "+" else ""}${month.changePercentage}%",
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            "Daily income (${months[selectedMonth - 1].name})",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        DailyIncomeBarChart(dailyIncomeList)

        val (famousDestination, totalKm) = getMonthlyStats(dummyBookings, selectedMonth)

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Monthly Summary", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Famous Destination: $famousDestination")
            Text("Total KM: ${String.format("%.1f", totalKm)} km")
        }
    }
}



@Composable
fun DailyIncomeBarChart(dailyIncome: List<DailyIncome>) {
    val maxIncome = dailyIncome.maxOfOrNull { it.total } ?: 1.0

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(360.dp)
    ) {

        Canvas(modifier = Modifier.matchParentSize()) {
            val rowCount = 5
            val columnWidth = size.width / dailyIncome.size
            val rowHeight = size.height / rowCount

            for (i in 1 until rowCount) {
                drawLine(
                    Color.Gray.copy(alpha = 0.35f),
                    start = androidx.compose.ui.geometry.Offset(0f, rowHeight * i),
                    end = androidx.compose.ui.geometry.Offset(size.width, rowHeight * i),
                    strokeWidth = 1f
                )
            }
        }

        LazyRow(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(dailyIncome) { income ->
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text("RM ${income.total.toInt()}", fontSize = 10.sp)
                    val maxBarHeight = 280.dp
                    val barFraction = (income.total / maxIncome).toFloat().coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .height(maxBarHeight * barFraction)
                            .width(24.dp)
                            .background(
                                Color.Gray,
                                RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                            )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(income.day.toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun DriverIncomeScreenPreview() {
    val navController = androidx.navigation.compose.rememberNavController()
//    DriverIncomeScreen(navController = navController)
}
