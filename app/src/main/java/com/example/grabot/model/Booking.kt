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
    val driver: Driver?,
    val passenger: Passenger?,
    val toLocation: Location?,
    val fromLocation: Location?,
    val driverLocation: RealTimeLocation?

)

// Represents daily income and average distance
data class DailyIncome(
    val date: String,       // "YYYY-MM-DD"
    val income: Double,     // total fare per day
    val avgDistance: Double // average traveled distance
)

// Represents top booking locations (hotspots)
data class Hotspot(
    val id: String,
    val name: String?,
    val latitude: Double?,
    val longitude: Double?,
    val count: Int          // number of bookings
)

// Main API response
data class IncomeAnalyticsResponse(
    val dailyData: List<DailyIncome>,
    val hotspots: List<Hotspot>
)

data class Passenger (
    val username: String,
    val user: User?
)

data class Driver(
    val platNumber: String,
    val carBrand: String,
    val model: String,
    val carColor: String,
    val licenseImage: String,
    val user: User?
)

data class User(
    val username: String,
    val name: String,
    val email: String,
    val userRole: String,
    val phone: String,
    val createdAt: String,
    val profileImageUrl: String,
    val driver: Driver?,
    val manager: Manager?
)

data class Manager(
    val privilegeLevel: String

)


data class LocationSearch(
    @SerializedName("placeId")
    val id: String,
    val name: String,
)

data class Location(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double

)

data class RealTimeLocation(
    val latitude: Double,
    val longitude: Double
)

data class BookingRequest(
    val passengerCount: Int,
    val fromLocationId: String,
    val toLocationId: String,
    val fare: Double
)

data class BookingCalculate(
    val distance: Double,
    val recommendedPrice: Double
)