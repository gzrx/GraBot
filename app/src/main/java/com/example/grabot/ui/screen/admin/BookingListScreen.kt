package com.example.grabot.ui.screen.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.grabot.ui.screen.auth.AuthViewModel
import java.text.SimpleDateFormat
import java.util.*

// Data model for the booking item
data class Booking(
    val id: String,
    val type: String,
    val date: String,
    val price: String,
    val extraInfoLabel: String,
    val extraInfoValue: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminBookingListScreen(
    authViewModel: AuthViewModel,
    navController: NavController
) {
    // --- 1. State for Data ---
    val bookings = remember {
        mutableStateListOf(
            Booking("12345", "To Pickup", "2024-07-26", "RM50.00", "Distance", "5.00 km"),
            Booking("67890", "To Pickup", "2024-07-27", "RM35.00", "Status", "Pending"),
            Booking("11223", "To Pickup", "2024-07-26", "RM40.00", "Status", "Completed"),
            Booking("44556", "To Pickup", "2024-07-28", "RM60.00", "Status", "In Transit")
        )
    }

    // --- 2. State for Filters ---
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("Status") }
    var selectedDateText by remember { mutableStateOf("Date") }

    // --- 3. UI States (Dialogs/Menus) ---
    var expandedStatusMenu by remember { mutableStateOf(false) }
    var showDeleteAlert by remember { mutableStateOf(false) }
    var bookingToDelete by remember { mutableStateOf<Booking?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    val statusOptions = listOf("Pending", "In Transit", "Completed")

    // --- 4. Combined Filtering Logic ---
    val filteredBookings = bookings.filter { booking ->
        val matchesSearch = booking.id.contains(searchQuery, ignoreCase = true) ||
                booking.type.contains(searchQuery, ignoreCase = true)

        val matchesStatus = if (selectedStatus == "Status") true
        else booking.extraInfoValue.equals(selectedStatus, ignoreCase = true)

        val matchesDate = if (selectedDateText == "Date") true
        else booking.date == selectedDateText

        matchesSearch && matchesStatus && matchesDate
    }

    // --- 5. Dialogs ---

    // Delete Confirmation
    if (showDeleteAlert) {
        AlertDialog(
            onDismissRequest = { showDeleteAlert = false },
            title = { Text("Confirm Delete") },
            text = { Text("Are you sure you want to delete booking ID ${bookingToDelete?.id}?") },
            confirmButton = {
                TextButton(onClick = {
                    bookings.remove(bookingToDelete)
                    showDeleteAlert = false
                }) { Text("Delete", color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAlert = false }) { Text("Cancel") }
            }
        )
    }

    // Date Picker
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val date = datePickerState.selectedDateMillis?.let {
                        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(it))
                    } ?: "Date"
                    selectedDateText = date
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // --- 6. Screen Layout ---
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Bookings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack()}) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(Color(0xFFF8F9FA))
                .padding(horizontal = 16.dp)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search bookings", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Text("×", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF1F3F4),
                    unfocusedContainerColor = Color(0xFFF1F3F4),
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Filters Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Date Chip
                FilterChip(
                    selected = selectedDateText != "Date",
                    onClick = { showDatePicker = true },
                    label = { Text(selectedDateText) },
                    trailingIcon = { Text("⌄") }
                )

                // Status Chip + Dropdown
                Box {
                    FilterChip(
                        selected = selectedStatus != "Status",
                        onClick = { expandedStatusMenu = true },
                        label = { Text(selectedStatus) },
                        trailingIcon = { Text("⌄") }
                    )
                    DropdownMenu(
                        expanded = expandedStatusMenu,
                        onDismissRequest = { expandedStatusMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("All Statuses") },
                            onClick = { selectedStatus = "Status"; expandedStatusMenu = false }
                        )
                        statusOptions.forEach { status ->
                            DropdownMenuItem(
                                text = { Text(status) },
                                onClick = { selectedStatus = status; expandedStatusMenu = false }
                            )
                        }
                    }
                }

                // Clear All Button (Only shows if filters are active)
                if (selectedStatus != "Status" || selectedDateText != "Date" || searchQuery.isNotEmpty()) {
                    TextButton(onClick = {
                        searchQuery = ""
                        selectedStatus = "Status"
                        selectedDateText = "Date"
                    }) {
                        Text("Clear All", color = Color.Red, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Booking List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filteredBookings) { booking ->
                    BookingCard(
                        booking = booking,
                        onDeleteClick = {
                            bookingToDelete = booking
                            showDeleteAlert = true
                        }
                    )
                }

                if (filteredBookings.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No bookings found", color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookingCard(booking: Booking, onDeleteClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Book ID: ${booking.id}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(text = booking.type, color = Color.Gray, fontSize = 14.sp)
                }
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
            }
            Spacer(modifier = Modifier.height(16.dp))
            BookingDetailRow("Date", booking.date)
            BookingDetailRow("Price", booking.price)
            BookingDetailRow(booking.extraInfoLabel, booking.extraInfoValue)
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onDeleteClick,
                modifier = Modifier.align(Alignment.End),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5))
            ) {
                Text("Delete", color = Color.White)
            }
        }
    }
}

@Composable
fun BookingDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color.Gray)
        Text(text = value, fontWeight = FontWeight.Medium)
    }
}
