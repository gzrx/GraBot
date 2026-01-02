package com.example.grabot.ui.screen.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.example.grabot.model.Booking
import com.example.grabot.ui.screen.auth.AuthViewModel
import java.text.SimpleDateFormat
import java.util.*

// TODO: Unit on data

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminBookingListScreen(
    authViewModel: AuthViewModel,
    navController: NavController,
    adminViewModel: AdminViewModel,
) {
    val state = adminViewModel.bookingListState


    // --- 2. Filter States ---
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("Status") }
    var selectedDateText by remember { mutableStateOf("Date") }

    LaunchedEffect(selectedStatus, selectedDateText) {
        val dateParam = if (selectedDateText == "Date") null else selectedDateText
        val statusParam = if (selectedStatus == "Status") null else selectedStatus
        adminViewModel.refreshBookings(date = dateParam, status = statusParam)
    }

    // --- 3. UI Menu States ---
    var expandedStatusMenu by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    val statusOptions = listOf("SEARCHING", "ACCEPTED", "IN_TRANSIT","COMPLETED","CANCELED")

    // --- 4. Local Search Filtering ---
    // Search is handled locally on the already fetched list for better UX
    val displayList = state.bookings.filter { booking ->
        booking.status.contains(searchQuery, ignoreCase = true)
    }

    // --- 5. Dialogs (Date Picker) ---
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
    Column(
        modifier = Modifier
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
            FilterChip(
                selected = selectedDateText != "Date",
                onClick = { showDatePicker = true },
                label = { Text(selectedDateText) },
                trailingIcon = { Text("⌄") }
            )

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

        // --- 7. Paginated Booking List ---
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            itemsIndexed(displayList) { index, booking ->
                BookingCard(booking = booking, onClick = {
                    navController.navigate("admin_booking_details/${booking.bookId}")
                })

                // Trigger Load Next Page
                if (index >= state.bookings.size - 1 && !state.isLoading && !state.endReached) {
                    val dateParam = if (selectedDateText == "Date") null else selectedDateText
                    val statusParam = if (selectedStatus == "Status") null else selectedStatus
                    adminViewModel.loadNextBookings(date = dateParam, status = statusParam)
                }
            }

            // Progress bar when fetching more data
            if (state.isLoading) {
                item {
                    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(strokeWidth = 2.dp)
                    }
                }
            }

            // Empty State
            if (!state.isLoading && displayList.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No bookings found", color = Color.Gray)
                    }
                }
            }
        }
    }
}


@Composable
fun BookingCard(booking: Booking, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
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
                    Text(
                        text = "Book ID: ${booking.bookId}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(text = booking.status, color = Color.Gray, fontSize = 14.sp)
                }
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
            }
            Spacer(modifier = Modifier.height(16.dp))
            BookingDetailRow("Date", booking.timestamp)
            BookingDetailRow("Price", "${booking.fare}")
            BookingDetailRow("Distance", "${booking.distance}")
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun BookingDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color.Gray)
        Text(text = value, fontWeight = FontWeight.Medium)
    }
}
