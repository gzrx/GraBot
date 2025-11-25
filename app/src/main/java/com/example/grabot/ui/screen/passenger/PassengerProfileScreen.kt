package com.example.grabot.ui.screen.passenger

import android.R
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.PhotoCamera // New icon for photo change
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.grabot.ui.composables.ImagePicker
import com.example.grabot.ui.screen.auth.AuthViewModel

// 🚨 NOTE: Placeholder ImagePicker updated to accept Uri?
@Composable
fun ImagePicker(
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    size: Dp = 120.dp,
    onImageSelected: (Uri?) -> Unit,
    isClickable: Boolean = true,
) {
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
        onImageSelected(uri)
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Color.Gray)
            .clickable { if(isClickable) launcher.launch("image/*") },
        contentAlignment = Alignment.Center
    ) {
        if (imageUri != null) {
            Image(
                painter = rememberAsyncImagePainter(imageUri),
                contentDescription = "Selected Image",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size)
            )
        } else {
            Text(text = "Select Image", color = Color.White)
        }
    }
}


@Composable
fun PassengerProfileScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel
) {
    // 1. Main State: Controls Edit/Save Button Text and shows/hides pencils
    var isEditing by remember { mutableStateOf(false) }

    // 2. Per-Field States: Controls whether a specific field is an OutlinedTextField
    var isUsernameEditable by remember { mutableStateOf(false) }
    var isEmailEditable by remember { mutableStateOf(false) }
    var isPhoneEditable by remember { mutableStateOf(false) }

    // 3. Data States
    var name by remember { mutableStateOf("Aiman Tino") }
    var username by remember { mutableStateOf("aimanttno") }
    var email by remember { mutableStateOf("aimantino@example.com") }
    var phone by remember { mutableStateOf("01133101765") }

    // 4. State for Profile Picture URI (stores the URI of the selected image)
    var profileImageUri by remember { mutableStateOf<Uri?>(null) }


    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F7F7))
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ... (Profile Header) ...
        Text(
            text = "Profile",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.DarkGray,
            modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
        )
        Divider(color = Color.LightGray, thickness = 3.dp)
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = name,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.DarkGray,
        )
        Spacer(modifier = Modifier.height(24.dp))

        // --- Profile Picture Section (Using ImagePicker with Camera Overlay) ---
        Box(
            contentAlignment = Alignment.BottomEnd,
            modifier = Modifier.size(120.dp)
        ) {


            // 🌟 Camera Icon Overlay when Editing 🌟
            ImagePicker(

                onImageSelected = {
                    (Icons.Default.Create)
                },
                shape = RoundedCornerShape(8.dp),
                size = 200.dp,
                isClickable = isEditing
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Username Display/Edit ---
        Row(
            modifier = Modifier.fillMaxWidth(0.9f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isUsernameEditable) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 12.sp, color = Color.Black),
                    modifier = Modifier.weight(1f)
                )
            } else {
                Text(
                    text = username,
                    fontSize = 12.sp,
                    color = Color.DarkGray,
                    modifier = Modifier.weight(1f)
                )
            }
            if (isEditing) {
                Icon(
                    imageVector = Icons.Default.Create,
                    contentDescription = "Edit Username",
                    tint = if (isUsernameEditable) Color(0xFF4CAF50) else Color.DarkGray,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .clickable { isUsernameEditable = !isUsernameEditable }
                )
            }
        }

        Divider(color = Color.LightGray, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))
        Spacer(modifier = Modifier.height(8.dp))

        // --- Email & Phone Display/Edit ---
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(0.95f)
        ) {
            // --- Email Field (50% width) ---
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(0.5f)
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
                        modifier = Modifier.weight(1f)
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

            Text(
                text = "  |  ",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            // --- Phone Field (50% width) ---
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(0.5f)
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
                        modifier = Modifier.weight(1f)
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
        }

        Spacer(modifier = Modifier.height(8.dp))
        Divider(color = Color.LightGray, thickness = 1.dp)
        Spacer(modifier = Modifier.weight(1f))

        // --- Edit / Save Button ---
        Button(
            onClick = {
                if (isEditing) {
                    // 🚨 SAVE LOGIC HERE 🚨
                    println("SAVING: User=$username, Email=$email, Phone=$phone, Image URI=$profileImageUri")
                    // Reset per-field edit states when saving
                    isUsernameEditable = false
                    isEmailEditable = false
                    isPhoneEditable = false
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