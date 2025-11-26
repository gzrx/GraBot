package com.example.grabot.api

import com.example.grabot.model.Booking
import com.example.grabot.model.Location
import com.example.grabot.model.LocationSearch
import com.example.grabot.ui.screen.auth.ApiBaseResponse
import com.example.grabot.ui.screen.auth.AuthState
import com.example.grabot.ui.screen.auth.DriverResponse
import com.example.grabot.ui.screen.auth.LoginResponse
import com.example.grabot.ui.screen.auth.PassengerResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface GraBotApi {

    @POST("auth/login")
    suspend fun login(
        @Body loginData: Map<String, String>
    ): Response<LoginResponse>

    @POST("passengers")
    suspend fun registerPassenger(
        @Body body: Map<String, String>
    ): Response<ApiBaseResponse<PassengerResponse>>

    @POST("drivers")
    suspend fun registerDriver(
        @Body body: Map<String, String>
    ): Response<ApiBaseResponse<DriverResponse>>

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


}