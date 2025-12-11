package com.example.grabot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.grabot.api.RetrofitInstance
import com.example.grabot.ui.AppNavigation
import com.example.grabot.ui.screen.auth.AuthViewModel
import com.example.grabot.ui.theme.GraBotTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RetrofitInstance.init(this)


        enableEdgeToEdge()
        setContent {
            GraBotTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(
                        Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

object GlobalVM {
    lateinit var authViewModel: AuthViewModel
}
