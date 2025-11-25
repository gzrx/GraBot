package com.example.grabot.ui.screen.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grabot.api.RetrofitInstance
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
                _registerState.value = RegisterState.Error(
                    if (response.code() == 409) "Conflict" else "Unknown error"
                )
            }

        }


    }

}

