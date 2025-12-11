package com.example.grabot.ui.screen.driver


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
import com.example.grabot.model.Driver
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.launch
import kotlin.String

sealed class CarUpdateState {
    data object Idle : CarUpdateState()
    data object Loading : CarUpdateState()

    data class Success(val driver: Driver) : CarUpdateState()
    data class Error(val message: String) : CarUpdateState()
}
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


class DriverViewModel : ViewModel() {

    private val grabotApi = RetrofitInstance.grabotApi

    var state by mutableStateOf(BookingListState())
        private set

    val carUpdateState = MutableLiveData<CarUpdateState>(CarUpdateState.Idle)

    fun updateCarDetails(driverId: String, brand: String, plate: String, color: String) {
        carUpdateState.value = CarUpdateState.Loading

        viewModelScope.launch {
            try {
                // IMPORTANT: Use keys that match your API's expected update body,
                // and the plate number field from your Driver model (`platNumber`).
                val updateBody = mapOf(
                    "carBrand" to brand,
                    "platNumber" to plate, // Use platNumber for consistency
                    "carColor" to color
                )

                val response = grabotApi.updateDriverCarDetails(driverId, updateBody)

                if (response.isSuccessful) {
                    response.body()?.let { updatedDriver ->
                        carUpdateState.value = CarUpdateState.Success(updatedDriver)
                        // NOTE: If you need to update the UI immediately, you'd
                        // manually refresh the User object in AuthViewModel here.
                    }
                } else {
                    if (response.code() == 401 || response.code() == 403) {
                        GlobalVM.authViewModel.logout()
                    }
                    carUpdateState.value = CarUpdateState.Error("Failed to update car: ${response.code()}")
                }

            } catch (e: Exception) {
                carUpdateState.value = CarUpdateState.Error(e.message ?: "Network error during update")
            }
        }
    }
    fun fetchAvailableBookings(
        minPrice: Int? = null,
        maxPrice: Int? = null,
        minDistance: Int? = null,
        maxDistance: Int? = null,
        maxPassenger: Int? = null
    ) {
        viewModelScope.launch {

            try {


                state = state.copy(isLoading = true)

                val response = grabotApi.getAvailableBooking(
                    maxFare = maxPrice,
                    minFare = minPrice,
                    maxDistance = maxDistance,
                    minDistance = minDistance,
                    maxPassengerCount = maxPassenger
                )

                if (response.isSuccessful) {
                    val bookings = response.body()
                    state = state.copy(bookings = bookings ?: emptyList(), isLoading = false)
                } else {
                    if(response.code() == 401 || response.code() == 403){
                        GlobalVM.authViewModel.logout()
                    }
                    Log.e("DriverViewModel", "Error fetching bookings: ${response.message()}")
                }
            } catch (e: Exception) {
                Log.e("DriverViewModel", "Error fetching bookings: ${e.message}")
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
                    Log.e("PassengerViewModel", "Error fetching booking: ${response.message()}")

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

    fun rejectBooking(id: String) {
        viewModelScope.launch {

            try {


                bookingState.value = BookingState.Loading


                val response = grabotApi.rejectBooking(id)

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
                    Log.e("DriverViewModel", "Error reject booking: ${response.message()}")


                }
            } catch (e: Exception) {
                bookingState.value = BookingState.Error(
                    e.message ?: "Network error occurred"
                )

            }
        }
    }

    fun acceptBooking(id: String) {
        viewModelScope.launch {

            try {


                bookingState.value = BookingState.Loading


                val response = grabotApi.acceptBooking(id)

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
                    Log.e("DriverViewModel", "Error accept booking: ${response.message()}")


                }
            } catch (e: Exception) {
                bookingState.value = BookingState.Error(
                    e.message ?: "Network error occurred"
                )

            }
        }
    }


}


