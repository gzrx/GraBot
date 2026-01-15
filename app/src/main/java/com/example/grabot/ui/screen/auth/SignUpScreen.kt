package com.example.grabot.ui.screen.auth

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.grabot.ui.composables.GrabotButton
import com.example.grabot.ui.composables.MinimalDialog
import com.example.grabot.ui.imageUpload.ImagePicker


@Composable
fun SignUpScreen(
    navController: NavHostController,
    modifier: Modifier,
    authViewModel: AuthViewModel
) {
    var step by remember { mutableIntStateOf(1) }

    val registrationViewModel = viewModel<RegistrationViewModel>()

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (step) {
            1 -> Step1_UserRoleSelection(
                onRoleSelected = { role ->
                    registrationViewModel.userRole = role
                    step = 2
                }
            )

            2 -> Step2_UserRegistrationForm(
                registrationViewModel = registrationViewModel,
                nextStep = { step = 3 },
                backStep = { step = 1 },
                exitRegister = { navController.popBackStack() }
            )

            3 -> Step3_VehicleRegistrationForm(
                registrationViewModel = registrationViewModel,
                onFinish = {
                    navController.popBackStack()
                },
                onBack = { step = 2 }
            )
        }
    }
}


@Composable
fun Step1_UserRoleSelection(onRoleSelected: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(100.dp)) // pushes GRABOT slightly below top

        // App title
        Text(
            text = "G R A B O T",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxHeight()
        ) {
            Text(
                text = "Registering as?",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(60.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { onRoleSelected("PASSENGER") },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1C1C1C),
                        contentColor = Color.White
                    )
                ) {
                    Text("Passenger")
                }
                Button(
                    onClick = { onRoleSelected("DRIVER") },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1C1C1C),
                        contentColor = Color.White
                    )
                ) {
                    Text("Driver")
                }
            }
        }
    }
}


@Composable
fun Step2_UserRegistrationForm(
    registrationViewModel: RegistrationViewModel,
    backStep: () -> Unit,
    nextStep: () -> Unit,
    exitRegister: () -> Unit,
) {
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }

    Text(text = "Create Your Account", fontSize = 24.sp)
    Spacer(modifier = Modifier.height(16.dp))

    ImagePicker(
        defaultUri = registrationViewModel.profileImageUri,
        onImageSelected = {
            registrationViewModel.profileImageUri = it

            it?.let {
                registrationViewModel.uploadProfileImage(
                    uri = it,
                    context = context
                )
            }
            showDialog = true
        },
        shape = CircleShape,
        size = 120.dp
    )
    Spacer(modifier = Modifier.height(16.dp))

    OutlinedTextField(
        value = registrationViewModel.userInfo.name,
        onValueChange = { registrationViewModel.updateUserInfo { copy(name = it) } },
        label = { Text("Name") }
    )
    Spacer(modifier = Modifier.height(16.dp))
    OutlinedTextField(
        value = registrationViewModel.userInfo.username,
        onValueChange = { registrationViewModel.updateUserInfo { copy(username = it) } },
        label = { Text("Username") })
    Spacer(modifier = Modifier.height(16.dp))

    var passwordValid by remember { mutableStateOf(true) }
    OutlinedTextField(
        value = registrationViewModel.userInfo.password,
        onValueChange = {
            registrationViewModel.updateUserInfo { copy(password = it) }
            passwordValid = it.matches("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,}$".toRegex())
                        },
        label = { Text("Password") },
        visualTransformation = PasswordVisualTransformation(),
        supportingText = { if (!passwordValid) Text("Password must be at least 6 characters and contain at least a letter and number") },
        isError = !passwordValid
    )
    //Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = registrationViewModel.userInfo.mobilePhone,
        onValueChange = { registrationViewModel.updateUserInfo { copy(mobilePhone = it) } },
        label = { Text("Mobile Phone") })
    Spacer(modifier = Modifier.height(16.dp))
    OutlinedTextField(
        value = registrationViewModel.userInfo.email,
        onValueChange = { registrationViewModel.updateUserInfo { copy(email = it) } },
        label = { Text("Email") })
    Spacer(modifier = Modifier.height(32.dp))




    Row {
        GrabotButton(
            onClick = {
                backStep()
            },
            modifier = Modifier.width(150.dp)
        ) {
            Text("Back")
        }
        Spacer(modifier = Modifier.width(16.dp))

        if (registrationViewModel.userRole == "PASSENGER") {
            GrabotButton(
                onClick = {
                    registrationViewModel.registerPassenger()
                    showDialog = true
                },
                modifier = Modifier.width(150.dp)
            ) {
                Text("Register")
            }
        } else {
            GrabotButton(
                onClick = {
                    nextStep()
                },
                modifier = Modifier.width(150.dp)
            ) {
                Text("Next")
            }
        }
    }

    val registerState = registrationViewModel.registerState.observeAsState()


    if (showDialog) {
        when (val result = registerState.value) {
            is RegisterState.Loading -> {
                MinimalDialog(
                    onDismissRequest = {}
                ) {
                    CircularProgressIndicator()
                }
            }

            is RegisterState.Success -> {

                MinimalDialog(
                    onDismissRequest = {
                        showDialog = false
                        exitRegister()

                    }
                ) {
                    Text(
                        text = "Registration Successful",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }


            }

            is RegisterState.Error -> {

                MinimalDialog(
                    onDismissRequest = {
                        showDialog = !showDialog
                        registrationViewModel.setRegisterState(RegisterState.Idle)
                    }
                ) {

                    Text(
                        text = "Registration Error: ${result.message}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
            }

            else -> {

            }
        }

        val uploadState = registrationViewModel.uploadState.observeAsState()



        when (val result = uploadState.value) {
            is UploadState.Loading -> {
                MinimalDialog(
                    onDismissRequest = {}
                ) {
                    CircularProgressIndicator()
                }
            }

            is UploadState.Success -> {
                MinimalDialog(
                    onDismissRequest = {
                        showDialog = false
                        registrationViewModel.setUploadState(UploadState.Idle)
                    }
                ) {
                    Text(
                        text = "Upload Successful",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

            }

            is UploadState.Error -> {
                MinimalDialog(
                    onDismissRequest = {
                        showDialog = false
                        registrationViewModel.setUploadState(UploadState.Idle)
                    }
                ) {

                    Text(
                        text = "Upload Error: ${result.message}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
            }

            else -> {}
        }

    }
    Log.d("register", showDialog.toString())
}

@Composable
fun Step3_VehicleRegistrationForm(
    registrationViewModel: RegistrationViewModel,
    onFinish: () -> Unit,
    onBack: () -> Unit
) {


    var showDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Text(text = "Vehicle Information", fontSize = 24.sp)
    Spacer(modifier = Modifier.height(16.dp))

    ImagePicker(
        onImageSelected = {
            registrationViewModel.licenseImageUri = it

            it?.let {
                registrationViewModel.uploadLicense(
                    uri = it,
                    context = context
                )
            }
            showDialog = true
        },
        shape = RoundedCornerShape(8.dp),
        size = 200.dp
    )
    Spacer(modifier = Modifier.height(16.dp))

    OutlinedTextField(
        value = registrationViewModel.driverInfo.carBrand,
        onValueChange = { registrationViewModel.updateDriverInfo { copy(carBrand = it) } },
        label = { Text("Car Brand") })
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = registrationViewModel.driverInfo.carModel,
        onValueChange = { registrationViewModel.updateDriverInfo { copy(carModel = it) } },
        label = { Text("Car Model") })
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = registrationViewModel.driverInfo.carPlateNumber,
        onValueChange = { registrationViewModel.updateDriverInfo { copy(carPlateNumber = it) } },
        label = { Text("Car Plate Number") })
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = registrationViewModel.driverInfo.carColor,
        onValueChange = { registrationViewModel.updateDriverInfo { copy(carColor = it) } },
        label = { Text("Car Color") })
    Spacer(modifier = Modifier.height(16.dp))



    Row {
        GrabotButton(
            onClick = onBack,
            modifier = Modifier.width(150.dp)
        ) {
            Text("Back")
        }
        Spacer(modifier = Modifier.width(16.dp))
        GrabotButton(
            onClick = {
                showDialog = true
                registrationViewModel.registerDriver()
            },
            modifier = Modifier.width(150.dp)
        ) {
            Text("Register")
        }
    }

    val registerState = registrationViewModel.registerState.observeAsState()


    if (showDialog) {
        when (val result = registerState.value) {
            is RegisterState.Loading -> {
                MinimalDialog(
                    onDismissRequest = {

                    }
                ) {
                    CircularProgressIndicator()
                }
            }

            is RegisterState.Success -> {

                MinimalDialog(
                    onDismissRequest = {
                        showDialog = false
                        onFinish()

                    }
                ) {
                    Text(
                        text = "Registration Successful",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }


            }

            is RegisterState.Error -> {

                MinimalDialog(
                    onDismissRequest = {
                        showDialog = false
                    }
                ) {

                    Text(
                        text = "Registration Error: ${result.message}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
            }

            else -> {

            }
        }

        val uploadState = registrationViewModel.uploadState.observeAsState()

        when (val result = uploadState.value) {
            is UploadState.Loading -> {
                MinimalDialog(
                    onDismissRequest = {}
                ) {
                    CircularProgressIndicator()
                }
            }

            is UploadState.Success -> {
                MinimalDialog(
                    onDismissRequest = { showDialog = false }
                ) {
                    Text(
                        text = "Upload Successful",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

            }

            is UploadState.Error -> {
                MinimalDialog(
                    onDismissRequest = {
                        showDialog = false
                    }
                ) {

                    Text(
                        text = "Upload Error: ${result.message}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
            }

            else -> {}
        }
        Log.d("register", showDialog.toString())


    }
}

