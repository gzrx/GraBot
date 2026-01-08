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
import com.example.grabot.model.DailyIncome
import com.example.grabot.model.MonthlyStat
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.String

sealed class DriverUpdateState {
    data object Idle : DriverUpdateState()
    data object Loading : DriverUpdateState()

    data class Success(val driver: Driver) : DriverUpdateState()
    data class Error(val message: String) : DriverUpdateState()
}
data class BookingListState(
    val bookings: List<Booking> = emptyList(),
    val isLoading: Boolean = false
)

data class AcceptedBookingListState(
    val bookings: List<Booking> = emptyList(),
    val isLoading: Boolean = false
)

data class IncomeState(
    val isLoading: Boolean = false,
    val dailyData: List<DailyIncome> = emptyList(),
    val monthlyStats: List<MonthlyStat> = emptyList() // Replaced 'hotspots' with 'monthlyStats'
)

sealed class BookingState {
    data object Idle : BookingState()
    data object Loading : BookingState()
    data class Success(val booking: Booking) : BookingState()
    data class Error(val message: String) : BookingState()
}


class DriverViewModel : ViewModel() {

    private val grabotApi = RetrofitInstance.grabotApi

    var bookingListState by mutableStateOf(BookingListState())
        private set

    var acceptedBookingListState by mutableStateOf(AcceptedBookingListState())
        private set

    private val _incomeState = MutableStateFlow(IncomeState())
    val incomeState: StateFlow<IncomeState> = _incomeState

    val driverUpdateState = MutableLiveData<DriverUpdateState>(DriverUpdateState.Idle)

    fun updateDriverDetails(
        driverId: String,
        model: String,
        plate: String,
        color: String,
        carBrand: String
    ) {
        driverUpdateState.value = DriverUpdateState.Loading

        viewModelScope.launch {
            try {
                val updateBody = mapOf(
                    "model" to model,
                    "platNumber" to plate,
                    "carColor" to color,
                    "carBrand" to carBrand
                )

                val response = grabotApi.updateDriverDetails(driverId, updateBody)

                if (response.isSuccessful) {
                    response.body()?.let { res ->
                        driverUpdateState.value = DriverUpdateState.Success(res.driver)

                    }
                } else {
                    if (response.code() == 401 || response.code() == 403) {
                        GlobalVM.authViewModel.logout()
                    }
                    driverUpdateState.value = DriverUpdateState.Error("Failed to update driver: ${response.code()}")
                }

            } catch (e: Exception) {
                driverUpdateState.value = DriverUpdateState.Error(e.message ?: "Network error during update")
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


                bookingListState = bookingListState.copy(isLoading = true)

                val response = grabotApi.getAvailableBooking(
                    maxFare = maxPrice,
                    minFare = minPrice,
                    maxDistance = maxDistance,
                    minDistance = minDistance,
                    maxPassengerCount = maxPassenger
                )

                if (response.isSuccessful) {
                    val bookings = response.body()
                    bookingListState = bookingListState.copy(bookings = bookings ?: emptyList(), isLoading = false)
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

    fun fetchIncome() {
        viewModelScope.launch {
            try {
                _incomeState.value = _incomeState.value.copy(isLoading = true)

                val response = grabotApi.getIncome()

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        // --- FIX IS HERE ---
                        // Use '?: emptyList()' to prevent the crash if body.monthlyStats is null
                        _incomeState.value = _incomeState.value.copy(
                            isLoading = false,
                            dailyData = body.dailyData,
                            monthlyStats = body.monthlyStats
                        )
                    } else {
                        _incomeState.value = _incomeState.value.copy(isLoading = false)
                        Log.e("DriverViewModel", "Empty response body")
                    }
                } else {
                    if (response.code() == 401 || response.code() == 403) {
                        GlobalVM.authViewModel.logout()
                    }
                    _incomeState.value = _incomeState.value.copy(isLoading = false)
                    Log.e("DriverViewModel", "Error: ${response.message()}")
                }

            } catch (e: Exception) {
                _incomeState.value = _incomeState.value.copy(isLoading = false)
                Log.e("DriverViewModel", "Exception: ${e.message}")
            }
        }
    }


    fun fetchAcceptedBookings() {
        viewModelScope.launch {

            try {


                acceptedBookingListState = acceptedBookingListState.copy(isLoading = true)

                val response = grabotApi.getAcceptedBooking()

                if (response.isSuccessful) {
                    val bookings = response.body()
                    acceptedBookingListState = acceptedBookingListState.copy(bookings = bookings ?: emptyList(), isLoading = false)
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

    fun pickupBooking(id: String) {
        viewModelScope.launch {

            try {


                bookingState.value = BookingState.Loading


                val response = grabotApi.pickupBooking(id)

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

    fun dropoffBooking(id: String) {
        viewModelScope.launch {

            try {


                bookingState.value = BookingState.Loading


                val response = grabotApi.dropoffBooking(id)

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


