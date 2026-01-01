package com.example.grabot.ui.screen.driver

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.grabot.ui.screen.auth.AuthViewModel
import java.time.YearMonth


data class UIDailyIncome(
    val day: Int,
    val income: Double
)

@Composable
fun DriverIncomeScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel,
    driverViewModel: DriverViewModel
) {
    // Fetch income once
    LaunchedEffect(Unit) {
        driverViewModel.fetchIncome()
    }

    val incomeState by driverViewModel.incomeState.collectAsState()
    val isLoading = incomeState?.isLoading ?: false

    // Selected month (1..12)
    var selectedMonth by remember { mutableStateOf(1) }
    var selectedYear by remember { mutableStateOf(2026) }

    val months = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    // Map API dailyData to include `day`
    val dailyIncomeWithDay = remember(incomeState, selectedMonth) {
        incomeState?.dailyData
            ?.filter { it.date.substring(5, 7).toInt() == selectedMonth }
            ?.map { apiIncome ->
                UIDailyIncome(
                    day = apiIncome.date.substring(8, 10).toInt(),
                    income = apiIncome.income
                )
            } ?: emptyList()
    }

    val hotspots = incomeState?.hotspots ?: emptyList()
    val maxIncome = dailyIncomeWithDay.maxOfOrNull { it.income } ?: 1.0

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

        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            // -------------------------------
            // Month cards with auto scroll
            // -------------------------------
            val listState = rememberLazyListState()

            // Scroll to selectedMonth (latest month) on initial load
            LaunchedEffect(Unit) {
                listState.scrollToItem(selectedMonth - 1)
            }

// 1. Generate the list of months (e.g., last 12 months starting from now)
            val currentMonth = YearMonth.now() // January 2026
            val monthList = remember {
                (0..11).map { currentMonth.minusMonths(it.toLong()) }
            }

            LazyRow(
                state = listState,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(monthList) { yearMonth ->
                    // 2. Filter logic: Match both Year and Month
                    val monthIncome = incomeState?.dailyData
                        ?.filter {
                            // Assumes date format "YYYY-MM-DD"
                            it.date.startsWith(yearMonth.toString())
                        }
                        ?.sumOf { it.income } ?: 0.0

                    val isSelected = selectedMonth == yearMonth.monthValue && selectedYear == yearMonth.year

                    Card(
                        modifier = Modifier
                            .width(220.dp)
                            .height(120.dp)
                            .clickable {
                                selectedMonth = yearMonth.monthValue
                                selectedYear = yearMonth.year
                            }
                            .border(1.dp, Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color.Gray else Color.LightGray.copy(alpha = 0.4f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Displays "JANUARY 2026", "DECEMBER 2025", etc.
                            Text("${yearMonth.month.name} ${yearMonth.year}", fontSize = 14.sp)
                            Text("RM ${String.format("%.2f", monthIncome)}", fontSize = 20.sp)
                            Text("0%", fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // -------------------------------
            // Daily income chart
            // -------------------------------
            Text(
                "Daily income (${months[selectedMonth - 1]})",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            DailyIncomeBarChart(dailyIncomeWithDay, maxIncome)

            Spacer(modifier = Modifier.height(24.dp))

            // -------------------------------
            // Monthly summary
            // -------------------------------
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Monthly Summary", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                val monthHotspot = hotspots.maxByOrNull { it.count }
                Text("Famous Destination: ${monthHotspot?.name ?: "N/A"}")

                // Calculate total KM from hotspots if available
                val totalKm = hotspots.sumOf { it.count * 1.0 } // replace with real distance if API provides
                Text("Total KM: ${String.format("%.1f", totalKm)} km")
            }
        }
    }
}

@Composable
fun DailyIncomeBarChart(dailyIncome: List<UIDailyIncome>, maxIncome: Double) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(360.dp)
    ) {

        Canvas(modifier = Modifier.matchParentSize()) {
            val rowCount = 5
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
                    Text("RM ${income.income.toInt()}", fontSize = 10.sp)
                    val maxBarHeight = 280.dp
                    val barFraction = (income.income / maxIncome).toFloat().coerceIn(0f, 1f)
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
