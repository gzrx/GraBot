package com.example.grabot.ui.screen.admin

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

data class UserState(
    val user: User = User(
        username = "iman",
        name = "Muhammad Iman Afiq Bin Shahrul",
        email = "iman@test.com",
        userRole = "DRIVER",
        phone = "019-1234567",
        createdAt = "2025-11-01",
        profileImageUrl = "photos/f612d1cc-6894-4e7d-a722-f0ad1d0bff71.png",
        driver = null,
        manager = null
    ),
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class AdminBookingState {
    data object Idle : AdminBookingState()
    data object Loading : AdminBookingState()
    data class Success(val booking: Booking) : AdminBookingState()
    data class Error(val message: String) : AdminBookingState()
}

data class DashboardStats(
    val totalBookings: Int = 0,
    val totalRevenue: Double = 0.0,
    val avgPrice: Int = 0,
    val activeUsers: Int = 0,
    val cancellations: Int = 0,
    val trends: List<Pair<String, Int>> = emptyList()
)



class AdminViewModel : ViewModel() {

    private val grabotApi = RetrofitInstance.grabotApi

    // State for observing bookings in the Admin UI
    var bookingListState by mutableStateOf(AdminBookingListState())
        private set

    // State for observing users in the Admin UI
    var userListState by mutableStateOf(UserListState())
        private set

    var userState by mutableStateOf(UserState())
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

    suspend fun fetchUser(userId: String){
        try {

            val response = grabotApi.getUser(userId)

            if (response.isSuccessful) {
                val user = response.body()

                if (user != null) {
                    userState = userState.copy(user = user)
                }
            } else {
                handleAuthError(response.code())

            }
        } catch (e: Exception) {
            userState = userState.copy(error = e.message)
        }
    }

    var dashboardState by mutableStateOf(DashboardStats())
        private set

    fun fetchDashboardData(filter: String, timestamp: Long) {
        val isoDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(timestamp))
        viewModelScope.launch {
            try {
                val response = grabotApi.getDashboardStats(filter, isoDate)
                if (response.isSuccessful) {
                    val body = response.body()
                    dashboardState = DashboardStats(
                        totalBookings = body?.totalBookings ?: 0,
                        totalRevenue = body?.totalRevenue ?: 0.0,
                        avgPrice = body?.avgPrice ?: 0,
                        activeUsers = body?.activeUsers ?: 0,
                        cancellations = body?.cancellations ?: 0,
                        trends = body?.trends?.map { it.label to it.value } ?: emptyList()
                    )
                }
            } catch (e: Exception) {
                Log.e("AdminVM", "Error: ${e.message}")
            }
        }
    }

    var isDownloading by mutableStateOf(false)
        private set

    fun downloadReport(context: Context, filter: String, timestamp: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            isDownloading = true
            try {
                // 1. Call API
                val response = grabotApi.exportReport(filter, timestamp)

                if (response.isSuccessful && response.body() != null) {

                    // 2. Save File
                    val fileName = "Report_${filter}_${System.currentTimeMillis()}.xlsx"
                    val savedUri = saveFileToDownloads(context, response.body()!!, fileName)

                    if (savedUri != null) {
                        Log.d(TAG, "Excel file saved: $savedUri")

                        // 3. Open File (Must switch to Main thread for UI actions)
                        withContext(Dispatchers.Main) {
                            openFile(context, savedUri)
                        }
                    } else {
                        Log.e(TAG, "Failed to save file")
                    }
                } else {
                    Log.e(TAG, "Download failed: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Download Exception: ${e.message}", e)
            } finally {
                isDownloading = false
            }
        }
    }

    // New helper function to open the file
    private fun openFile(context: Context, uri: Uri) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                // Set the data and the specific Excel MIME type
                setDataAndType(uri, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")

                // Grant permission to the receiving app (Sheets/Excel) to read this file
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

                // Required if context is not an Activity context (good safety measure)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(intent)

        } catch (e: ActivityNotFoundException) {
            // Handle case where user has no app to open Excel files
            Toast.makeText(context, "No app found to open Excel files", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveFileToDownloads(
        context: Context,
        body: ResponseBody,
        fileName: String
    ): Uri? { // Changed from Boolean to Uri?
        return try {
            val contentResolver = context.contentResolver

            val finalFileName =
                if (fileName.endsWith(".xlsx", ignoreCase = true)) fileName
                else "$fileName.xlsx"

            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, finalFileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }

            val uri = contentResolver.insert(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                contentValues
            )

            uri?.let {
                contentResolver.openOutputStream(it)?.use { outputStream ->
                    body.byteStream().use { inputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
                uri // Return the Uri on success
            }

        } catch (e: Exception) {
            Log.e(TAG, "File Write Error: ${e.message}", e)
            null // Return null on failure
        }
    }


}