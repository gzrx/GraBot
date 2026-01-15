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
// Represents the raw daily entries for charts
data class DailyIncome(
    val date: String,          // "YYYY-MM-DD"
    val income: Double,        // Total fare for that specific day
    val totalBookings: Int,
    val totalDistance: Double  // Total distance driven that day (Updated from avgDistance)
)

// Represents a specific location hotspot
data class Hotspot(
    val id: String,
    val name: String,
    val count: Int             // Number of bookings from this location
)

// Represents the aggregated data for a specific month
data class MonthlyStat(
    val month: String,         // "YYYY-MM" (e.g., "2026-01")
    val monthName: String,     // "January 2026"
    val totalIncome: Double,   // Total income for the whole month
    val totalDistance: Double, // Total distance for the whole month
    val totalBookings: Int,
    val topLocations: List<Hotspot> // Top 5 locations for this specific month
)

// Main API response
data class IncomeAnalyticsResponse(
    val dailyData: List<DailyIncome>,
    val monthlyStats: List<MonthlyStat> // Replaced top-level 'hotspots' with monthly breakdown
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

data class DashboardResponse(
    val totalBookings: Int,
    val totalRevenue: Double,
    val avgPrice: Int,
    val activeUsers: Int,
    val cancellations: Int,
    val trends: List<TrendItem>
)

data class RecoveryRequest(
    val usernameOrEmail: String
)

data class TrendItem(
    val label: String, // e.g., "Jan", "Feb"
    val value: Int     // Total revenue or booking count for that month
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