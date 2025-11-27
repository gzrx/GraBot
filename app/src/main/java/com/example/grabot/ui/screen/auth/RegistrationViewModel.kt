package com.example.grabot.ui.screen.auth

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grabot.GlobalVM
import com.example.grabot.api.RetrofitInstance
import com.example.grabot.model.User
import com.example.grabot.ui.imageUpload.getPartFromUri
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.launch

sealed class RegisterState {
    data object Idle : RegisterState()
    data object Loading : RegisterState()
    data class Success(val user: User) : RegisterState()
    data class Error(val message: String) : RegisterState()
}

sealed class UploadState {
    object Idle: UploadState()
    object Loading: UploadState()
    data class Success(val message: String): UploadState()
    data class Error(val message: String): UploadState()
}

class RegistrationViewModel : ViewModel() {


    var userRole by mutableStateOf("")
    var profileImageUri by mutableStateOf(Uri.EMPTY)
    var licenseImageUri by mutableStateOf(Uri.EMPTY)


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
    fun setRegisterState(state: RegisterState) {
        _registerState.value = state
    }


    fun registerPassenger() {
        viewModelScope.launch {

            // ---------- Input Validation ----------
            val profileImageUrl = userInfo.profileImageUrl
            val username = userInfo.username.trim()
            val email = userInfo.email.trim()
            val name = userInfo.name.trim()
            val phone = userInfo.mobilePhone.trim()
            val password = userInfo.password

            when {
                profileImageUrl.isEmpty() -> {
                    _registerState.value = RegisterState.Error("Profile picture cannot be empty")
                    return@launch
                }
                username.isEmpty() -> {
                    _registerState.value = RegisterState.Error("Username cannot be empty")
                    return@launch
                }
                email.isEmpty() -> {
                    _registerState.value = RegisterState.Error("Email cannot be empty")
                    return@launch
                }
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    _registerState.value = RegisterState.Error("Invalid email address")
                    return@launch
                }
                name.isEmpty() -> {
                    _registerState.value = RegisterState.Error("Name cannot be empty")
                    return@launch
                }
                phone.length < 10 -> {
                    _registerState.value = RegisterState.Error("Invalid phone number")
                    return@launch
                }
                password.length < 6 -> {
                    _registerState.value = RegisterState.Error("Password must be at least 6 characters")
                    return@launch
                }
                !password.matches("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]+$".toRegex()) -> {
                    _registerState.value = RegisterState.Error("Password must contain at least one letter and one number")
                    return@launch
                }
            }

            // ---------- API Request ----------
            try {
                val body = mapOf(
                    "username" to username,
                    "email" to email,
                    "name" to name,
                    "phone" to phone,
                    "password" to password,
                    "profileImageUrl" to profileImageUrl
                )

                _registerState.value = RegisterState.Loading
                val response = api.registerPassenger(body)

                if (response.isSuccessful && response.body() != null) {
                    _registerState.value = RegisterState.Success(
                        user = response.body()!!.user
                    )
                } else {
                    val errorMessage = try {
                        val errorJson = response.errorBody()?.string()
                        val obj = Gson().fromJson(errorJson, JsonObject::class.java)
                        obj.get("message")?.asString ?: "Unexpected server error"
                    } catch (_: Exception) {
                        "Unexpected error: ${response.code()}"
                    }

                    _registerState.value = RegisterState.Error(errorMessage)
                }

            } catch (e: Exception) {
                _registerState.value = RegisterState.Error(
                    e.message ?: "Network error occurred"
                )
            }
        }
    }


    fun registerDriver() {
        viewModelScope.launch {

            // ---------- Input Validation ----------
            val username = userInfo.username.trim()
            val email = userInfo.email.trim()
            val name = userInfo.name.trim()
            val phone = userInfo.mobilePhone.trim()
            val password = userInfo.password
            val profileImageUrl = userInfo.profileImageUrl.trim()
            val platNumber = driverInfo.carPlateNumber.trim()
            val carBrand = driverInfo.carBrand.trim()
            val carModel = driverInfo.carModel.trim()
            val carColor = driverInfo.carColor.trim()
            val licenseImageUrl = driverInfo.licenseImageUrl.trim()

            when {
                username.isEmpty() -> {
                    _registerState.value = RegisterState.Error("Username cannot be empty")
                    return@launch
                }
                email.isEmpty() -> {
                    _registerState.value = RegisterState.Error("Email cannot be empty")
                    return@launch
                }
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    _registerState.value = RegisterState.Error("Invalid email address")
                    return@launch
                }
                name.isEmpty() -> {
                    _registerState.value = RegisterState.Error("Name cannot be empty")
                    return@launch
                }
                phone.length < 10 -> {
                    _registerState.value = RegisterState.Error("Invalid phone number")
                    return@launch
                }
                password.length < 6 -> {
                    _registerState.value = RegisterState.Error("Password must be at least 6 characters")
                    return@launch
                }
                profileImageUrl.isEmpty() -> {
                    _registerState.value = RegisterState.Error("Profile picture cannot be empty")
                    return@launch
                }
                !password.matches("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]+$".toRegex()) -> {
                    _registerState.value = RegisterState.Error("Password must contain at least one letter and one number")
                    return@launch
                }
                platNumber.isEmpty() -> {
                    _registerState.value = RegisterState.Error("Car plate number cannot be empty")
                    return@launch
                }
                carBrand.isEmpty() -> {
                    _registerState.value = RegisterState.Error("Car brand cannot be empty")
                    return@launch
                }
                carModel.isEmpty() -> {
                    _registerState.value = RegisterState.Error("Car model cannot be empty")
                    return@launch
                }
                carColor.isEmpty() -> {
                    _registerState.value = RegisterState.Error("Car color cannot be empty")
                    return@launch
                }
                licenseImageUrl.isEmpty() -> {
                    _registerState.value = RegisterState.Error("License image cannot be empty")
                    return@launch
                }
            }

            // ---------- API Call ----------
            val body = mapOf(
                "username" to username,
                "email" to email,
                "name" to name,
                "phone" to phone,
                "password" to password,
                "profileImageUrl" to profileImageUrl,
                "platNumber" to platNumber,
                "carBrand" to carBrand,
                "model" to carModel,
                "carColor" to carColor,
                "licenseImage" to licenseImageUrl
            )

            _registerState.value = RegisterState.Loading
            val response = api.registerDriver(body)

            if (response.isSuccessful) {
                _registerState.value = RegisterState.Success(
                    user = response.body()!!.user
                )
                GlobalVM.authViewModel.setAuthState(AuthState.Success(response.body()!!.user))
            } else {
                val errorJson = response.errorBody()?.string()
                val obj = Gson().fromJson(errorJson, JsonObject::class.java)
                val message = obj.get("message").asString
                _registerState.value = RegisterState.Error(
                    message.ifEmpty { "Unknown Error: ${response.code()}" }
                )
            }
        }
    }

    private var _uploadState = MutableLiveData<UploadState>(UploadState.Idle)

    val uploadState: LiveData<UploadState> = _uploadState

    fun setUploadState(state: UploadState) {
        _uploadState.value = state
    }



    fun uploadProfileImage(uri: Uri, context: Context) {

        _uploadState.value = UploadState.Loading

        viewModelScope.launch {
            try {
                val part = getPartFromUri(uri, context)
                val response = api.upload(part)

                if (response.isSuccessful) {
                    val message = response.body()?.message.toString()
                    val imageUrl = response.body()?.url.toString()

                    userInfo = userInfo.copy(profileImageUrl = imageUrl)

                    _uploadState.value = UploadState.Success(message)

                } else {
                    val errorJson = response.errorBody()?.string()
                    val obj = Gson().fromJson(errorJson, JsonObject::class.java)
                    val message = obj.get("message").asString
                    _uploadState.value = UploadState.Error(
                        message.ifEmpty { "Unknown Error: ${response.code()}" }
                    )
                }
            } catch (e: Exception) {
                _uploadState.value = UploadState.Error(
                    e.message ?: "Network error occurred"
                )
            }
        }
    }

    fun uploadLicense(uri: Uri, context: Context) {

        _uploadState.value = UploadState.Loading

        viewModelScope.launch {
            try {
                val part = getPartFromUri(uri, context)
                val response = api.upload(part)

                if (response.isSuccessful) {
                    val message = response.body()?.message.toString()
                    val imageUrl = response.body()?.url.toString()

                    driverInfo = driverInfo.copy(licenseImageUrl = imageUrl)

                    _uploadState.value = UploadState.Success(message)

                } else {
                    val errorJson = response.errorBody()?.string()
                    val obj = Gson().fromJson(errorJson, JsonObject::class.java)
                    val message = obj.get("message").asString
                    _uploadState.value = UploadState.Error(
                        message.ifEmpty { "Unknown Error: ${response.code()}" }
                    )
                }
            } catch (e: Exception) {
                _uploadState.value = UploadState.Error(
                    e.message ?: "Network error occurred"
                )
            }
        }
    }
}

