package com.example.grabot.ui.screen.driver

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.grabot.GlobalVM
import com.example.grabot.ui.imageUpload.ImagePicker
import com.example.grabot.ui.screen.auth.AuthState
import com.example.grabot.ui.screen.auth.AuthViewModel

@Composable
fun DriverProfileScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel,
    driverViewModel: DriverViewModel
) {
    var isEditing by remember { mutableStateOf(false) }

    val authState = GlobalVM.authViewModel.authState.observeAsState()
    val user = (authState.value as? AuthState.Success)?.user ?: return

    var isEmailEditable by remember { mutableStateOf(false) }
    var isPhoneEditable by remember { mutableStateOf(false) }
    var isCarBrandEditable by remember { mutableStateOf(false) }
    var isCarModelEditable by remember { mutableStateOf(false) }
    var isNumberPlateEditable by remember { mutableStateOf(false) }
    var isCarColorEditable by remember { mutableStateOf(false) }

    var username by remember { mutableStateOf(user.username) }
    var email by remember { mutableStateOf(user.email) }
    var phone by remember { mutableStateOf(user.phone) }

    var carModel by remember { mutableStateOf(user.driver?.model ?: "") }
    var carBrand by remember { mutableStateOf(user.driver?.carBrand ?: "") }
    var numberPlate by remember { mutableStateOf(user.driver?.platNumber ?: "") }
    var carColor by remember { mutableStateOf(user.driver?.carColor ?: "") }

    var profileImageUri by remember { mutableStateOf<Uri?>(null) }
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
 //           .background(Color(0xFFF7F7F7))
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
        ,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
//        Text(
//            text = "Driver Profile",
//            fontSize = 20.sp,
//            fontWeight = FontWeight.Bold,
//            color = Color.DarkGray,
//            modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
//        )

//        HorizontalDivider(color = Color.LightGray, thickness = 3.dp)
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = user.name,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.DarkGray,
        )
        Spacer(modifier = Modifier.height(24.dp))

        Box(
            contentAlignment = Alignment.BottomEnd,
            modifier = Modifier
                .size(200.dp)
                .clip(CircleShape)
                .border(2.dp, Color.Black, CircleShape)
        ) {
            if (isEditing) {
                ImagePicker(
                    defaultUri = null,
                    shape = CircleShape,
                    size = 200.dp,
                    modifier = Modifier,
                    onImageSelected = { profileImageUri = it }
                )
            } else {
                AsyncImage(
                    model = "https://128.199.120.76/${user.profileImageUrl}",
                    contentDescription = "Profile Image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = username,
                fontSize = 12.sp,
                color = Color.DarkGray,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = Color.LightGray, thickness = 1.dp)

        EditableRow(
            value = email,
            isEditable = isEmailEditable,
            onEditClick = { isEmailEditable = !isEmailEditable },
            onValueChange = { email = it },
            isEditing = isEditing,
            keyboardType = KeyboardType.Email,
            label = "Email"
        )

        HorizontalDivider(color = Color.LightGray, thickness = 1.dp)

        EditableRow(
            value = phone,
            isEditable = isPhoneEditable,
            onEditClick = { isPhoneEditable = !isPhoneEditable },
            onValueChange = { phone = it },
            isEditing = isEditing,
            keyboardType = KeyboardType.Phone,
            label = "Phone"
        )

        HorizontalDivider(color = Color.LightGray, thickness = 1.dp)

        EditableRow(
            value = carBrand,
            isEditable = isCarBrandEditable,
            onEditClick = { isCarBrandEditable = !isCarBrandEditable },
            onValueChange = { carBrand = it },
            isEditing = isEditing,
            label = "Car Model"
        )

        HorizontalDivider(color = Color.LightGray, thickness = 1.dp)

        EditableRow(
            value = carModel,
            isEditable = isCarModelEditable,
            onEditClick = { isCarModelEditable = !isCarModelEditable },
            onValueChange = { carModel = it },
            isEditing = isEditing,
            label = "Car Model"
        )

        HorizontalDivider(color = Color.LightGray, thickness = 1.dp)

        EditableRow(
            value = numberPlate,
            isEditable = isNumberPlateEditable,
            onEditClick = { isNumberPlateEditable = !isNumberPlateEditable },
            onValueChange = { numberPlate = it },
            isEditing = isEditing,
            label = "Number Plate"
        )

        HorizontalDivider(color = Color.LightGray, thickness = 1.dp)

        EditableRow(
            value = carColor,
            isEditable = isCarColorEditable,
            onEditClick = { isCarColorEditable = !isCarColorEditable },
            onValueChange = { carColor = it },
            isEditing = isEditing,
            label = "Car Color"
        )

        HorizontalDivider(color = Color.LightGray, thickness = 1.dp)
        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                if (isEditing) {
                    isEmailEditable = false
                    isPhoneEditable = false
                    isCarBrandEditable = false
                    isCarModelEditable = false
                    isNumberPlateEditable = false
                    isCarColorEditable = false

                    driverViewModel.updateDriverDetails(
                        driverId = user.username,
                        model = carModel,
                        carBrand = carBrand,
                        plate = numberPlate,
                        color = carColor
                    )
                    authViewModel.updateUser(
                        email,
                        phone,
                        profileImageUri,
                        context
                    )

                }
                isEditing = !isEditing
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isEditing) Color(0xFF4CAF50) else Color.LightGray,
                contentColor = if (isEditing) Color.White else Color.Black
            ),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(48.dp)
        ) {
            Text(text = if (isEditing) "Save" else "Edit")
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun EditableRow(
    label: String,
    value: String,
    isEditable: Boolean,
    onEditClick: () -> Unit,
    onValueChange: (String) -> Unit,
    isEditing: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .height(56.dp)
    ) {
        if (isEditable) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = { Text(label) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                textStyle = TextStyle(fontSize = 12.sp, color = Color.Black),
                modifier = Modifier.weight(1f)
            )
        } else {
            Text(
                text = value,
                fontSize = 12.sp,
                color = Color.DarkGray,
                modifier = Modifier
                    .weight(1f)
            )
        }
        if (isEditing) {
            Icon(
                imageVector = Icons.Default.Create,
                contentDescription = "Edit $label",
                tint = if (isEditable) Color(0xFF4CAF50) else Color.DarkGray,
                modifier = Modifier
                    .padding(start = 4.dp)
                    .clickable { onEditClick() }
            )
        }
    }
}