package com.example.grabot.ui.screen.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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

data class UserItem(
    val userId: String,
    val role: String,
    val name: String,
    val phone: String,
    val email: String
)

@Composable
fun UserListScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    var users by remember {
        mutableStateOf(
            listOf(
                UserItem("12345", "Driver", "Muhammad Iman Afiq Bin Shahrul", "+60-196535285", "afiqiman321@gmail.com"),
                UserItem("U002", "Passenger", "Yvette Tan", "0198765432", "yvette@grabot.com"),
            )
        )
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("Type") }

    val filteredUsers = users.filter { user ->
        (user.name.contains(searchQuery, ignoreCase = true) ||
                user.userId.contains(searchQuery, ignoreCase = true)) &&
                (selectedRole == "Type" || user.role == selectedRole)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(20.dp)
    ) {
        // --- Search Bar ---
        TextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search user", color = Color(0xFF7D8FA9)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF7D8FA9)) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                // This makes the typed text black
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,

                // Keeps the background light grey as per the image
                focusedContainerColor = Color(0xFFF1F4F8),
                unfocusedContainerColor = Color(0xFFF1F4F8),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // --- Role Filter Dropdown ---
        var expanded by remember { mutableStateOf(false) }
        Box {
            Surface(
                onClick = { expanded = true },
                color = Color(0xFFF1F4F8),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = selectedRole, color = Color.Black)
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = null)
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                listOf("Type", "Driver", "Passenger").forEach { role ->
                    DropdownMenuItem(text = { Text(role) }, onClick = {
                        selectedRole = role
                        expanded = false
                    })
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- User List ---
        LazyColumn(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            items(filteredUsers) { user ->
                UserCard(user = user, onDelete = {
                    users = users.filter { it.userId != user.userId }
                })
            }
        }
    }
}

@Composable
fun UserCard(user: UserItem, onDelete: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "User ID: ${user.userId}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = user.role,
                    fontSize = 14.sp,
                    color = Color(0xFF7D8FA9)
                )
            }
            Icon(
                imageVector = Icons.Default.ArrowForwardIos,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Data Rows
        UserDetailRow(label = "Name", value = user.name)
        UserDetailRow(label = "Phone No.", value = user.phone)
        UserDetailRow(label = "Email", value = user.email)

        // Delete Button
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            Button(
                onClick = onDelete,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun UserDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color(0xFF7D8FA9), fontSize = 14.sp)
        Text(text = value, color = Color.Black, fontSize = 14.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
    }
}