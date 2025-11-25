package com.example.grabot.ui.screen.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.grabot.ui.component.MinimalDialog
import com.example.grabot.ui.composables.ImagePicker


@Composable
fun SignUpScreen(
    navController: NavHostController,
    modifier: Modifier,
    authViewModel: AuthViewModel
) {
    var step by remember { mutableIntStateOf(1) }

    // State for Step 2
    val vm = viewModel<RegistrationViewModel>()

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (step) {
            1 -> Step1_UserRoleSelection(
                onRoleSelected = { role ->
                    vm.userRole = role
                    step = 2
                }
            )

            2 -> Step2_UserRegistrationForm(
                vm = vm,
                nextStep = { step = 3 },
                backStep = { step = 1 },
                exitRegister = { navController.popBackStack() }
            )

            3 -> Step3_VehicleRegistrationForm(
                vm = vm,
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
                style = MaterialTheme.typography.bodyMedium ,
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
    vm: RegistrationViewModel,
    backStep: () -> Unit,
    nextStep: () -> Unit,
    exitRegister: () -> Unit,
) {
    Text(text = "Create Your Account", fontSize = 24.sp)
    Spacer(modifier = Modifier.height(16.dp))

    ImagePicker(
        onImageSelected = {
            // TODO: pfp upload
        },
        shape = CircleShape,
        size = 120.dp
    )
    Spacer(modifier = Modifier.height(16.dp))

    OutlinedTextField(
        value = vm.userInfo.name,
        onValueChange = { vm.updateUserInfo { copy(name = it) } },
        label = { Text("Name") }
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = vm.userInfo.username,
        onValueChange = { vm.updateUserInfo { copy(username = it) } },
        label = { Text("Username") })
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = vm.userInfo.password,
        onValueChange = { vm.updateUserInfo { copy(password = it) } },
        label = { Text("Password") },
        visualTransformation = PasswordVisualTransformation()
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = vm.userInfo.mobilePhone,
        onValueChange = { vm.updateUserInfo { copy(mobilePhone = it) } },
        label = { Text("Mobile Phone") })
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = vm.userInfo.email,
        onValueChange = { vm.updateUserInfo { copy(email = it) } },
        label = { Text("Email") })
    Spacer(modifier = Modifier.height(16.dp))


    var showDialog by remember { mutableStateOf(false) }

    Row {
        TextButton(
            onClick = {
                backStep()
            }
        ) {
            Text("Back")
        }
        Spacer(modifier = Modifier.width(16.dp))

        if (vm.userRole == "PASSENGER") {
            Button(
                onClick = {
                    vm.registerPassenger()
                    showDialog = true
                }
            ) {
                Text("Register")
            }
        } else {
            Button(
                onClick = {
                    nextStep()
                }
            ) {
                Text("Next")
            }
        }
    }

    val registerState = vm.registerState.observeAsState()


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


    }
}

@Composable
fun Step3_VehicleRegistrationForm(
    vm: RegistrationViewModel,
    onFinish: () -> Unit,
    onBack: () -> Unit
) {
    Text(text = "Vehicle Information", fontSize = 24.sp)
    Spacer(modifier = Modifier.height(16.dp))

    ImagePicker(
        onImageSelected = {

        },
        shape = RoundedCornerShape(8.dp),
        size = 200.dp
    )
    Spacer(modifier = Modifier.height(16.dp))

    OutlinedTextField(
        value = vm.driverInfo.carBrand,
        onValueChange = { vm.updateDriverInfo { copy(carBrand = it) } },
        label = { Text("Car Brand") })
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = vm.driverInfo.carModel,
        onValueChange = { vm.updateDriverInfo { copy(carModel = it) } },
        label = { Text("Car Model") })
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = vm.driverInfo.carPlateNumber,
        onValueChange = { vm.updateDriverInfo { copy(carPlateNumber = it) } },
        label = { Text("Car Plate Number") })
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = vm.driverInfo.carColor,
        onValueChange = { vm.updateDriverInfo { copy(carColor = it) } },
        label = { Text("Car Color") })
    Spacer(modifier = Modifier.height(16.dp))


    var showDialog by remember { mutableStateOf(false) }

    Row {
        TextButton(onClick = onBack) {
            Text("Back")
        }
        Spacer(modifier = Modifier.width(16.dp))
        Button(onClick = {
            showDialog = true
            vm.registerDriver()
        }) {
            Text("Register")
        }
    }

    val registerState = vm.registerState.observeAsState()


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


    }
}

