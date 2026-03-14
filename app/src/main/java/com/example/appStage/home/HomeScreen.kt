package com.example.appStage.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import com.example.appStage.AppRoutes
import com.google.firebase.auth.FirebaseAuth

@Composable
fun HomeScreen(navController: NavController) {
    val currentUser = FirebaseAuth.getInstance().currentUser
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        data class BottomNavItem(val route: String, val label: String, val icon: ImageVector)

        val bottomNavItems = listOf(
            BottomNavItem(AppRoutes.PROFILE_SCREEN, "Profile", Icons.Default.Person),
           BottomNavItem(AppRoutes.GROUP_SCREEN, "Group", Icons.Default.Group),
            BottomNavItem(AppRoutes.MESSAGES_SCREEN, "Messages", Icons.Default.Message))
        Button(onClick = {
            navController.navigate(AppRoutes.PROFILE_SCREEN)
        }) {
            Text("Mon Profile")
        }

        Text(text = currentUser?.email ?: "User not logged in")

    }
}