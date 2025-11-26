package com.example.grabot.model

import com.google.gson.annotations.SerializedName


data class Booking(
    val bookId: String,
    val passengerUsername: String,
    val timestamp: String,
    val passengerCount: Int,
    val status: String,
    val fare: Float,
    val fromLocationId: String,
    val toLocationId: String,
    val distance: Float,
    val driverUsername: String?,
    val toLocation: Location?,
    val fromLocation: Location?
)

data class Location(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double

)

data class LocationSearch(
    @SerializedName("placeId")
    val id: String,
    val name: String,
)