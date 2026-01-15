package com.example.grabot.ui.screen.auth
import com.example.grabot.ui.composables.WaveBackground
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.grabot.R

@Composable
fun LoginScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel
) {
    var isDarkMode by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("Isaac") }
    var password by remember { mutableStateOf("password123") }
    val authState = authViewModel.authState.observeAsState()
    val textColor = if (isDarkMode) Color.Black else Color.White
    val subtitleColor = if (isDarkMode) Color.White else Color.Black

    // simple animation trigger
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDarkMode) Color.Black else Color.White)
    ) {

        WaveBackground(isDarkMode = isDarkMode)




        Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        /* ===== BRANDING LOGO ===== */
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn() + scaleIn()
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = { isDarkMode = !isDarkMode }) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Theme",
                            tint = subtitleColor
                        )
                    }
                }

                Image(
                    painter = painterResource(
                        id = if (isDarkMode)
                            R.drawable.grabot_logo_light
                        else
                            R.drawable.grabot_logo_dark
                    ),
                    contentDescription = "GRABOT Logo",
                    modifier = Modifier.size(150.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "GRABOT",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color=subtitleColor
                )

                Text(
                    text = "Campus E-Hailing Made Easy",
                    fontSize = 15.sp,
                    color = subtitleColor
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))



        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = subtitleColor,
                unfocusedTextColor = subtitleColor,
                focusedBorderColor = subtitleColor,
                unfocusedBorderColor = subtitleColor.copy(alpha = 0.6f),
                focusedLabelColor = subtitleColor,
                unfocusedLabelColor = subtitleColor.copy(alpha = 0.6f),
                cursorColor = subtitleColor
        ))

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = subtitleColor,
                unfocusedTextColor = subtitleColor,
                focusedBorderColor = subtitleColor,
                unfocusedBorderColor = subtitleColor.copy(alpha = 0.6f),
                focusedLabelColor = subtitleColor,
                unfocusedLabelColor = subtitleColor.copy(alpha = 0.6f),
                cursorColor = subtitleColor)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { authViewModel.login(username, password) },
            enabled = authState.value != AuthState.Loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = subtitleColor,
                contentColor = textColor
            )
        ) {
            if (authState.value == AuthState.Loading) {
                CircularProgressIndicator(
                    color=subtitleColor,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Text("Login")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Don't have an account? ",
                color=subtitleColor)
            TextButton(onClick = { navController.navigate("signup") }) {
                Text(
                    text = "Sign up",
                    color = subtitleColor
                )
            }
        }

        TextButton(onClick = { navController.navigate("recovery") }) {
            Text(
                text = "Help, I can't login",
                color = subtitleColor
            )
        }
    }}
}
