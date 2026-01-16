package com.example.grabot.ui.screen.admin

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
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, fontSize = 12.sp, color = Color.Gray)
            if (isEditable) {
                TextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    textStyle = TextStyle(
                        fontSize = 16.sp,
                        color = Color.DarkGray,
                        fontWeight = FontWeight.Normal // Removed bold
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Color.Black
                    )
                )
            } else {
                Text(
                    text = value,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal, // Removed bold
                    color = Color.Black
                )
            }
        }
        if (isEditing) {
            Icon(
                imageVector = Icons.Default.Create,
                contentDescription = null,
                tint = if (isEditable) Color(0xFF4CAF50) else Color.DarkGray,
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onEditClick() }
            )
        }
    }
}

@Composable
fun InfoRow(
    title: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, fontSize = 14.sp, color = Color.Gray)
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal, // Removed bold
            color = if (value == "ADMIN") Color(0xFF007AFF) else Color.Black
        )
    }
}

@Composable
fun AdminProfileScreen(
    authViewModel: AuthViewModel,
    navController: NavHostController,
    modifier: Modifier = Modifier,
    adminViewModel: AdminViewModel
) {
    // 🔹 Get real user data from AuthViewModel
    val authState by GlobalVM.authViewModel.authState.observeAsState()
    val user = (authState as? AuthState.Success)?.user ?: return

    var isEditing by remember { mutableStateOf(false) }
    var isEmailEditable by remember { mutableStateOf(false) }
    var isPhoneEditable by remember { mutableStateOf(false) }

    // 🔹 State for editable fields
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
            text = "Admin Profile",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.DarkGray,
            modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
        )

        HorizontalDivider(thickness = 3.dp, color = Color.LightGray)
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = user.name,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 🔹 Profile Image with Picker support
        Box(
            contentAlignment = Alignment.BottomEnd,
            modifier = Modifier
                .size(200.dp)
                .clip(CircleShape)
                .border(2.dp, Color.Black, CircleShape)
        ) {
            if (isEditing) {
                // Use your existing ImagePicker component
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

        Text(text = "Username: ${user.username}", fontSize = 12.sp, color = Color.DarkGray)

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider()

        EditableRow(
            label = "Email",
            value = email,
            isEditable = isEmailEditable,
            onEditClick = { isEmailEditable = !isEmailEditable },
            onValueChange = { email = it },
            isEditing = isEditing,
            keyboardType = KeyboardType.Email
        )

        HorizontalDivider()

        EditableRow(
            label = "Phone",
            value = phone,
            isEditable = isPhoneEditable,
            onEditClick = { isPhoneEditable = !isPhoneEditable },
            onValueChange = { phone = it },
            isEditing = isEditing,
            keyboardType = KeyboardType.Phone
        )

        HorizontalDivider()

        InfoRow(
            title = "Privilege Level",
            value = user.manager?.privilegeLevel ?: "VIEWER"
        )


        Spacer(modifier = Modifier.weight(1f))

        // 🔹 Save Logic
        Button(
            onClick = {
                if (isEditing) {
                    // Close text fields
                    isEmailEditable = false
                    isPhoneEditable = false

                    // Call update API
                    authViewModel.updateUser(
                        email = email,
                        phone = phone,
                        profileImageUri = profileImageUri,
                        context = context
                    )
                }
                isEditing = !isEditing
            },
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isEditing) Color(0xFF4CAF50) else Color.LightGray,
                contentColor = if (isEditing) Color.White else Color.Black
            )
        ) {
            Text(text = if (isEditing) "Save" else "Edit")
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}