package com.example.grabot.ui.screen.driver

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.grabot.model.Hotspot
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
                    income = apiIncome.income,
                    totalBookings = apiIncome.totalBookings
                )
            } ?: emptyList()
    }

    // Logic to process Monthly Summary
    val currentMonthKey = String.format(Locale.US, "%04d-%02d", selectedYear, selectedMonth)
    val currentMonthStat = remember(incomeState, currentMonthKey) {
        incomeState?.monthlyStats?.find { it.month == currentMonthKey }
    }


    val maxIncome = dailyIncomeWithDay.maxOfOrNull { it.income }?.takeIf { it > 0 } ?: 100.0
    val totalMonthlyIncome = currentMonthStat?.totalIncome ?: 0.0
    val totalKm = currentMonthStat?.totalDistance ?: 0.0
    val hotspots = currentMonthStat?.topLocations ?: emptyList()

    // --- MAIN CONTENT ---
    Column(
        modifier = modifier
            .fillMaxSize()
//            .background(BackgroundGray)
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp),
                contentAlignment = Alignment.Center
            ) {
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
                    val isSelected =
                        selectedMonth == yearMonth.monthValue && selectedYear == yearMonth.year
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

            // -------------------------------
            // 2. Chart Section
            // -------------------------------
            var selectedIndex by remember { mutableIntStateOf(0) }
            val options = listOf("Fare", "Total Booking")

            // Dynamically calculate the max value based on the selection to keep the chart scale relevant
            val maxVal = remember(selectedIndex, dailyIncomeWithDay) {
                val max = if (selectedIndex == 0) {
                    dailyIncomeWithDay.maxOfOrNull { it.income } ?: 1.0
                } else {
                    dailyIncomeWithDay.maxOfOrNull { it.totalBookings }?.toDouble() ?: 1.0
                }
                if (max == 0.0) 1.0 else max // Avoid division by zero
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daily Breakdown",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )

                    // Switcher / Toggle
                    Row(
                        modifier = Modifier
                            .height(36.dp)
                            .width(200.dp)
                            .background(Color(0xFFE5E5E5), RoundedCornerShape(8.dp))
                            .padding(2.dp)
                    ) {
                        options.forEachIndexed { index, label ->
                            val isSelected = selectedIndex == index
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) Color.White else Color.Transparent)
                                    .clickable { selectedIndex = index },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isSelected) Color.Black else Color.Gray
                                )
                            }
                        }
                    }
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
                            EmptyStateView()
                        } else {
                            DailyIncomeBarChart(dailyIncomeWithDay, maxVal, selectedIndex)
                        }
                    }
                }
            }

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

                TopLocationCard(
                    hotspots = hotspots,
                    icon = Icons.Default.LocationOn,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.heightIn(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                ){
                    SummaryInfoCard(
                        title = "Total Distance",
                        value = "${String.format("%.1f", totalKm)} km",
                        icon = Icons.Default.Info,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.widthIn(12.dp))
                    SummaryInfoCard(
                        title = "Total Booking",
                        value = "${currentMonthStat?.totalBookings ?: 0}",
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
                text = yearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
                    .uppercase(),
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
fun DailyIncomeBarChart(
    dailyIncome: List<UIDailyIncome>,
    maxVal: Double,
    selectedIndex: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
    ) {
        // Background Grid Lines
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
            contentPadding = PaddingValues(horizontal = 8.dp)
        ) {
            items(dailyIncome) { data ->
                // Choose value based on index
                val displayValue = if (selectedIndex == 0) data.income else data.totalBookings.toDouble()

                // Animate the bar height change for a smooth transition
                val animatedHeightFraction by animateFloatAsState(
                    targetValue = (displayValue / maxVal).toFloat().coerceIn(0.05f, 1f),
                    animationSpec = tween(durationMillis = 500),
                    label = "BarHeight"
                )

                Column(
                    modifier = Modifier.fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .width(32.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (selectedIndex == 0) "RM${displayValue.toInt()}" else "${displayValue.toInt()}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextGray,
                                softWrap = false, // Prevents wrapping to a new line
                                modifier = Modifier
                                    .wrapContentWidth(unbounded = true, align = Alignment.CenterHorizontally) // Allows overflow
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxHeight(animatedHeightFraction)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                BrandGreen,
                                                BrandGreen
                                            )
                                        )
                                    )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = data.day.toString(),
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
fun EmptyStateView() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.LightGray)
            Spacer(modifier = Modifier.height(8.dp))
            Text("No data for this month", color = Color.Gray)
        }
    }
}

@Composable
fun SummaryInfoCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .padding(start = 16.dp)
                    .size(36.dp)
                    .background(BrandGreenLight, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = BrandGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
                Text(title, fontSize = 12.sp, color = TextGray)
                Text(
                    value,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )


        }}
    }
}

@Composable
fun TopLocationCard(hotspots: List<Hotspot>, icon: ImageVector, modifier: Modifier = Modifier) {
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
                modifier = Modifier
                    .size(36.dp)
                    .background(BrandGreenLight, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = BrandGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text("Top Pickup Location", fontSize = 12.sp, color = TextGray)

                // First Hotspot (Index 0)
                hotspots.getOrNull(0)?.let { hotspot ->
                    Text(
                        text = hotspot.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } ?: run {
                    Text(
                        text = "...",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                hotspots.getOrNull(1)?.let { hotspot ->
                    Text(
                        text = hotspot.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                hotspots.getOrNull(2)?.let { hotspot ->
                    Text(
                        text = hotspot.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// =========================================================================
//  DATA CLASSES (These MUST match the server JSON response)
// =========================================================================


data class UIDailyIncome(
    val day: Int,
    val totalBookings: Int,
    val income: Double
)