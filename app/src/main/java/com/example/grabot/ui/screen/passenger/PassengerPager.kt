package com.example.grabot.ui.screen.passenger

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
import androidx.compose.material.icons.filled.CarRental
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

sealed class Screen(
    val title: String,
    val icon: ImageVector,
    val content: @Composable (NavHostController, Modifier, AuthViewModel, PassengerViewModel) -> Unit
) {
    data object Rides : Screen("Rides", Icons.Default.CarRental, { navController, modifier, authViewModel, passengerViewModel ->
        PassengerDashboardScreen(
            navController = navController,
            modifier = modifier,
            authViewModel = authViewModel,
            passengerViewModel = passengerViewModel
        )
    })
    data object Profile : Screen("Profile", Icons.Default.Person, { navController, modifier, authViewModel, passengerViewModel ->
        PassengerProfileScreen(
            navController = navController,
            modifier = modifier,
            authViewModel = authViewModel,
            passengerViewModel = passengerViewModel
        )
    })

    companion object {
        val items = listOf(Rides, Profile)
    }
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PassengerPager(
    navController: NavHostController,
    modifier: Modifier,
    authViewModel: AuthViewModel,
    passengerViewModel: PassengerViewModel
) {
    val pagerState = rememberPagerState(pageCount = { Screen.items.size })
    val coroutineScope = rememberCoroutineScope()
    
    val currentScreen by remember {
        derivedStateOf { Screen.items[pagerState.currentPage] }
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.padding(start = 16.dp, top = 32.dp, end = 16.dp)) {
                TopDashboardBar(onLogout = { authViewModel.logout() })
            }
        },
        bottomBar = {
            BottomNavigationBar(
                currentScreen = currentScreen,
                onItemSelected = { screen ->
                    // 2. Bottom Bar Click Handler: Scrolls the Pager to the selected screen's index
                    val index = Screen.items.indexOf(screen)
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(index)
                    }
                }
            )
        }
    ) { paddingValues ->
        // 3. Horizontal Pager: The swipeable content area
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues) // Respect the padding from the Scaffold (for the Bottom Bar)
        ) { pageIndex ->
            // Get the screen corresponding to the current page index
            Screen.items[pageIndex].content(navController, modifier, authViewModel, passengerViewModel)
        }
    }
}

/**
 * The custom Bottom Navigation Bar Composable.
 */
@Composable
fun BottomNavigationBar(
    currentScreen: Screen,
    onItemSelected: (Screen) -> Unit
) {
    BottomAppBar(
        containerColor = Color.White,
        contentColor = Color.Black,
        modifier = Modifier.height(83.dp)
    ) {
        Screen.items.forEach { screen ->
            val isSelected = currentScreen == screen

            // Individual navigation item (Bottom Navigation Item)
            Column(
                modifier = Modifier
                    .weight(1f) // Distribute weight evenly between the two items
                    .fillMaxHeight()
                    .selectable(
                        selected = isSelected,
                        onClick = { onItemSelected(screen) },
                        // Optional: Add ripple effect here if desired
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