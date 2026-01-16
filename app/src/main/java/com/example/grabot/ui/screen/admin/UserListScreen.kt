package com.example.grabot.ui.screen.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.grabot.model.User
import com.example.grabot.ui.screen.auth.AuthViewModel

data class UserItem(
    val userId: String,
    val role: String,
    val name: String,
    val phone: String,
    val email: String
)

@Composable
fun AdminUserListScreen(
    navController: NavHostController,
    adminViewModel: AdminViewModel,
    authViewModel: AuthViewModel
) {
    val state = adminViewModel.userListState
    var searchQuery by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("Type") }

    // Refresh when filter changes
    LaunchedEffect(selectedRole) {
        adminViewModel.refreshUsers(role = selectedRole)
    }

    // Local filtering for the search bar (filtering what's already loaded)
    val displayList = state.users.filter { user ->
        user.name.contains(searchQuery, ignoreCase = true) ||
                user.username.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
//            .background(Color(0xFFF8F9FA)) // Matched background color
            .padding(horizontal = 16.dp)
    ) {
        // Search Bar (Styling matched to Booking Screen)
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            placeholder = { Text("Search users", color = Color.Gray) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0x80F1F3F4),
                unfocusedContainerColor = Color(0x80F1F3F4),
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Role Filter Chip
        var expanded by remember { mutableStateOf(false) }
        Box {
            FilterChip(
                selected = selectedRole != "Type",
                onClick = { expanded = true },
                label = { Text(selectedRole) },
                trailingIcon = { Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                listOf("Type", "DRIVER", "PASSENGER", "MANAGER").forEach { role ->
                    DropdownMenuItem(text = { Text(role) }, onClick = {
                        selectedRole = role
                        expanded = false
                    })
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Paginated User List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            itemsIndexed(displayList) { index, user ->
                UserCard(
                    user = user,
                    onClick = { navController.navigate("admin_user_details/${user.username}") }
                )

                // Trigger pagination: If we are near the end of the loaded list
                if (index >= state.users.size - 1 && !state.isLoading && !state.endReached) {
                    adminViewModel.loadNextUsers(role = selectedRole)
                }
            }

            // Loading Indicator at bottom
            if (state.isLoading) {
                item {
                    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(strokeWidth = 2.dp)
                    }
                }
            }

            // Empty State
            if (!state.isLoading && displayList.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No users found", color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun UserCard(user: User, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "User ID: ${user.username}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(text = user.userRole, color = Color.Gray, fontSize = 14.sp)
                }
                Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            UserDetailRow("Name", user.name)
            UserDetailRow("Email", user.email)
            UserDetailRow("Phone", user.phone)
        }
    }
}

@Composable
fun UserDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
        ,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color(0xFF7D8FA9), fontSize = 14.sp)
        Text(text = value, color = Color.Black, fontSize = 14.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
    }
}