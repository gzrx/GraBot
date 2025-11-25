package com.example.grabot.ui.screen.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
@Composable
fun LoginScreen(
    navController: NavHostController,
    modifier: Modifier,
    authViewModel: AuthViewModel
) {

    var username by remember {
        mutableStateOf("Isaac")
    }

    var password by remember {
        mutableStateOf("SecurePassword123!")
    }

    val authState = authViewModel.authState.observeAsState()
    val context = LocalContext.current



    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Login Page", fontSize = 32.sp)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = username,
            onValueChange = {
                username = it
            },
            label = {
                Text(text = "Email")
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            visualTransformation = PasswordVisualTransformation(),
            value = password,
            onValueChange = {
                password = it
            },
            label = {
                Text(text = "Password")
            }
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                authViewModel.login(username, password)


            },
            enabled = authState.value != AuthState.Loading
        ) {
            Text(text = "Login")
        }


        Spacer(modifier = Modifier.height(8.dp))

        TextButton(onClick = {
            navController.navigate("signup")
        }) {
            Text(text = "Don't have an account, Signup")
        }

        when(val result = authState.value){
            is AuthState.Error -> {
                Text(
                    text = result.errorMessage,
                    color = Color(255,0,0)

                )
            }
            AuthState.Loading -> {
                CircularProgressIndicator()
            }
            is AuthState.Success -> {
                navController.navigate("passenger") {
                    popUpTo("login") { inclusive = true }
                }
            }
            else -> {}
        }

        TextButton(
            onClick = {
                navController.navigate("passenger_dashboard")
            }
        ) {
            Text("passenger_dashboard")
        }
        TextButton(
            onClick = {
                navController.navigate("passenger_profile")
            }
        ) {
            Text("passenger_profile")
        }
        TextButton(
            onClick = {
                navController.navigate("passenger_booking_history")
            }
        ) {
            Text("passenger_booking_history")
        }
        TextButton(
            onClick = {
                navController.navigate("passenger_create_booking")
            }
        ) {
            Text("passenger_create_booking")
        }
        TextButton(
            onClick = {
                navController.navigate("passenger_booking")
            }
        ) {
            Text("passenger_booking")
        }
    }
}
