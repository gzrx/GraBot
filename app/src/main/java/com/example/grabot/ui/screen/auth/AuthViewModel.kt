package com.example.grabot.ui.screen.auth

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.core.content.edit
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.grabot.GlobalVM
import com.example.grabot.api.RetrofitInstance
import com.example.grabot.model.RecoveryRequest
import com.example.grabot.model.User
import com.example.grabot.ui.imageUpload.getPartFromUri
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.IOException
import kotlin.text.ifEmpty


sealed class UpdateUserState {
    data object Idle : UpdateUserState()
    data object Loading : UpdateUserState()
    data class Success(val user: User) : UpdateUserState()
    data class Error(val message: String) : UpdateUserState()
}

sealed class RecoveryState {
    data object Idle : RecoveryState()
    data object Loading : RecoveryState()
    data object Success : RecoveryState()
    data class Error(val message: String) : RecoveryState()
}


class AuthViewModel(private val repo: UserRepository) : ViewModel() {

    private val grabotApi = RetrofitInstance.grabotApi

    private val _authState = MutableLiveData<AuthState>()
    val authState: LiveData<AuthState> = _authState



    init {
        Log.i("AuthState", "init")
        viewModelScope.launch {

            val savedUser = repo.getUser()
            Log.i("AuthState", "login as ${savedUser?.username ?: "null"}")
            if (savedUser != null) {
                _authState.value = AuthState.Success(savedUser)
            } else {
                _authState.value = AuthState.Idle
            }
        }
    }

    fun setAuthState(state: AuthState) {
        _authState.value = state
    }

    fun login(username: String, password: String) {


        if (username.isEmpty() || password.isEmpty()) {
            _authState.value = AuthState.Error("Username or password can't be empty")
            return
        }
        _authState.value = AuthState.Loading

        Log.i("MyActivity", "2")

        viewModelScope.launch {
            try {


                val loginBody = mapOf(
                    "username" to username,
                    "password" to password
                )

                val response = grabotApi.login(loginBody)
                if (response.isSuccessful) {
                    response.body()?.let {
                        repo.saveUser(it.user)
                        _authState.value = AuthState.Success(it.user)
                    }
                } else {
                    repo.clearUser()
                    _authState.value = AuthState.Error(
                        if (response.code() == 401 || response.code() == 403) "Unauthorized" else "Unknown error"
                    )
                }
            } catch (e: Exception) {

                Log.e("MyActivity", e.message ?: "Unknown error")
                _authState.value = AuthState.Error(e.message ?: "Unknown error")
            }

        }

    }

    fun logout() {
        Log.i("MyActivity", "logout")
        repo.clearUser()
        _authState.value = AuthState.Idle
    }

    val updateUserState = MutableLiveData<UpdateUserState>(UpdateUserState.Idle)

    fun updateUser(email: String, phone: String, profileImageUri: Uri?, context: Context) {
        if (email == (authState.value as AuthState.Success).user.email && phone == (authState.value as AuthState.Success).user.phone && profileImageUri == Uri.EMPTY)  {
            return
        }

        updateUserState.value = UpdateUserState.Loading

        if (authState.value !is AuthState.Success) {
            updateUserState.value = UpdateUserState.Error("User not logged in")
            return
        }

        if (email.isEmpty() || phone.isEmpty()) {
            updateUserState.value = UpdateUserState.Error("Email or phone can't be empty")
            return
        }

        Log.i("MyActivity", "2")

        viewModelScope.launch {
            try {

                var loginBody: Map<String, String>

                if (profileImageUri == Uri.EMPTY || profileImageUri == null) {
                    loginBody = mapOf(
                        "email" to email,
                        "phone" to phone
                    )
                } else {
                    val profileImageUrl = uploadProfileImage(profileImageUri, context)

                    if (profileImageUrl == null) {
                        updateUserState.value =
                            UpdateUserState.Error("Failed to upload profile image")
                        return@launch

                    }

                    Log.i("MyActivity", "3")

                    loginBody = mapOf(
                        "email" to email,
                        "phone" to phone,
                        "profileImageUrl" to profileImageUrl
                    )
                }


                val response = grabotApi.updateUser(

                    (authState.value as AuthState.Success).user.username,
                    loginBody
                )
                if (response.isSuccessful) {
                    response.body()?.let {
                        updateUserState.value = UpdateUserState.Success(it.user)
                        _authState.value = AuthState.Success(it.user)
                    }
                } else {

                    if (response.code() == 401 || response.code() == 403) {
                        GlobalVM.authViewModel.logout()
                    }

                    updateUserState.value = UpdateUserState.Error(
                        if (response.code() == 401 || response.code() == 403) "Unauthorized" else "Unknown error"
                    )
                }
            } catch (e: Exception) {
                updateUserState.value = UpdateUserState.Error(e.message ?: "Unknown error")
            }

        }

    }

    private var _uploadState = MutableLiveData<UploadState>(UploadState.Idle)


    suspend fun uploadProfileImage(uri: Uri, context: Context): String? {

        _uploadState.value = UploadState.Loading

        try {
            val part = getPartFromUri(uri, context)
            val response = grabotApi.upload(part)

            if (response.isSuccessful) {
                val message = response.body()?.message.toString()
                val imageUrl = response.body()?.url.toString()

                _uploadState.value = UploadState.Success(message)
                return imageUrl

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
        return null
    }

    val recoveryState = MutableLiveData<RecoveryState>(RecoveryState.Idle)

    fun sendRecoveryEmail(usernameOrEmail: String) {

        Log.i("Recovery", "sendRecoveryEmail start $usernameOrEmail")

        if (usernameOrEmail.isBlank()) {
            recoveryState.value = RecoveryState.Error("Please enter username or email.")
            return
        }

        recoveryState.value = RecoveryState.Loading

        viewModelScope.launch {
            try {
                Log.i("Recovery", "sendRecoveryEmail api")

                val response = grabotApi.sendRecoveryEmail(
                    RecoveryRequest(usernameOrEmail)
                )

                if (response.isSuccessful) {
                    Log.i("Recovery", "sendRecoveryEmail success")
                    recoveryState.value = RecoveryState.Success
                } else {
                    val errorMessage = try {
                        response.errorBody()
                            ?.string()
                            ?.let { JSONObject(it).optString("message") }
                            ?: "Unknown error"
                    } catch (e: Exception) {
                        "Unknown error"
                    }

                    Log.i("Recovery", "sendRecoveryEmail error $errorMessage")
                    recoveryState.value = RecoveryState.Error(errorMessage)
                }

            } catch (e: IOException) {
                // Network / timeout errors
                Log.e("Recovery", "Network error", e)
                recoveryState.value =
                    RecoveryState.Error("Network error. Please try again.")

            } catch (e: Exception) {
                // Anything else
                Log.e("Recovery", "Unexpected error", e)
                recoveryState.value =
                    RecoveryState.Error("Unexpected error occurred.")
            }
        }
    }


}

class UserRepository(context: Context) {

    val preferences = context.getSharedPreferences("user", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveUser(user: User) {
        val json = gson.toJson(user)
        preferences.edit {
            Log.i("AuthState", "login as ${user.username}")
            putString("user", json)
        }
    }

    fun getUser(): User? {
        val json = preferences.getString("user", null) ?: return null
        Log.i("AuthState", "login as ${json}")
        return try {
            gson.fromJson(json, User::class.java)
        } catch (_: Exception) {
            null
        }
    }

    fun clearUser() {
        Log.i("AuthState", "logout v2")
        preferences.edit { remove("user") }
    }

}

class AuthViewModelFactory(
    private val repo: UserRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
