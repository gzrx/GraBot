package com.example.grabot.ui.screen.admin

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
import com.example.grabot.model.User // Ensure you have a User model
import kotlinx.coroutines.launch

// State for Booking Management
data class AdminBookingListState(
    val bookings: List<Booking> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val endReached: Boolean = false,
    val lastCursor: String? = null // This stores the ID of the last item
)

// State for User Management
// Updated State for User Management
data class UserListState(
    val users: List<User> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val endReached: Boolean = false,
    val lastCursor: String? = null
)

sealed class AdminBookingState {
    data object Idle : AdminBookingState()
    data object Loading : AdminBookingState()
    data class Success(val booking: Booking) : AdminBookingState()
    data class Error(val message: String) : AdminBookingState()
}



class AdminViewModel : ViewModel() {

    private val grabotApi = RetrofitInstance.grabotApi

    // State for observing bookings in the Admin UI
    var bookingListState by mutableStateOf(AdminBookingListState())
        private set

    // State for observing users in the Admin UI
    var userListState by mutableStateOf(UserListState())
        private set
    private val TAG = "AdminViewModel"

    /**
     * Fetches the first page of bookings.
     * Resets the list and the cursor.
     */
    fun refreshBookings(date: String? = null, status: String? = null) {
        Log.d(TAG, "refreshBookings called: date=$date, status=$status")
        viewModelScope.launch {
            bookingListState = bookingListState.copy(isRefreshing = true, error = null, bookings = emptyList())
            fetchBookings(cursor = null, date = date, status = status, isRefresh = true)
        }
    }

    val PAGE_SIZE = 5

    /**
     * Fetches the next page of bookings using the last known cursor.
     */
    fun loadNextBookings(date: String? = null, status: String? = null) {
        // Prevent duplicate calls if already loading or if we reached the end
        if (bookingListState.isLoading || bookingListState.endReached) {
            Log.d(TAG, "loadNextBookings ignored: isLoading=${bookingListState.isLoading}, endReached=${bookingListState.endReached}")
            return
        }

        Log.d(TAG, "loadNextBookings called: lastCursor=${bookingListState.lastCursor}")
        viewModelScope.launch {
            bookingListState = bookingListState.copy(isLoading = true)
            fetchBookings(cursor = bookingListState.lastCursor, date = date, status = status)
        }
    }

    private suspend fun fetchBookings(
        cursor: String?,
        date: String?,
        status: String?,
        isRefresh: Boolean = false
    ) {
        try {
            Log.d(TAG, "API Request: Fetching bookings with cursor [$cursor], limit [$PAGE_SIZE]")

            val response = grabotApi.getAllBookings(
                limit = PAGE_SIZE,
                afterId = cursor,
                date = date,
                status = status
            )

            if (response.isSuccessful) {
                val newBookings = response.body() ?: emptyList()
                Log.d(TAG, "API Success: Received ${newBookings.size} items")

                // If it's a refresh, replace list. If not, append to existing.
                val updatedList = if (isRefresh) newBookings else bookingListState.bookings + newBookings

                val nextCursor = newBookings.lastOrNull()?.bookId
                val isEnd = newBookings.size < PAGE_SIZE

                Log.d(TAG, "State Update: Next cursor set to [$nextCursor], endReached: $isEnd")

                bookingListState = bookingListState.copy(
                    bookings = updatedList,
                    isLoading = false,
                    isRefreshing = false,
                    lastCursor = nextCursor,
                    endReached = isEnd
                )
            } else {
                val errorCode = response.code()
                Log.e(TAG, "API Error: Status Code $errorCode - ${response.errorBody()?.string()}")
                handleAuthError(errorCode)
                bookingListState = bookingListState.copy(
                    isLoading = false,
                    isRefreshing = false,
                    error = "Error: $errorCode"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Network/Processing Exception: ${e.message}", e)
            bookingListState = bookingListState.copy(
                isLoading = false,
                isRefreshing = false,
                error = e.message
            )
        }
    }

    // Inside AdminViewModel class:
    var singleBookingState = MutableLiveData<AdminBookingState>(AdminBookingState.Idle)
        private set

    fun fetchBookingDetails(id: String) {
        viewModelScope.launch {
            singleBookingState.value = AdminBookingState.Loading
            try {
                val response = grabotApi.getBooking(id) // Ensure this exists in your API
                if (response.isSuccessful) {
                    response.body()?.let {
                        singleBookingState.value = AdminBookingState.Success(it)
                    }
                } else {
                    handleAuthError(response.code())
                    singleBookingState.value = AdminBookingState.Error("Failed: ${response.code()}")
                }
            } catch (e: Exception) {
                singleBookingState.value = AdminBookingState.Error(e.message ?: "Network Error")
            }
        }
    }

    private fun handleAuthError(code: Int) {
        if (code == 401 || code == 403) GlobalVM.authViewModel.logout()
    }

    /**
     * Resets and fetches the first page of users
     */
    fun refreshUsers(role: String? = null) {
        viewModelScope.launch {
            userListState = userListState.copy(isRefreshing = true, users = emptyList(), endReached = false)
            fetchUsers(cursor = null, role = role, isRefresh = true)
        }
    }

    /**
     * Loads the next page of users
     */
    fun loadNextUsers(role: String? = null) {
        if (userListState.isLoading || userListState.endReached) return

        viewModelScope.launch {
            userListState = userListState.copy(isLoading = true)
            fetchUsers(cursor = userListState.lastCursor, role = role)
        }
    }

    private suspend fun fetchUsers(
        cursor: String?,
        role: String?,
        isRefresh: Boolean = false
    ) {
        try {
            // Adjust "role" to null if it's the default "Type" filter
            val roleParam = if (role == "Type") null else role

            val response = grabotApi.getAllUsers(
                limit = PAGE_SIZE,
                afterId = cursor,
                userRole = roleParam
            )

            if (response.isSuccessful) {
                val newUsers = response.body() ?: emptyList()
                val updatedList = if (isRefresh) newUsers else userListState.users + newUsers

                // Assuming User model has 'userId' or similar unique ID for the cursor
                val nextCursor = newUsers.lastOrNull()?.username
                val isEnd = newUsers.size < PAGE_SIZE

                userListState = userListState.copy(
                    users = updatedList,
                    isLoading = false,
                    isRefreshing = false,
                    lastCursor = nextCursor,
                    endReached = isEnd
                )
            } else {
                handleAuthError(response.code())
                userListState = userListState.copy(isLoading = false, isRefreshing = false, error = "Error: ${response.code()}")
            }
        } catch (e: Exception) {
            userListState = userListState.copy(isLoading = false, isRefreshing = false, error = e.message)
        }
    }

}