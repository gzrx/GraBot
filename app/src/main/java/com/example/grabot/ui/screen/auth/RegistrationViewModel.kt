package com.example.grabot.ui.screen.auth

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grabot.api.RetrofitInstance
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.launch
import retrofit2.Response

sealed class RegisterState {
    data object Idle : RegisterState()
    data object Loading : RegisterState()
    data class Success(val user: RegisteredUser) : RegisterState()
    data class Error(val message: String) : RegisterState()
}

class RegistrationViewModel : ViewModel() {


    var userRole by mutableStateOf("")


    var userInfo by mutableStateOf(UserInfo())
        private set

    var driverInfo by mutableStateOf(DriverInfo())
        private set

    fun updateUserInfo(update: UserInfo.() -> UserInfo) {
        userInfo = userInfo.update()
    }

    fun updateDriverInfo(update: DriverInfo.() -> DriverInfo) {
        driverInfo = driverInfo.update()
    }

    private val api = RetrofitInstance.grabotApi

    private val _registerState = MutableLiveData<RegisterState>(RegisterState.Idle)
    val registerState: LiveData<RegisterState> = _registerState

    fun registerPassenger() {

        viewModelScope.launch {

            val body = mapOf(
                "username" to userInfo.username,
                "email" to userInfo.email,
                "name" to userInfo.name,
                "phone" to userInfo.mobilePhone,
                "password" to userInfo.password
            )

            _registerState.value = RegisterState.Loading
            val response = api.registerPassenger(body)

            if (response.isSuccessful) {
                _registerState.value = RegisterState.Success(
                    user = response.body()!!.user
                )
            } else {

                val errorJson = response.errorBody()?.string()
                val obj = Gson().fromJson(errorJson, JsonObject::class.java)

                val message = obj.get("message").asString

                _registerState.value = RegisterState.Error(
                    message.ifEmpty { "Unknown Error:" + response.code() }
                )

            }

        }


    }

    fun registerDriver() {

        viewModelScope.launch {

            val body = mapOf(
                "username" to userInfo.username,
                "email" to userInfo.email,
                "name" to userInfo.name,
                "phone" to userInfo.mobilePhone,
                "password" to userInfo.password,
                "platNumber" to driverInfo.carPlateNumber,
                "carBrand" to driverInfo.carBrand,
                "model" to driverInfo.carModel,
                "carColor" to driverInfo.carColor,
                "licenseImage" to "/uploads/driver_licenses/riki_wibowo_license_001.jpg"
            )

            _registerState.value = RegisterState.Loading
            val response = api.registerDriver(body)

            if (response.isSuccessful) {
                _registerState.value = RegisterState.Success(
                    user = response.body()!!.user
                )
            } else {

                val errorJson = response.errorBody()?.string()
                val obj = Gson().fromJson(errorJson, JsonObject::class.java)

                val message = obj.get("message").asString

                _registerState.value = RegisterState.Error(
                    message.ifEmpty { "Unknown Error:" + response.code() }
                )

            }

        }
    }

}

