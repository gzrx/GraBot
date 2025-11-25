package com.example.grabot.ui.screen.auth

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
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
                carBrand = vm.driverInfo.carBrand,
                onCarBrandChange = { vm.updateDriverInfo { copy(carBrand = it) } },
                carModel = vm.driverInfo.carModel,
                onCarModelChange = { vm.updateDriverInfo { copy(carModel = it) } },
                carPlateNumber = vm.driverInfo.carPlateNumber,
                onCarPlateNumberChange = { vm.updateDriverInfo { copy(carPlateNumber = it) } },
                carColor = vm.driverInfo.carColor,
                onCarColorChange = { vm.updateDriverInfo { copy(carColor = it) } },
                onLicensePictureChange = {
                    // TODO: upload driver license
                },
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
    Button(onClick = { onRoleSelected("PASSENGER") }) {
        Text("Passenger")
    }
    Spacer(modifier = Modifier.height(16.dp))
    Button(onClick = { onRoleSelected("DRIVER") }) {
        Text("Driver")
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
                ){
                    Text("Registration Successful")
                }


            }

            is RegisterState.Error -> {

                MinimalDialog(
                    onDismissRequest = {
                        showDialog = false
                    }
                ){

                    Text("Registration Error: ${result.message}")
                }
            }

            else -> {

            }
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

    OutlinedTextField(
        value = carBrand,
        onValueChange = onCarBrandChange,
        label = { Text("Car Brand") })
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = carModel,
        onValueChange = onCarModelChange,
        label = { Text("Car Model") })
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = carPlateNumber,
        onValueChange = onCarPlateNumberChange,
        label = { Text("Car Plate Number") })
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = carColor,
        onValueChange = onCarColorChange,
        label = { Text("Car Color") })
    Spacer(modifier = Modifier.height(16.dp))

    Row {
        TextButton(onClick = onBack) {
            Text("Back")
        }
        Spacer(modifier = Modifier.width(16.dp))
        Button(onClick = onFinish) {
            Text("Register")
        }
    }
}

@Composable
fun MinimalDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    contents: @Composable ColumnScope.() -> Unit = {}
) {
    Dialog(onDismissRequest = { onDismissRequest() }) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .height(400.dp)
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
        ) {

            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
                content = contents
            )
        }

    }
}