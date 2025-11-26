package com.example.grabot.ui.screen.auth

import com.example.grabot.model.Booking
import com.google.gson.annotations.SerializedName

data class UserInfo(
    val profilePictureUri: String = "",
    val name: String = "",
    val username: String = "",
    val password: String = "",
    val mobilePhone: String = "",
    val email: String = "",
    val profileImageUrl: String = "",
)

data class DriverInfo(
    val licensePictureUri: String = "",
    val carBrand: String = "",
    val carModel: String = "",
    val carPlateNumber: String = "",
    val carColor: String = ""
)

data class ApiUserResponse<T>(
    val message: String,
    val user: RegisteredUser,
    val data: T
)

data class ApiBookingResponse(
    val message: String,
    val booking: Booking
)

data class RegisteredUser(
    val username: String,
    val email: String,
    val name: String,
    val userRole: String,
    val phone: String,
    val createdAt: String
)

data class RegisteredPassenger(
    val username: String
)

data class RegisteredDriver(
    val username: String,
    val platNumber: String,
    val carBrand: String,
    val model: String,
    val carColor: String,
    val licenseImage: String
)

data class PassengerResponse(
    @SerializedName("passenger")
    val passenger: RegisteredPassenger
)

data class DriverResponse(
    @SerializedName("driver")
    val driver: RegisteredDriver
)


