package com.example.grabot.model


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
    val driverUsername: String?
)