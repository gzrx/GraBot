package com.example.grabot.ui.screen.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.compose.runtime.livedata.observeAsState   // if using LiveData
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight

@Composable
fun LoginScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel
) {

    var username by remember { mutableStateOf("rindesu") }
    var password by remember { mutableStateOf("password123") }
    val authState = authViewModel.authState.observeAsState()


    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Login",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { authViewModel.login(username, password) },
            enabled = authState.value != AuthState.Loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,  // background color
                contentColor = Color.White)
            ) {
            if (authState.value == AuthState.Loading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Text("Login")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Don't have an account? ")
            TextButton(onClick = { navController.navigate("signup") }) {
                Text(
                    text = "Sign up",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }


        Spacer(modifier = Modifier.height(24.dp))

        when (val result = authState.value) {
            is AuthState.Error -> {
                Text(
                    text = result.errorMessage,
                    color = Color(255, 0, 0)

                )
            }

            is AuthState.Success -> {
                navController.navigate("passenger") {
                    popUpTo("login") { inclusive = true }
                }
            }

            else -> {}
        }



        TextButton(onClick = { navController.navigate("passenger_dashboard") }) { Text("passenger_dashboard") }
        TextButton(onClick = { navController.navigate("passenger_profile") }) { Text("passenger_profile") }
        TextButton(onClick = { navController.navigate("passenger_booking_history") }) { Text("passenger_booking_history") }
        TextButton(onClick = { navController.navigate("passenger_booking_details") }) { Text("passenger_booking_details") }

        TextButton(onClick = { navController.navigate("passenger_create_booking") }) { Text("passenger_create_booking") }
        TextButton(onClick = { navController.navigate("passenger_booking") }) { Text("passenger_booking") }
    }
}
