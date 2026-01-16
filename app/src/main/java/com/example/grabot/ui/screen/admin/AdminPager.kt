package com.example.grabot.ui.screen.admin

import android.annotation.SuppressLint
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.grabot.ui.composables.TopDashboardBar
import com.example.grabot.ui.screen.auth.AuthViewModel
import kotlinx.coroutines.launch

sealed class AdminScreen(
    val title: String,
    val icon: ImageVector,
    val content: @Composable (NavHostController, AuthViewModel, AdminViewModel) -> Unit,
) {
    object Dashboard : AdminScreen("Dashboard", Icons.Filled.Home, { navController, authViewModel, adminViewModel ->
        AdminDashboardScreen(
            navController = navController,
            authViewModel = authViewModel,
            adminViewModel = adminViewModel
        )
    })
    object Bookings : AdminScreen("Bookings", Icons.Filled.List, { navController, authViewModel, adminViewModel ->
        AdminBookingListScreen(
            navController = navController,
            authViewModel = authViewModel,
            adminViewModel = adminViewModel
        )
    })
    object Users : AdminScreen("Users", Icons.Filled.People, { navController, authViewModel, adminViewModel ->
        AdminUserListScreen(
            navController = navController,
            authViewModel = authViewModel,
            adminViewModel = adminViewModel
        )
    })
    object Profile : AdminScreen("Profile", Icons.Filled.Person, { navController, authViewModel, adminViewModel ->
        AdminProfileScreen(
            navController = navController,
            authViewModel = authViewModel,
            adminViewModel = adminViewModel
        )
    })

    companion object {
        val items = listOf(Dashboard, Bookings, Users, Profile)
    }
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AdminPager(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    adminViewModel: AdminViewModel
) {
    val pagerState = rememberPagerState(pageCount = { AdminScreen.items.size })
    val coroutineScope = rememberCoroutineScope()

    val currentScreen by remember {
        derivedStateOf { AdminScreen.items[pagerState.currentPage] }
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.padding(start = 16.dp, top = 32.dp, end = 16.dp)) {
                TopDashboardBar(onLogout = { authViewModel.logout() })
            }
        },
        bottomBar = {
            AdminBottomNavigationBar(
                currentScreen = currentScreen,
                onItemSelected = { screen ->
                    val index = AdminScreen.items.indexOf(screen)
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(index)
                    }
                }
            )
        }
    ) { padding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) { pageIndex ->
            AdminScreen.items[pageIndex].content(navController, authViewModel, adminViewModel)
        }
    }
}

@Composable
fun AdminBottomNavigationBar(
    currentScreen: AdminScreen,
    onItemSelected: (AdminScreen) -> Unit
) {
    BottomAppBar(
        containerColor = Color.White,
        contentColor = Color.Black,
        modifier = Modifier.height(83.dp)
    ) {
        AdminScreen.items.forEach { screen ->
            val isSelected = currentScreen == screen

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .selectable(
                        selected = isSelected,
                        onClick = { onItemSelected(screen) },
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = screen.icon,
                    contentDescription = screen.title,
                    tint = if (isSelected) Color.Black else Color.LightGray,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = screen.title,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) Color.Black else Color.LightGray
                )
            }
        }
    }
}
