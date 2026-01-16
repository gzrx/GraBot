package com.example.grabot.ui.screen.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.grabot.model.Booking
import com.example.grabot.ui.screen.auth.AuthViewModel
import com.example.grabot.utils.parseTime
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
//            .background(Color(0xFFF8F9FA))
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
                focusedContainerColor = Color(0x80F1F3F4),
                unfocusedContainerColor = Color(0x80F1F3F4),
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
                        text = "Book ID: ${booking.bookId.take(13)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(text = booking.status, color = Color.Gray, fontSize = 14.sp)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
            }
            Spacer(modifier = Modifier.height(16.dp))
            BookingDetailRow("Date", parseTime(booking.timestamp))
            BookingDetailRow("Price", "RM ${booking.fare}")
            BookingDetailRow("Distance", "${booking.distance} km")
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
