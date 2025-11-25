package com.example.grabot.ui.screen.auth

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.grabot.ui.composables.ImagePicker

@Composable
fun SignUpScreen(navController: NavHostController, modifier: Modifier, authViewModel: AuthViewModel) {
    var step by remember { mutableStateOf(1) }
    var userRole by remember { mutableStateOf("") }

    // State for Step 2
    var profilePictureUri by remember { mutableStateOf<Uri?>(null) }
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mobilePhone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    // State for Step 3
    var licensePictureUri by remember { mutableStateOf<Uri?>(null) }
    var carBrand by remember { mutableStateOf("") }
    var carModel by remember { mutableStateOf("") }
    var carPlateNumber by remember { mutableStateOf("") }
    var carColor by remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (step) {
            1 -> Step1_UserRoleSelection(
                onRoleSelected = { role ->
                    userRole = role
                    step = 2
                }
            )
            2 -> Step2_UserRegistrationForm(
                name = name,
                onNameChange = { name = it },
                username = username,
                onUsernameChange = { username = it },
                password = password,
                onPasswordChange = { password = it },
                mobilePhone = mobilePhone,
                onMobilePhoneChange = { mobilePhone = it },
                email = email,
                onEmailChange = { email = it },
                onProfilePictureChange = { profilePictureUri = it },
                onNext = {
                    if (userRole == "Driver") {
                        step = 3
                    } else {
                        // TODO: Finalize passenger registration logic
                        // For now, navigate back to login
                        navController.popBackStack()
                    }
                },
                onBack = { step = 1 }
            )
            3 -> Step3_VehicleRegistrationForm(
                carBrand = carBrand,
                onCarBrandChange = { carBrand = it },
                carModel = carModel,
                onCarModelChange = { carModel = it },
                carPlateNumber = carPlateNumber,
                onCarPlateNumberChange = { carPlateNumber = it },
                carColor = carColor,
                onCarColorChange = { carColor = it },
                onLicensePictureChange = { licensePictureUri = it },
                onFinish = {
                    // TODO: Finalize driver registration logic
                    // For now, navigate back to login
                    navController.popBackStack()
                },
                onBack = { step = 2 }
            )
        }
    }
}

@Composable
fun Step1_UserRoleSelection(onRoleSelected: (String) -> Unit) {
    Text(text = "Select Your Role", fontSize = 24.sp)
    Spacer(modifier = Modifier.height(32.dp))
    Button(onClick = { onRoleSelected("Passenger") }) {
        Text("Passenger")
    }
    Spacer(modifier = Modifier.height(16.dp))
    Button(onClick = { onRoleSelected("Driver") }) {
        Text("Driver")
    }
}

@Composable
fun Step2_UserRegistrationForm(
    name: String, onNameChange: (String) -> Unit,
    username: String, onUsernameChange: (String) -> Unit,
    password: String, onPasswordChange: (String) -> Unit,
    mobilePhone: String, onMobilePhoneChange: (String) -> Unit,
    email: String, onEmailChange: (String) -> Unit,
    onProfilePictureChange: (Uri?) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    Text(text = "Create Your Account", fontSize = 24.sp)
    Spacer(modifier = Modifier.height(16.dp))

    ImagePicker(
        onImageSelected = onProfilePictureChange,
        shape = CircleShape,
        size = 120.dp
    )
    Spacer(modifier = Modifier.height(16.dp))

    OutlinedTextField(value = name, onValueChange = onNameChange, label = { Text("Name") })
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(value = username, onValueChange = onUsernameChange, label = { Text("Username") })
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(value = password, onValueChange = onPasswordChange, label = { Text("Password") },visualTransformation = PasswordVisualTransformation())
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(value = mobilePhone, onValueChange = onMobilePhoneChange, label = { Text("Mobile Phone") })
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(value = email, onValueChange = onEmailChange, label = { Text("Email") })
    Spacer(modifier = Modifier.height(16.dp))

    Row {
        TextButton(onClick = onBack) {
            Text("Back")
        }
        Spacer(modifier = Modifier.width(16.dp))
        Button(onClick = onNext) {
            Text("Next")
        }
    }
}

@Composable
fun Step3_VehicleRegistrationForm(
    carBrand: String, onCarBrandChange: (String) -> Unit,
    carModel: String, onCarModelChange: (String) -> Unit,
    carPlateNumber: String, onCarPlateNumberChange: (String) -> Unit,
    carColor: String, onCarColorChange: (String) -> Unit,
    onLicensePictureChange: (Uri?) -> Unit,
    onFinish: () -> Unit,
    onBack: () -> Unit
) {
    Text(text = "Vehicle Information", fontSize = 24.sp)
    Spacer(modifier = Modifier.height(16.dp))

    ImagePicker(
        onImageSelected = onLicensePictureChange,
        shape = RoundedCornerShape(8.dp),
        size = 200.dp
    )
    Spacer(modifier = Modifier.height(16.dp))

    OutlinedTextField(value = carBrand, onValueChange = onCarBrandChange, label = { Text("Car Brand") })
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(value = carModel, onValueChange = onCarModelChange, label = { Text("Car Model") })
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(value = carPlateNumber, onValueChange = onCarPlateNumberChange, label = { Text("Car Plate Number") })
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(value = carColor, onValueChange = onCarColorChange, label = { Text("Car Color") })
    Spacer(modifier = Modifier.height(16.dp))

    Row {
        TextButton(onClick = onBack) {
            Text("Back")
        }
        Spacer(modifier = Modifier.width(16.dp))
        Button(onClick = onFinish) {
            Text("Finish Registration")
        }
    }
}