package com.example.grabot.ui.screen.auth

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grabot.GlobalVM
import com.example.grabot.api.RetrofitInstance
import com.example.grabot.model.User
import kotlinx.coroutines.launch

sealed class UpdateUserState {
    data object Idle : UpdateUserState()
    data object Loading : UpdateUserState()
    data class Success(val user: User) : UpdateUserState()
    data class Error(val message: String) : UpdateUserState()
}

class AuthViewModel : ViewModel() {

    private val grabotApi = RetrofitInstance.grabotApi

    private val _authState = MutableLiveData<AuthState>()
    val authState: LiveData<AuthState> = _authState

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
                        _authState.value = AuthState.Success(it.user)
                    }
                } else {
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
        _authState.value = AuthState.Idle
    }

    val updateUserState = MutableLiveData<UpdateUserState>(UpdateUserState.Idle)

    fun updateUser(email: String, phone: String) {
        if (email == (authState.value as AuthState.Success).user.email && phone == (authState.value as AuthState.Success).user.phone) {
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

                val loginBody = mapOf(
                    "email" to email,
                    "phone" to phone
                )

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

                Log.e("MyActivity", e.message ?: "Unknown error")
                updateUserState.value = UpdateUserState.Error(e.message ?: "Unknown error")
            }

        }

    }


}
