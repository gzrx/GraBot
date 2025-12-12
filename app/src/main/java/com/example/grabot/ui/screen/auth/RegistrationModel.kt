package com.example.grabot.ui.screen.auth

import com.example.grabot.model.Booking
import com.example.grabot.model.Driver
import com.example.grabot.model.User

data class UserInfo(
    val name: String = "",
    val username: String = "",
    val password: String = "",
    val mobilePhone: String = "",
    val email: String = "",
    val profileImageUrl: String = "",
)

data class DriverInfo(
    val licenseImageUrl: String = "",
    val carBrand: String = "",
    val carModel: String = "",
    val carPlateNumber: String = "",
    val carColor: String = ""
)

data class ApiUserResponse(
    val message: String,
    val user: User
)

data class ApiDriverResponse(
    val message: String,
    val driver: Driver
)

data class ApiBookingResponse(
    val message: String,
    val booking: Booking
)

