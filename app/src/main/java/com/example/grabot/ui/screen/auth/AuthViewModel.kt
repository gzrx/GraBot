package com.example.grabot.ui.screen.auth

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grabot.api.NetworkResponse
import com.example.grabot.api.RetrofitInstance
import kotlinx.coroutines.launch


class AuthViewModel : ViewModel() {

    private val grabotApi = RetrofitInstance.grabotApi

    private val _authState = MutableLiveData<AuthState>()
    val authState: LiveData<AuthState> = _authState

    fun setAuthState(state: AuthState) {
        _authState.value = state
    }

    fun login(username : String, password : String){


        if(username.isEmpty() || password.isEmpty()){
            _authState.value = AuthState.Error("Username or password can't be empty")
            return
        }
        _authState.value = AuthState.Loading

        Log.i("MyActivity", "2")

        viewModelScope.launch {
            try{


                val loginBody = mapOf(
                    "username" to username,
                    "password" to password
                )

                val response = grabotApi.login(loginBody)
                if(response.isSuccessful){
                    response.body()?.let {
                        _authState.value = AuthState.Success(it.user)
                    }
                }else{
                    _authState.value = AuthState.Error(
                        if (response.code() == 401) "Invalid username and password" else "Unknown error"
                    )
                }
            }
            catch (e : Exception){

                Log.e("MyActivity", e.message ?: "Unknown error")
                _authState.value = AuthState.Error(e.message ?: "Unknown error")
            }

        }

    }
    fun logout(){
        Log.i("MyActivity", "logout")
        _authState.value = AuthState.Idle
    }



}
