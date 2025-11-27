package com.example.grabot.ui.screen.passenger

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grabot.GlobalVM
import com.example.grabot.api.RetrofitInstance
import com.example.grabot.model.Booking
import com.example.grabot.model.BookingCalculate
import com.example.grabot.model.BookingRequest
import com.example.grabot.model.Location
import com.example.grabot.model.LocationSearch
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

sealed class LocationSearchState {
    data object Idle : LocationSearchState()
    data object Loading : LocationSearchState()
    data class Success(val location: Location?) : LocationSearchState()
    data class Error(val message: String) : LocationSearchState()
}

sealed class LocationAutocompleteState {
    data object Idle : LocationAutocompleteState()
    data object Loading : LocationAutocompleteState()
    data object Success : LocationAutocompleteState()
    data class Error(val message: String) : LocationAutocompleteState()
}

sealed class CreateBookingState {
    data object Idle : CreateBookingState()
    data object Loading : CreateBookingState()
    data class Success(val booking : Booking) : CreateBookingState()
    data class Error(val message: String) : CreateBookingState()
}

sealed class CalculateBookingState {
    data object Idle : CalculateBookingState()
    data object Loading : CalculateBookingState()
    data class Success(val calculated: BookingCalculate) : CalculateBookingState()
    data class Error(val message: String) : CalculateBookingState()
}

@OptIn(FlowPreview::class)
class CreateBookingViewModel : ViewModel() {


    val price = mutableStateOf(4)
    var passengers = mutableStateOf(1)

    private var skipNextSearch = false

    private val api = RetrofitInstance.grabotApi

    private val _fromDestinationQuery = MutableStateFlow("")
    val fromDestinationQuery = _fromDestinationQuery.asStateFlow()

    private val _toDestinationQuery = MutableStateFlow("")
    val toDestinationQuery = _toDestinationQuery.asStateFlow()

    var fromLocation by mutableStateOf<Location?>(null)
    var toLocation by mutableStateOf<Location?>(null)

    val fromSuggestions = MutableStateFlow(emptyList<LocationSearch>())
    val toSuggestions = MutableStateFlow(emptyList<LocationSearch>())

    fun onfromDestinationQueryChange(newValue: String) {
        _fromDestinationQuery.value = newValue
    }

    fun ontoDestinationQueryChange(newValue: String) {
        _toDestinationQuery.value = newValue
    }

    init {
        viewModelScope.launch {
            fromDestinationQuery
                .debounce(2000)
                .collectLatest { q ->
                    if (q.isBlank()) {
                        fromSuggestions.value = emptyList()
                    } else {
                        loadSuggestions(q,fromSuggestions)
                        Log.d("booking", "fromLocation query")
                    }
                }

        }
        viewModelScope.launch {
            toDestinationQuery
                .debounce(2000)
                .collectLatest { q ->
                    if (q.isBlank()) {
                        toSuggestions.value = emptyList()
                    } else {
                        loadSuggestions(q,toSuggestions)
                        Log.d("booking", "toLocation query")
                    }
                }
        }

    }

    private val _locationAutocompletehState = MutableLiveData<LocationAutocompleteState>(
        LocationAutocompleteState.Idle)

    private fun loadSuggestions(q: String, suggestions: MutableStateFlow<List<LocationSearch>>) {

        if (skipNextSearch) {
            skipNextSearch = false
            return
        }

        viewModelScope.launch {

            try {


                _locationAutocompletehState.value = LocationAutocompleteState.Loading
                val response = api.getAutocompleteLocation(q)

                if (response.isSuccessful && response.body() != null) {
                    val locations = response.body() ?: emptyList()
                    suggestions.value = locations
                    _locationAutocompletehState.value = LocationAutocompleteState.Success
                } else {

                    if (response.code() == 401 || response.code() == 403) {
                        GlobalVM.authViewModel.logout()
                    }

                    val errorMessage = try {
                        val errorJson = response.errorBody()?.string()
                        val obj = Gson().fromJson(errorJson, JsonObject::class.java)
                        obj.get("message")?.asString ?: "Unexpected server error"
                    } catch (_: Exception) {
                        "Unexpected error: ${response.code()}"
                    }

                    _locationAutocompletehState.value = LocationAutocompleteState.Error(errorMessage)

                }

            } catch (e: Exception) {
                _locationAutocompletehState.value = LocationAutocompleteState.Error(
                    e.message ?: "Network error occurred"
                )
            }

        }
    }

    private val _locationSearchState = MutableLiveData<LocationSearchState>(LocationSearchState.Idle)
    val locationSearchState: LiveData<LocationSearchState> = _locationSearchState

    fun onSuggestionfromSelected(value: LocationSearch) {
        skipNextSearch = true
        _fromDestinationQuery.value = value.name



        viewModelScope.launch {

            try {

                Log.d("booking", "Search Location ${value.id}")


                _locationSearchState.value = LocationSearchState.Loading
                val response = api.getLocation(value.id, value.name)
                Log.d("booking", "Get response ${response.code()}")

                if (response.isSuccessful && response.body() != null) {
                    Log.d("booking", "Get response ${response.body().toString()}")
                    val location = response.body() ?: Location(
                        id="ChIJ23spoz7JzTERTLpGqb9ZAd4",
                        name="Kolej Tun Hussein Onn, Bandar Baru Bangi, Selangor",
                        latitude = 2.9301847, longitude = 101.7796167
                    )
                    fromLocation = location
                    _locationSearchState.value = LocationSearchState.Success(location)
                    Log.d("booking", "Get response ${_locationSearchState.value::class.simpleName}")
                } else {

                    if (response.code() == 401 || response.code() == 403) {
                        GlobalVM.authViewModel.logout()
                    }

                    val errorMessage = try {
                        val errorJson = response.errorBody()?.string()
                        val obj = Gson().fromJson(errorJson, JsonObject::class.java)
                        obj.get("message")?.asString ?: "Unexpected server error"
                    } catch (_: Exception) {
                        "Unexpected error: ${response.code()}"
                    }

                    _locationSearchState.value = LocationSearchState.Error(errorMessage)

                }

            } catch (e: Exception) {
                _locationSearchState.value = LocationSearchState.Error(
                    e.message ?: "Network error occurred"
                )
            }

        }
    }

    fun onSuggestiontoSelected(value: LocationSearch) {
        skipNextSearch = true
        _toDestinationQuery.value = value.name


        viewModelScope.launch {

            try {


                _locationSearchState.value = LocationSearchState.Loading
                val response = api.getLocation(value.id, null)

                if (response.isSuccessful && response.body() != null) {
                    val location = response.body() ?: Location(
                        id="ChIJ23spoz7JzTERTLpGqb9ZAd4",
                        name="Kolej Tun Hussein Onn, Bandar Baru Bangi, Selangor",
                        latitude = 2.9301847, longitude = 101.7796167
                    )
                    toLocation = location
                    _locationSearchState.value = LocationSearchState.Success(location)
                    calculateBooking()
                } else {

                    if (response.code() == 401 || response.code() == 403) {
                        GlobalVM.authViewModel.logout()
                    }

                    val errorMessage = try {
                        val errorJson = response.errorBody()?.string()
                        val obj = Gson().fromJson(errorJson, JsonObject::class.java)
                        obj.get("message")?.asString ?: "Unexpected server error"
                    } catch (_: Exception) {
                        "Unexpected error: ${response.code()}"
                    }

                    _locationSearchState.value = LocationSearchState.Error(errorMessage)

                }

            } catch (e: Exception) {
                _locationSearchState.value = LocationSearchState.Error(
                    e.message ?: "Network error occurred"
                )
            }

        }
    }

    val createBookingState = MutableLiveData<CreateBookingState>(CreateBookingState.Idle)

    fun createBooking() {

        viewModelScope.launch {

            if (fromLocation == null) {
                createBookingState.value = CreateBookingState.Error("Please select a starting location.")
                return@launch
            }

            if (toLocation == null) {
                createBookingState.value = CreateBookingState.Error("Please select a destination.")
                return@launch
            }


            try {
                createBookingState.value = CreateBookingState.Loading

                val bookingRequest = BookingRequest(
                    passengerCount = passengers.value,
                    fromLocationId = fromLocation!!.id,
                    toLocationId = toLocation!!.id,
                    fare = price.value.toDouble()
                )

                val response = api.postBooking(bookingRequest)
                if (response.isSuccessful && response.body() != null) {
                    createBookingState.value = CreateBookingState.Success(response.body()!!.booking)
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

                    createBookingState.value = CreateBookingState.Error(errorMessage)

                }

            } catch (e: Exception) {
                createBookingState.value = CreateBookingState.Error(
                    e.message ?: "Network error occurred"
                )
            }





        }

    }

    val calculateBookingState = MutableLiveData<CalculateBookingState>(CalculateBookingState.Idle)

    fun calculateBooking() {



        viewModelScope.launch {

            if (fromLocation == null) {
                return@launch
            }

            if (toLocation == null) {
                return@launch
            }


            try {
                calculateBookingState.value = CalculateBookingState.Loading

                val response = api.getCalculate(fromLocation!!.id, toLocation!!.id)
                if (response.isSuccessful && response.body() != null) {
                    calculateBookingState.value = CalculateBookingState.Success(response.body()!!)
                    price.value = response.body()!!.recommendedPrice.toInt()
                } else {

                    if (response.code() == 401 || response.code() == 403) {
                        GlobalVM.authViewModel.logout()
                    }

                    val errorMessage = try {
                        val errorJson = response.errorBody()?.string()
                        val obj = Gson().fromJson(errorJson, JsonObject::class.java)
                        obj.get("message")?.asString ?: "Unexpected server error"
                    } catch (_: Exception) {
                        "Unexpected error: ${response.code()}"
                    }

                    calculateBookingState.value = CalculateBookingState.Error(errorMessage)

                }

            } catch (e: Exception) {
                calculateBookingState.value = CalculateBookingState.Error(
                    e.message ?: "Network error occurred"
                )
            }
        }
    }


}
