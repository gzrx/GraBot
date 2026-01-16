package com.example.grabot.ui.screen.admin


import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.grabot.ui.screen.auth.AuthViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun AdminDashboardScreen(
    authViewModel: AuthViewModel = viewModel(),
    navController: NavController,
    adminViewModel: AdminViewModel = viewModel()
) {
// Replacement State
    var selectedFilter by remember { mutableStateOf("Month") }
    var selectedDate by remember { mutableStateOf(System.currentTimeMillis()) }

    val context = LocalContext.current
    val stats = adminViewModel.dashboardState

// 1. Trigger API call whenever filter OR date changes
    LaunchedEffect(selectedFilter, selectedDate) {
        adminViewModel.fetchDashboardData(selectedFilter, selectedDate)
    }

    var showPicker by remember { mutableStateOf(false) }

    if (showPicker) {
        val calendar = Calendar.getInstance().apply { timeInMillis = selectedDate }

        when (selectedFilter) {
            "Day" -> {
                // NATIVE DATE PICKER FOR DAY
                val datePickerDialog = DatePickerDialog(
                    context,
                    { _, year, month, dayOfMonth ->
                        calendar.set(year, month, dayOfMonth)
                        selectedDate = calendar.timeInMillis
                        showPicker = false
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                )

                // Show it immediately and reset state when dismissed
                DisposableEffect(Unit) {
                    datePickerDialog.show()
                    datePickerDialog.setOnDismissListener { showPicker = false }
                    onDispose { datePickerDialog.dismiss() }
                }
            }

            "Year", "Month" -> {
                // CUSTOM DIALOG FOR YEAR/MONTH
                AlertDialog(
                    onDismissRequest = { showPicker = false },
                    containerColor = Color.White,
                    title = {
                        Text(
                            text = if (selectedFilter == "Year") "Select Year" else "Select Month",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        if (selectedFilter == "Year") {
                            ModernYearPicker(
                                selectedYear = calendar.get(Calendar.YEAR),
                                onYearSelected = { year ->
                                    calendar.set(Calendar.YEAR, year)
                                    selectedDate = calendar.timeInMillis
                                    showPicker = false
                                }
                            )
                        } else {
                            ModernMonthPicker(
                                initialMonth = calendar.get(Calendar.MONTH),
                                initialYear = calendar.get(Calendar.YEAR),
                                onMonthYearSelected = { month, year ->
                                    calendar.set(Calendar.YEAR, year)
                                    calendar.set(Calendar.MONTH, month)
                                    selectedDate = calendar.timeInMillis
                                    showPicker = false
                                }
                            )
                        }
                    },
                    confirmButton = {}, // No confirm needed, selection triggers action
                    dismissButton = {
                        TextButton(onClick = { showPicker = false }) { Text("Close") }
                    }
                )
            }
        }
    }



// Dynamic Preview Text based on granularity
    val previewText = remember(selectedFilter, selectedDate) {
        val date = Date(selectedDate)
        when (selectedFilter) {
            "Day" -> SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(date)
            "Month" -> SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(date)
            "Year" -> SimpleDateFormat("yyyy", Locale.getDefault()).format(date)
            else -> SimpleDateFormat("yyyy", Locale.getDefault()).format(date)
        }
    }

    Scaffold(
//        containerColor = Color(0xFFF9F9F9)
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
//            Spacer(modifier = Modifier.height(16.dp))
//
//            // Header
//            Row(verticalAlignment = Alignment.CenterVertically) {
//                Text("Dashboard", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1C1C1E))
//                Spacer(modifier = Modifier.weight(1f))
//                IconButton(onClick = { authViewModel.logout() }) {
//                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout")
//                }
//            }
//
//            Spacer(modifier = Modifier.height(20.dp))

            // Filter Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Overview", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.Gray)
                    Text(previewText, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
                }
                FilterDropdown(selectedFilter) {
                    selectedFilter = it
                    showPicker = true
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stat Cards Grid
            Column {
                Row {
                    StatCard("Total Bookings", "${stats.totalBookings}", Color(0xFFF2F2F7), Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(12.dp))
                    StatCard("Avg. Price", "RM ${stats.avgPrice}", Color(0xFFF2F2F7), Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row {
                    StatCard("Active Users", "${stats.activeUsers}", Color(0xFFF2F2F7), Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(12.dp))
                    StatCard("Cancellations", "${stats.cancellations}", Color(0xFFFFE5E5), Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Chart Section
            Text("Booking Trends", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1C1C1E))
            Spacer(modifier = Modifier.height(12.dp))

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("${selectedFilter} Revenue", fontWeight = FontWeight.Medium, color = Color.Gray, fontSize = 14.sp)
                    Text("RM ${stats.totalRevenue}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)

                    Spacer(modifier = Modifier.height(20.dp))

                    if (stats.trends.isNotEmpty()) {
                        BookingLineChart(stats.trends)
                    } else {
                        Box(Modifier.height(140.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("No data available for $selectedDate", color = Color.Gray)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            val context = LocalContext.current

            Button(
                onClick = {
                    adminViewModel.downloadReport(
                        context = context,
                        filter = selectedFilter,
                        timestamp = selectedDate
                    )

                    android.widget.Toast.makeText(
                        context,
                        "Downloading Excel report...", // Updated from CSV
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                enabled = !adminViewModel.isDownloading,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
            ) {
                if (adminViewModel.isDownloading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Downloading...")
                } else {
                    Text(
                        text = "Export Report (Excel)", // Updated from CSV
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

        }
    }
}

@Composable
fun ModernMonthPicker(
    initialMonth: Int,
    initialYear: Int,
    onMonthYearSelected: (Int, Int) -> Unit
) {
    var currentYear by remember { mutableIntStateOf(initialYear) }
    var currentMonth by remember { mutableIntStateOf(initialMonth) }
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        // Year Navigation Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { currentYear-- }) {
                Text("<", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "$currentYear",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = { currentYear++ }) {
                Text(">", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Month Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(months.size) { index ->
                val isSelected = (index == currentMonth)

                OutlinedButton(
                    onClick = {
                        currentMonth = index
                        onMonthYearSelected(index, currentYear)
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = if (isSelected) null else BorderStroke(1.dp, Color.LightGray),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        contentColor = if (isSelected) Color.White else Color.Black
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = months[index],
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}
@Composable
fun ModernYearPicker(
    selectedYear: Int,
    onYearSelected: (Int) -> Unit,
    minYear: Int = 2025, // Adjusted to be more relevant
    maxYear: Int = 2026
) {
    val years = (minYear..maxYear).toList()
    val gridState = rememberLazyGridState()

    // Auto-scroll to the selected year when opened
    LaunchedEffect(Unit) {
        val index = years.indexOf(selectedYear).coerceAtLeast(0)
        gridState.scrollToItem(index)
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        state = gridState,
        contentPadding = PaddingValues(2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.height(300.dp)
    ) {
        items(years) { year ->
            val isSelected = year == selectedYear

            OutlinedButton(
                onClick = { onYearSelected(year) },
                shape = RoundedCornerShape(12.dp),
                border = if (isSelected) null else BorderStroke(1.dp, Color.LightGray),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    contentColor = if (isSelected) Color.White else Color.Black
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = year.toString(),
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 14.sp
                )
            }
        }
    }
}
@Composable
fun BookingLineChart(data: List<Pair<String, Int>>) {
    var selectedPoint by remember { mutableStateOf<Pair<String, Int>?>(null) }

    Column {
        Box(modifier = Modifier.fillMaxWidth().height(150.dp)) {
            Canvas(modifier = Modifier.fillMaxSize().pointerInput(data) {
                detectTapGestures { offset ->
                    if (data.size < 2) return@detectTapGestures
                    val stepX = size.width / (data.size - 1)
                    val index = (offset.x / stepX).toInt().coerceIn(0, data.size - 1)
                    selectedPoint = data[index]
                }
            }) {
                if (data.size < 2) return@Canvas
                val maxValue = (data.maxOfOrNull { it.second }?.toFloat() ?: 1f).coerceAtLeast(1f)
                val stepX = size.width / (data.size - 1)

                for (i in 0 until data.size - 1) {
                    val start = Offset(i * stepX, size.height - (data[i].second / maxValue) * size.height)
                    val end = Offset((i + 1) * stepX, size.height - (data[i + 1].second / maxValue) * size.height)

                    drawLine(
                        brush = Brush.linearGradient(listOf(Color.Black, Color.DarkGray)),
                        start = start, end = end, strokeWidth = 6f, cap = StrokeCap.Round
                    )
                }
            }
        }

        // Label for the selected point
        selectedPoint?.let {
            Text(
                text = "${it.first}: RM ${it.second}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp)
            )
        }
    }
}



@Composable
fun StatCard(title: String, value: String, bgColor: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.Center) {
            Text(title, fontSize = 12.sp, color = Color.DarkGray)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        }
    }
}

@Composable
fun FilterDropdown(selectedFilter: String, onFilterSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val filters = listOf("Day", "Month", "Year")
    Box {
        OutlinedButton(onClick = { expanded = true }, shape = RoundedCornerShape(12.dp)) {
            Text(selectedFilter, fontSize = 12.sp, color = Color.Black)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            filters.forEach { filter ->
                DropdownMenuItem(
                    text = { Text(filter) },
                    onClick = {
                        onFilterSelected(filter)
                        expanded = false
                    }
                )
            }
        }
    }
}
