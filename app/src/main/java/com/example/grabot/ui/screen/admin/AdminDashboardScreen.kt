package com.example.grabot.ui.screen.admin

import android.app.DatePickerDialog
import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*

data class BookingItem(
    val date: Long,
    val amount: Int,
    val userId: Int,
    val cancelled: Boolean = false
)


val bookingsDummy = listOf(
    BookingItem(System.currentTimeMillis() - 86400000L * 50, 120, 1),
    BookingItem(System.currentTimeMillis() - 86400000L * 40, 100, 2),
    BookingItem(System.currentTimeMillis() - 86400000L * 30, 150, 3),
    BookingItem(System.currentTimeMillis() - 86400000L * 20, 90, 1),
    BookingItem(System.currentTimeMillis() - 86400000L * 10, 130, 2),
    BookingItem(System.currentTimeMillis(), 160, 3)
)


fun aggregateBookings(
    bookings: List<BookingItem>,
    filter: String,
    selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR),
    selectedMonth: Int? = null,
    selectedDay: Long? = null,
    selectedWeek: Int? = null
): List<Pair<String, Int>> {
    val cal = Calendar.getInstance()
    val sdfDay = SimpleDateFormat("dd MMM", Locale.getDefault())
    val sdfMonth = SimpleDateFormat("MMM", Locale.getDefault())
    val daysOfWeek = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    return when (filter) {
        "Day" -> {
            val dayTimestamp = selectedDay ?: System.currentTimeMillis()
            bookings.filter {
                cal.timeInMillis = it.date
                cal.get(Calendar.YEAR) == Calendar.getInstance().apply { timeInMillis = dayTimestamp }.get(Calendar.YEAR) &&
                        cal.get(Calendar.DAY_OF_YEAR) == Calendar.getInstance().apply { timeInMillis = dayTimestamp }.get(Calendar.DAY_OF_YEAR)
            }.map { Pair(sdfDay.format(Date(it.date)), it.amount) }
        }
        "Week" -> {
            if (selectedWeek == null || selectedMonth == null) return emptyList()
            // Compute first day of selected week
            val calWeek = Calendar.getInstance().apply {
                set(Calendar.YEAR, selectedYear)
                set(Calendar.MONTH, selectedMonth)
                set(Calendar.DAY_OF_MONTH, 1)
            }
            val daysInMonth = calWeek.getActualMaximum(Calendar.DAY_OF_MONTH)
            val startDay = ((selectedWeek - 1) * 7) + 1
            val endDay = (startDay + 6).coerceAtMost(daysInMonth)

            (startDay..endDay).map { day ->
                val total = bookings.filter {
                    cal.timeInMillis = it.date
                    cal.get(Calendar.YEAR) == selectedYear &&
                            cal.get(Calendar.MONTH) == selectedMonth &&
                            cal.get(Calendar.DAY_OF_MONTH) == day
                }.sumOf { it.amount }
                val dayName = Calendar.getInstance().apply { set(selectedYear, selectedMonth, day) }
                SimpleDateFormat("EEE dd", Locale.getDefault()).format(dayName.time) to total
            }
        }
        "Month" -> {
            val month = selectedMonth ?: Calendar.getInstance().get(Calendar.MONTH)
            val calMonth = Calendar.getInstance().apply {
                set(Calendar.YEAR, selectedYear)
                set(Calendar.MONTH, month)
            }
            val daysInMonth = calMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
            (1..daysInMonth).map { day ->
                val total = bookings.filter {
                    cal.timeInMillis = it.date
                    cal.get(Calendar.YEAR) == selectedYear &&
                            cal.get(Calendar.MONTH) == month &&
                            cal.get(Calendar.DAY_OF_MONTH) == day
                }.sumOf { it.amount }
                day.toString() to total
            }
        }
        "Year" -> {
            (0..11).map { month ->
                val monthName = sdfMonth.format(Calendar.getInstance().apply { set(Calendar.MONTH, month); set(Calendar.YEAR, selectedYear) }.time)
                val total = bookings.filter {
                    cal.timeInMillis = it.date
                    cal.get(Calendar.YEAR) == selectedYear &&
                            cal.get(Calendar.MONTH) == month
                }.sumOf { it.amount }
                monthName to total
            }
        }
        else -> emptyList()
    }
}


@Composable
fun AdminDashboardScreen() {
    var selectedFilter by remember { mutableStateOf("Year") }
    var selectedYear by remember { mutableStateOf(Calendar.getInstance().get(Calendar.YEAR)) }
    var selectedMonth by remember { mutableStateOf(Calendar.getInstance().get(Calendar.MONTH)) }
    var selectedDay by remember { mutableStateOf<Long?>(null) }
    var selectedWeek by remember { mutableStateOf(1) }

    val context = LocalContext.current

    // Dynamic Picker
    fun openSecondaryPicker() {
        when (selectedFilter) {
            "Day" -> {
                DatePickerDialog(
                    context,
                    { _, year, month, dayOfMonth ->
                        val cal = Calendar.getInstance()
                        cal.set(year, month, dayOfMonth)
                        selectedYear = year
                        selectedMonth = month
                        selectedDay = cal.timeInMillis
                    },
                    selectedYear,
                    selectedMonth,
                    Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
                ).show()
            }
            "Month" -> {

                DatePickerDialog(
                    context,
                    { _, year, _, _ -> selectedYear = year },
                    selectedYear,
                    0,
                    1
                ).show()


                DatePickerDialog(
                    context,
                    { _, _, month, _ -> selectedMonth = month },
                    selectedYear,
                    selectedMonth,
                    1
                ).show()
            }
            "Year" -> {

                DatePickerDialog(
                    context,
                    { _, year, _, _ -> selectedYear = year },
                    selectedYear,
                    0,
                    1
                ).show()
            }
            "Week" -> {

                DatePickerDialog(
                    context,
                    { _, year, _, _ -> selectedYear = year },
                    selectedYear,
                    0,
                    1
                ).show()
                DatePickerDialog(
                    context,
                    { _, _, month, _ -> selectedMonth = month },
                    selectedYear,
                    selectedMonth,
                    1
                ).show()

                selectedWeek = 1
            }
        }
    }


    val previewText = when (selectedFilter) {
        "Day" -> selectedDay?.let { SimpleDateFormat("dd/MM/yyyy EEE", Locale.getDefault()).format(Date(it)) } ?: ""
        "Week" -> "Week $selectedWeek, ${SimpleDateFormat("MMM yyyy").format(Calendar.getInstance().apply { set(selectedYear, selectedMonth, 1) }.time)}"
        "Month" -> SimpleDateFormat("MMMM yyyy").format(Calendar.getInstance().apply { set(selectedYear, selectedMonth, 1) }.time)
        "Year" -> "$selectedYear"
        else -> ""
    }

    val filteredData by remember(selectedFilter, selectedYear, selectedMonth, selectedDay, selectedWeek) {
        mutableStateOf(aggregateBookings(bookingsDummy, selectedFilter, selectedYear, selectedMonth, selectedDay, selectedWeek))
    }

    val totalBookings = filteredData.sumOf { it.second }
    val avgPrice = if (filteredData.isNotEmpty()) filteredData.sumOf { it.second } / filteredData.size else 0
    val activeUsers = bookingsDummy.map { it.userId }.distinct().count()
    val cancellations = bookingsDummy.count { it.cancelled }
    val prevTotal = totalBookings / 2
    val growthPercent = if (prevTotal != 0) ((totalBookings - prevTotal) * 100 / prevTotal) else 0

    Scaffold(
        containerColor = Color(0xFFF9F9F9),
        bottomBar = { AdminBottomNav() }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color(0xFF1C1C1E))
                Spacer(modifier = Modifier.width(12.dp))
                Text("Dashboard", fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1C1C1E))
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Overview", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color(0xFF3C3C43))
                    Text(previewText, fontWeight = FontWeight.Medium, color = Color(0xFF3C3C43))
                }
                FilterDropdown(selectedFilter) {
                    selectedFilter = it
                    openSecondaryPicker()
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column {
                Row {
                    StatCard("Total Bookings", "$totalBookings", Color(0xFFF2F2F7), Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(12.dp))
                    StatCard("Avg. Booking Price", "RM $avgPrice", Color(0xFFF2F2F7), Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row {
                    StatCard("Active Users", "$activeUsers", Color(0xFFF2F2F7), Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(12.dp))
                    StatCard("Cancellations", "$cancellations", Color(0xFFF2F2F7), Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(15.dp))

            Text("Booking Trends", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1C1C1E))
            Spacer(modifier = Modifier.height(12.dp))

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Bookings", fontWeight = FontWeight.Medium, color = Color(0xFF1C1C1E))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("$totalBookings", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1C1C1E))
                    Text(
                        "Last Period ${if (growthPercent >= 0) "+$growthPercent%" else "$growthPercent%"}",
                        color = Color(0xFF3C3C43),
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    BookingLineChart(filteredData)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C1C1E))
            ) {
                Text("Export to File", fontWeight = FontWeight.SemiBold, color = Color.White)
            }
        }
    }
}



@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AdminDashboardPreview() {
    MaterialTheme {
        AdminDashboardScreen()
    }
}


@Composable
fun BookingLineChart(data: List<Pair<String, Int>>) {
    var selectedPoint by remember { mutableStateOf<Pair<String, Int>?>(null) }

    Box(modifier = Modifier.fillMaxWidth().height(140.dp)) {
        Canvas(modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .pointerInput(true) {
                detectTapGestures { offset ->
                    val stepX = size.width / (data.size - 1)
                    val index = (offset.x / stepX).toInt().coerceIn(0, data.size - 1)
                    selectedPoint = data[index]
                }
            }) {

            if (data.isEmpty()) return@Canvas
            val maxValue = data.maxOf { it.second }.toFloat()
            val stepX = size.width / (data.size - 1)

            for (i in 0 until data.size - 1) {
                val start = Offset(i * stepX, size.height - (data[i].second / maxValue) * size.height)
                val end = Offset((i + 1) * stepX, size.height - (data[i + 1].second / maxValue) * size.height)
                drawLine(brush = Brush.linearGradient(listOf(Color(0xFF1C1C1E), Color(0xFF3C3C43))),
                    start = start, end = end, strokeWidth = 4f, cap = StrokeCap.Round)
            }
        }

        selectedPoint?.let { point ->
            Card(shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.align(Alignment.TopStart).offset(x = 16.dp, y = 0.dp)) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(point.first, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("RM ${point.second}", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, bgColor: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier.height(95.dp).padding(4.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(8.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Text(title, fontSize = 12.sp, color = Color(0xFF3C3C43), fontWeight = FontWeight.SemiBold)
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1C1C1E))
        }
    }
}

@Composable
fun AdminBottomNav() {
    NavigationBar(containerColor = Color.White, tonalElevation = 4.dp) {
        NavigationBarItem(selected = true, onClick = {}, icon = { Icon(Icons.Default.Home, null, tint = Color(0xFF1C1C1E)) }, label = { Text("Home", color = Color(0xFF1C1C1E)) })
        NavigationBarItem(selected = false, onClick = {}, icon = { Icon(Icons.Default.CalendarToday, null, tint = Color(0xFF3C3C43)) }, label = { Text("Bookings", color = Color(0xFF3C3C43)) })
        NavigationBarItem(selected = false, onClick = {}, icon = { Icon(Icons.Default.Person, null, tint = Color(0xFF3C3C43)) }, label = { Text("Users", color = Color(0xFF3C3C43)) })
    }
}

@Composable
fun FilterDropdown(selectedFilter: String, onFilterSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val filters = listOf("Day", "Week", "Month", "Year", "Custom")
    Box {
        Button(onClick = { expanded = true }, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C1C1E))) {
            Text(selectedFilter, color = Color.White, fontSize = 12.sp)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            filters.forEach { filter ->
                DropdownMenuItem(text = { Text(filter) }, onClick = {
                    onFilterSelected(filter)
                    expanded = false
                })
            }
        }
    }
}


