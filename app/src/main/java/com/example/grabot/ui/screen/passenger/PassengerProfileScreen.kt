package com.example.grabot.ui.screen.passenger

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
fun PassengerProfileScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel,
    passengerViewModel: PassengerViewModel
) {
    var isEditing by remember { mutableStateOf(false) }

    val authState = GlobalVM.authViewModel.authState.observeAsState()
    //val user = (authState.value as AuthState.Success).user
    val user = if (authState.value is AuthState.Success) (authState.value as AuthState.Success).user else null

    if (user == null) return

    var isEmailEditable by remember { mutableStateOf(false) }
    var isPhoneEditable by remember { mutableStateOf(false) }

    var username by remember { mutableStateOf(user.username) }
    var email by remember { mutableStateOf(user.email) }
    var phone by remember { mutableStateOf(user.phone) }

    var profileImageUri by remember { mutableStateOf<Uri?>(null) }

    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
//            .background(Color(0xFFF7F7F7))
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Profile",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.DarkGray,
            modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
        )
        HorizontalDivider(color = Color.LightGray, thickness = 3.dp)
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

            if(isEditing){
                ImagePicker(
                    defaultUri = null,
                    shape = CircleShape,
                    size = 200.dp,
                    modifier = Modifier,
                    onImageSelected = {
                        profileImageUri = it
                    }
                )
            }else{
                AsyncImage(
                    model = "https://128.199.120.76/${user.profileImageUrl}",
                    contentDescription = "Selected Image",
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

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            thickness = 1.dp,
            color = Color.LightGray
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .weight(0.5f)

        ) {
            if (isEmailEditable) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    textStyle = TextStyle(fontSize = 12.sp, color = Color.Black),
                    modifier = Modifier.weight(1f)
                )
            } else {
                Text(
                    text = email,
                    fontSize = 12.sp,
                    color = Color.DarkGray,
                    modifier = Modifier
                        .weight(1f)
                        //.padding(vertical = 22.dp)
                )
            }
            if (isEditing) {
                Icon(
                    imageVector = Icons.Default.Create,
                    contentDescription = "Edit Email",
                    tint = if (isEmailEditable) Color(0xFF4CAF50) else Color.DarkGray,
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .clickable { isEmailEditable = !isEmailEditable }
                )
            }
        }

        HorizontalDivider(color = Color.LightGray, thickness = 1.dp)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .weight(0.5f)
        ) {
            if (isPhoneEditable) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    textStyle = TextStyle(fontSize = 12.sp, color = Color.Black),
                    modifier = Modifier.weight(1f)
                )
            } else {
                Text(
                    text = phone,
                    fontSize = 12.sp,
                    color = Color.DarkGray,
                    modifier = Modifier
                        .weight(1f)
                        //.padding(vertical = 22.dp)
                )
            }
            if (isEditing) {
                Icon(
                    imageVector = Icons.Default.Create,
                    contentDescription = "Edit Phone",
                    tint = if (isPhoneEditable) Color(0xFF4CAF50) else Color.DarkGray,
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .clickable { isPhoneEditable = !isPhoneEditable }
                )
            }
        }

        HorizontalDivider(color = Color.LightGray, thickness = 1.dp)
        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                if (isEditing) {
                    isEmailEditable = false
                    isPhoneEditable = false
                    authViewModel.updateUser(email, phone,profileImageUri, context)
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