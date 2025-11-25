package com.example.grabot.ui.screen.passenger

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grabot.api.RetrofitInstance
import com.example.grabot.model.Booking
import kotlinx.coroutines.launch

data class BookingListState(
    val bookings: List<Booking> = emptyList(),
    val isLoading: Boolean = false
)

class PassengerViewModel : ViewModel() {

    private val grabotApi = RetrofitInstance.grabotApi

    var state by mutableStateOf(BookingListState())
        private set

    fun fetchBookings(limit: Int? = null) {
        viewModelScope.launch {
            state = state.copy(isLoading = true)

            val response = grabotApi.getBookingsHistory(limit)

            if (response.isSuccessful) {
                val bookings = response.body()
                state = state.copy(bookings = bookings ?: emptyList(), isLoading = false)
            } else {
                Log.e("PassengerViewModel", "Error fetching bookings: ${response.message()}")
            }
        }
    }
}


