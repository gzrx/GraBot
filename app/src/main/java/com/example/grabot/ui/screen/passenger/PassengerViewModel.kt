package com.example.grabot.ui.screen.passenger

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grabot.api.RetrofitInstance
import com.example.grabot.model.Booking
import com.example.grabot.ui.screen.auth.AuthState
import kotlinx.coroutines.launch

data class BookingListState(
    val tasks: List<Booking> = emptyList(),
    val isLoading: Boolean = false
)

class PassengerViewModel : ViewModel() {

    private val grabotApi = RetrofitInstance.grabotApi

    var state by mutableStateOf(BookingListState())
        private set




}