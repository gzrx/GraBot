package com.example.grabot.ui.screen.driver

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.grabot.ui.screen.auth.AuthViewModel
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

// --- Custom Colors ---
val BrandGreen = Color(0xFF1E1D1D)
val BrandGreenLight = Color(0xFFE5F9EB)
val TextDark = Color(0xFF1C1C1E)
val TextGray = Color(0xFF8E8E93)
val BackgroundGray = Color(0xFFF2F2F7)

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

    // Initialize with current month
    val currentYearMonth = YearMonth.now()
    var selectedMonth by remember { mutableStateOf(currentYearMonth.monthValue) }
    var selectedYear by remember { mutableStateOf(currentYearMonth.year) }

    // Logic to process data for the Chart
    val dailyIncomeWithDay = remember(incomeState, selectedMonth, selectedYear) {
        incomeState?.dailyData
            ?.filter {
                val dateParts = it.date.split("-")
                if (dateParts.size == 3) {
                    val y = dateParts[0].toIntOrNull()
                    val m = dateParts[1].toIntOrNull()
                    y == selectedYear && m == selectedMonth
                } else false
            }
            ?.map { apiIncome ->
                UIDailyIncome(
                    day = apiIncome.date.substring(8, 10).toInt(),
                    income = apiIncome.income
                )
            } ?: emptyList()
    }

    // Logic to process Monthly Summary
    val currentMonthKey = String.format(Locale.US, "%04d-%02d", selectedYear, selectedMonth)
    val currentMonthStat = remember(incomeState, currentMonthKey) {
        incomeState?.monthlyStats?.find { it.month == currentMonthKey }
    }

    val hotspots = currentMonthStat?.hotspots ?: emptyList()
    val maxIncome = dailyIncomeWithDay.maxOfOrNull { it.income }?.takeIf { it > 0 } ?: 100.0
    val totalMonthlyIncome = currentMonthStat?.totalIncome ?: 0.0
    val totalKm = currentMonthStat?.totalDistance ?: 0.0

    // --- MAIN CONTENT ---
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundGray)
            .verticalScroll(rememberScrollState())
    ) {

        // Header Title
        Text(
            text = "Monthly Income",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 16.dp)
        )

        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth().height(400.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = BrandGreen)
            }
        } else {
            // -------------------------------
            // 1. Month Selector (Carousel)
            // -------------------------------
            val listState = rememberLazyListState()
            val monthList = remember { (0..11).map { currentYearMonth.minusMonths(it.toLong()) } }

            LaunchedEffect(Unit) { listState.scrollToItem(0) }

            LazyRow(
                state = listState,
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(monthList) { yearMonth ->
                    val isSelected = selectedMonth == yearMonth.monthValue && selectedYear == yearMonth.year
                    MonthSelectorCard(
                        yearMonth = yearMonth,
                        isSelected = isSelected,
                        incomeState = incomeState,
                        onClick = {
                            selectedMonth = yearMonth.monthValue
                            selectedYear = yearMonth.year
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // -------------------------------
            // 2. Chart Section
            // -------------------------------
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "Daily Breakdown",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Text(
                        text = "Total: RM ${String.format("%.2f", totalMonthlyIncome)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrandGreen
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (dailyIncomeWithDay.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxWidth().height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.LightGray)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("No earnings data for this month", color = Color.Gray)
                                }
                            }
                        } else {
                            DailyIncomeBarChart(dailyIncomeWithDay, maxIncome)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // -------------------------------
            // 3. Summary Section
            // -------------------------------
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "Performance Summary",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Extract Top Hotspot
                val topHotspot = hotspots.firstOrNull()

                Row(Modifier.fillMaxWidth()) {
                    SummaryInfoCard(
                        title = "Top Location",
                        value = topHotspot?.name ?: "Kolej Pendeta Za'ba2", // TODO: Implement hotspot place fetching
                        icon = Icons.Default.LocationOn,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    SummaryInfoCard(
                        title = "Total Distance",
                        value = "${String.format("%.1f", totalKm)} km",
                        icon = Icons.Default.Info,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
@Composable
fun MonthSelectorCard(
    yearMonth: YearMonth,
    isSelected: Boolean,
    incomeState: IncomeState?,
    onClick: () -> Unit
) {
    // FIX: Calculate total manually from dailyData.
    // This ensures consistency: if the bars exist, this total will be correct.
    val monthTotal = remember(incomeState, yearMonth) {
        incomeState?.dailyData?.filter { dailyItem ->
            val parts = dailyItem.date.split("-")
            if (parts.size >= 2) {
                val y = parts[0].toIntOrNull()
                val m = parts[1].toIntOrNull()
                // Check if this daily item belongs to the card's month/year
                y == yearMonth.year && m == yearMonth.monthValue
            } else {
                false
            }
        }?.sumOf { it.income } ?: 0.0
    }

    val backgroundColor = if (isSelected) BrandGreen else Color.White
    val contentColor = if (isSelected) Color.White else TextDark
    val borderColor = if (isSelected) BrandGreen else Color.LightGray.copy(alpha = 0.5f)

    Card(
        modifier = Modifier
            .width(160.dp)
            .height(100.dp)
            .clickable { onClick() }
            .shadow(
                elevation = if (isSelected) 8.dp else 0.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = BrandGreen.copy(alpha = 0.4f)
            ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = yearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault()).uppercase(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (isSelected) Color.White.copy(alpha = 0.9f) else TextGray
            )

            Column {
                Text(
                    text = "RM ${String.format("%.0f", monthTotal)}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
                Text(
                    text = "${yearMonth.year}",
                    fontSize = 12.sp,
                    color = if (isSelected) Color.White.copy(alpha = 0.8f) else TextGray
                )
            }
        }
    }
}

@Composable
fun DailyIncomeBarChart(dailyIncome: List<UIDailyIncome>, maxIncome: Double) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val rowCount = 5
            val rowHeight = size.height / rowCount
            val pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            for (i in 0..rowCount) {
                val y = rowHeight * i
                drawLine(
                    color = Color.LightGray.copy(alpha = 0.5f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 2f,
                    pathEffect = pathEffect
                )
            }
        }

        LazyRow(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 10.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(dailyIncome) { income ->
                val barHeightFraction = (income.income / maxIncome).toFloat().coerceIn(0.02f, 1f)
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .width(28.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (barHeightFraction > 0.15f) {
                                Text(
                                    text = "${income.income.toInt()}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextGray
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight(barHeightFraction)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(Brush.verticalGradient(colors = listOf(BrandGreen, BrandGreen.copy(alpha = 0.7f))))
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = income.day.toString(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark
                    )
                }
            }
        }
    }
}

@Composable
fun SummaryInfoCard(title: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier.size(36.dp).background(BrandGreenLight, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(title, fontSize = 12.sp, color = TextGray)
                Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
            }
        }
    }
}

// =========================================================================
//  DATA CLASSES (These MUST match the server JSON response)
// =========================================================================



data class Hotspot(
    val id: String,
    val name: String?,
    val latitude: Double?,
    val longitude: Double?,
    val count: Int
)

data class UIDailyIncome(
    val day: Int,
    val income: Double
)