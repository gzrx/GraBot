package com.example.grabot.ui.screen.passenger

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grabot.GlobalVM
import com.example.grabot.api.RetrofitInstance
import com.example.grabot.model.Booking
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.launch
import kotlin.String

data class BookingListState(
    val bookings: List<Booking> = emptyList(),
    val isLoading: Boolean = false
)

sealed class BookingState {
    data object Idle : BookingState()
    data object Loading : BookingState()
    data class Success(val booking: Booking) : BookingState()
    data class Error(val message: String) : BookingState()
}


class PassengerViewModel : ViewModel() {

    private val grabotApi = RetrofitInstance.grabotApi

    var state by mutableStateOf(BookingListState())
        private set

    fun fetchBookings(limit: Int? = null) {
        viewModelScope.launch {

            try {


                state = state.copy(isLoading = true)

                val response = grabotApi.getBookingsHistory(limit)

                if (response.isSuccessful) {
                    val bookings = response.body()
                    state = state.copy(bookings = bookings ?: emptyList(), isLoading = false)
                } else {
                    if(response.code() == 401 || response.code() == 403){
                        GlobalVM.authViewModel.logout()
                    }
                    Log.e("PassengerViewModel", "Error fetching bookings: ${response.message()}")
                }
            } catch (e: Exception) {
                Log.e("PassengerViewModel", "Error fetching bookings: ${e.message}")
            }
        }
    }

    var bookingState = MutableLiveData<BookingState>(BookingState.Idle)
        private set

    fun fetchBooking(id: String) {
        viewModelScope.launch {

            try {


                bookingState.value = BookingState.Loading


                val response = grabotApi.getBooking(id)

                if (response.isSuccessful) {
                    val booking = response.body()
                    bookingState.value = BookingState.Success(booking!!)

                } else {



                    val errorMessage = try {
                        val errorJson = response.errorBody()?.string()
                        val obj = Gson().fromJson(errorJson, JsonObject::class.java)
                        obj.get("message")?.asString ?: "Unexpected server error"
                    } catch (_: Exception) {
                        "Unexpected error: ${response.code()}"
                    }

                    bookingState.value = BookingState.Error(errorMessage)
                    Log.e("PassengerViewModel", "Error fetching bookings: ${response.message()}")

                    if(response.code() == 401 || response.code() == 403){
                        GlobalVM.authViewModel.logout()
                    }
                }
            } catch (e: Exception) {
                bookingState.value = BookingState.Error(
                    e.message ?: "Network error occurred"
                )

            }
        }
    }

    fun canceledBooking(id: String) {
        viewModelScope.launch {

            try {


                bookingState.value = BookingState.Loading


                val response = grabotApi.canceledBooking(id)

                if (response.isSuccessful) {
                    val booking = response.body()!!.booking
                    bookingState.value = BookingState.Success(booking)

                } else {

                    if(response.code() == 401 || response.code() == 403){
                        GlobalVM.authViewModel.logout()
                    }

                    val errorMessage = try {
                        val errorJson = response.errorBody()?.string()
                        val obj = Gson().fromJson(errorJson, JsonObject::class.java)
                        obj.get("message")?.asString ?: "Unexpected server error"
                    } catch (_: Exception) {
                        "Unexpected error: ${response.code()}"
                    }

                    bookingState.value = BookingState.Error(errorMessage)
                    Log.e("PassengerViewModel", "Error fetching bookings: ${response.message()}")


                }
            } catch (e: Exception) {
                bookingState.value = BookingState.Error(
                    e.message ?: "Network error occurred"
                )

            }
        }
    }


}


