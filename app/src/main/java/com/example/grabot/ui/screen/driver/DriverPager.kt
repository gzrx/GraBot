package com.example.grabot.ui.screen.driver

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
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Payments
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

sealed class DriverScreen(
    val title: String,
    val icon: ImageVector,
    val content: @Composable (NavHostController, Modifier, AuthViewModel, DriverViewModel) -> Unit
) {
    object Dashboard : DriverScreen("Dashboard", Icons.Default.Dashboard, { navController, modifier, authViewModel, driverViewModel ->
        DriverDashboardScreen(
            navController = navController,
            modifier = modifier,
            authViewModel = authViewModel,
            driverViewModel = driverViewModel
        )
    })
    object AcceptedRides : DriverScreen("Accepted", Icons.Default.History, { navController, modifier, authViewModel, driverViewModel ->
        DriverAcceptedBookingView(
            navController = navController,
            modifier = modifier,
            authViewModel = authViewModel,
            driverViewModel = driverViewModel
        )
    })
    object Income : DriverScreen("Income", Icons.Default.Payments, { navController, modifier, authViewModel, driverViewModel ->
        DriverIncomeScreen(
            navController = navController,
            modifier = modifier,
            authViewModel = authViewModel,
            driverViewModel = driverViewModel
        )
    })
    object Profile : DriverScreen("Profile", Icons.Default.Person, { navController, modifier, authViewModel, driverViewModel ->
        DriverProfileScreen(
            navController = navController,
            modifier = modifier,
            authViewModel = authViewModel,
            driverViewModel = driverViewModel
        )
    })

    companion object {
        val items = listOf(Dashboard, AcceptedRides, Income, Profile)
    }
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DriverPager(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel,
    driverViewModel: DriverViewModel
) {
    val pagerState = rememberPagerState(pageCount = { DriverScreen.items.size })
    val coroutineScope = rememberCoroutineScope()

    val currentScreen by remember {
        derivedStateOf { DriverScreen.items[pagerState.currentPage] }
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.padding(start = 16.dp, top = 32.dp, end = 16.dp)) {
                TopDashboardBar(onLogout = { authViewModel.logout() })
            }
        },
        bottomBar = {
            DriverBottomNavigationBar(
                currentScreen = currentScreen,
                onItemSelected = { screen ->
                    val index = DriverScreen.items.indexOf(screen)
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(index)
                    }
                }
            )
        }
    ) { paddingValues ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) { pageIndex ->
            DriverScreen.items[pageIndex].content(navController, Modifier, authViewModel, driverViewModel)
        }
    }
}

@Composable
fun DriverBottomNavigationBar(
    currentScreen: DriverScreen,
    onItemSelected: (DriverScreen) -> Unit
) {
    BottomAppBar(
        containerColor = Color.White,
        contentColor = Color.Black,
        modifier = Modifier.height(83.dp)
    ) {
        DriverScreen.items.forEach { screen ->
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
