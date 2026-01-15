package com.example.grabot.api

import com.example.grabot.model.Booking
import com.example.grabot.model.BookingCalculate
import com.example.grabot.model.BookingRequest
import com.example.grabot.model.DashboardResponse
import com.example.grabot.model.IncomeAnalyticsResponse
import com.example.grabot.model.Location
import com.example.grabot.model.LocationSearch
import com.example.grabot.model.RecoveryRequest
import com.example.grabot.model.User
import com.example.grabot.ui.imageUpload.UploadResponse
import com.example.grabot.ui.screen.auth.ApiBookingResponse
import com.example.grabot.ui.screen.auth.ApiDriverResponse
import com.example.grabot.ui.screen.auth.ApiUserResponse
import com.example.grabot.ui.screen.auth.LoginResponse
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

interface GraBotApi {

    @POST("auth/login")
    suspend fun login(
        @Body loginData: Map<String, String>
    ): Response<LoginResponse>

    @POST("passengers")
    suspend fun registerPassenger(
        @Body body: Map<String, String>
    ): Response<ApiUserResponse>

    @POST("drivers")
    suspend fun registerDriver(
        @Body body: Map<String, String>
    ): Response<ApiUserResponse>

    @GET("bookings/history")
    suspend fun getBookingsHistory(
        @Query("limit") limit: Int? = null
    ): Response<List<Booking>>

    @GET("locations/autocomplete")
    suspend fun getAutocompleteLocation(
        @Query("query") query: String
    ): Response<List<LocationSearch>>

    @GET("locations/{placeId}")
    suspend fun getLocation(
        @Path("placeId") placeId: String,
        @Query("placeName") placeName: String?
    ): Response<Location>

    @POST("bookings")
    suspend fun postBooking(
        @Body body: BookingRequest
    ): Response<ApiBookingResponse>

    @GET("bookings/{bookingId}")
    suspend fun getBooking(
        @Path("bookingId") placeId: String
    ): Response<Booking>

    @GET("bookings/available")
    suspend fun getAvailableBooking(
        @Query("maxFare") maxFare: Int?,
        @Query("minFare") minFare: Int?,
        @Query("maxDistance") maxDistance: Int?,
        @Query("minDistance") minDistance: Int?,
        @Query("maxPassengerCount") maxPassengerCount: Int?
    ): Response<List<Booking>>

    @GET("bookings/accepted")
    suspend fun getAcceptedBooking(
    ): Response<List<Booking>>

    @PATCH("bookings/{bookingId}/cancel")
    suspend fun canceledBooking(
        @Path("bookingId") bookingId: String
    ): Response<ApiBookingResponse>

    @PATCH("bookings/{bookingId}/reject")
    suspend fun rejectBooking(
        @Path("bookingId") bookingId: String
    ): Response<ApiBookingResponse>

    @PATCH("bookings/{bookingId}/accept")
    suspend fun acceptBooking(
        @Path("bookingId") bookingId: String
    ): Response<ApiBookingResponse>

    @PATCH("bookings/{bookingId}/pickup")
    suspend fun pickupBooking(
        @Path("bookingId") bookingId: String
    ): Response<ApiBookingResponse>

    @PATCH("bookings/{bookingId}/dropoff")
    suspend fun dropoffBooking(
        @Path("bookingId") bookingId: String
    ): Response<ApiBookingResponse>

    @PATCH("bookings/{bookingId}/live")
    suspend fun updateLiveLocation(
        @Path("bookingId") bookingId: String,
        @Body body: Map<String, Double>
    ): Response<ApiBookingResponse>

    @GET("locations/calculate")
    suspend fun getCalculate(
        @Query("fromLocationId") fromLocationId: String,
        @Query("toLocationId") toLocationId: String
    ): Response<BookingCalculate>

    @Multipart
    @POST("uploads")
    suspend fun upload(
        @Part photo: MultipartBody.Part
    ): Response<UploadResponse>

    @PATCH("users/{userId}")
    suspend fun updateUser(
        @Path("userId") userId: String,
        @Body body: Map<String, String>
    ): Response<ApiUserResponse>


    @PATCH("drivers/{driverId}")
    suspend fun updateDriverDetails(
        @Path("driverId") driverId: String,
        @Body body: Map<String, String>
    ): Response<ApiDriverResponse>

    @GET("drivers/income")
    suspend fun getIncome(

    ): Response<IncomeAnalyticsResponse>

    @GET("users")
    suspend fun getAllUsers(
        @Query("offset") offset: Int? = null,
        @Query("limit") limit: Int? = null,
        @Query("afterId") afterId: String? = null,
        @Query("userRole") userRole: String? = null,
    ): Response<List<User>>

    @GET("users/{userId}")
    suspend fun getUser(
        @Path("userId") userId: String
    ): Response<User>

    @GET("bookings")
    suspend fun getAllBookings(
        @Query("status") status: String? = null,
        @Query("date") date: String? = null,
        @Query("limit") limit: Int? = null,
        @Query("afterId") afterId: String? = null
    ): Response<List<Booking>>

    @GET("bookings/dashboard-stats")
    suspend fun getDashboardStats(
        @Query("filter") filter: String,
        @Query("date") date: String // Pass as ISO String (e.g. "2026-01-02")
    ): Response<DashboardResponse>

    @Streaming // <--- Important for file downloads
    @GET("managers/export-report")
    suspend fun exportReport(
        @Query("filter") filter: String,
        @Query("date") date: Long // Send timestamp directly
    ): Response<ResponseBody>

    @POST("auth/recovery")
    suspend fun sendRecoveryEmail(
        @Body body: RecoveryRequest
    ): Response<ResponseBody>

}