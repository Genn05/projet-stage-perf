package com.example.appStage.profile

import androidx.compose.foundation.BorderStroke
import androidx. compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape. CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose. material.icons.filled.Email
import androidx.compose.material. icons.filled.ExitToApp
import androidx.compose.material. icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime. Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose. ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit. sp
import coil.compose. AsyncImage

@Composable
fun ProfileScreenUI(
    name: String,
    email: String,
    avatarUrl: String?,
    isLoading: Boolean,
    onLogoutClick: () -> Unit
) {
    val darkGray = Color(0xFF2C2C2C)
    val scrollState = rememberScrollState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF2C2C2C)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement. Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Mon Profil",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier. height(32.dp))

            // Avatar
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.Cyan,
                    modifier = Modifier.size(120.dp)
                )
            } else {
                avatarUrl?.let {
                    AsyncImage(
                        model = it,
                        contentDescription = "Avatar utilisateur",
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .border(BorderStroke(3.dp, Color.Cyan), CircleShape)
                    )
                } ?: Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Default avatar",
                    modifier = Modifier
                        . size(120.dp)
                        .border(BorderStroke(3.dp, Color.Gray), CircleShape)
                        . padding(20.dp),
                    tint = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Nom Field (style Login)
            OutlinedTextField(
                value = name,
                onValueChange = {},
                label = { Text("Nom", color = Color.Gray) },
                singleLine = true,
                readOnly = true,
                enabled = false,
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color. Cyan,
                    unfocusedBorderColor = Color.Gray,
                    disabledBorderColor = Color. Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    disabledTextColor = Color.White,
                    disabledLabelColor = Color.Gray,
                    disabledLeadingIconColor = Color.Gray,
                    cursorColor = Color.Cyan,
                    focusedContainerColor = darkGray,
                    unfocusedContainerColor = darkGray,
                    disabledContainerColor = darkGray
                ),
                shape = RoundedCornerShape(8.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Email Field (style Login)
            OutlinedTextField(
                value = email,
                onValueChange = {},
                label = { Text("Email", color = Color.Gray) },
                singleLine = true,
                readOnly = true,
                enabled = false,
                leadingIcon = { Icon(Icons. Default.Email, contentDescription = null, tint = Color.Gray) },
                modifier = Modifier. fillMaxWidth(),
                colors = OutlinedTextFieldDefaults. colors(
                    focusedBorderColor = Color.Cyan,
                    unfocusedBorderColor = Color.Gray,
                    disabledBorderColor = Color.Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    disabledTextColor = Color.White,
                    disabledLabelColor = Color.Gray,
                    disabledLeadingIconColor = Color.Gray,
                    cursorColor = Color.Cyan,
                    focusedContainerColor = darkGray,
                    unfocusedContainerColor = darkGray,
                    disabledContainerColor = darkGray
                ),
                shape = RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Bouton Déconnexion (style Login)
            Button(
                onClick = onLogoutClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Cyan)
            ) {
                Icon(
                    imageVector = Icons.Default.ExitToApp,
                    contentDescription = null,
                    tint = Color.White
                )
                Spacer(modifier = Modifier. width(8.dp))
                Text("Se déconnecter", color = Color.White, fontWeight = FontWeight.Bold)
            }

            // Loading
            if (isLoading) {
                Spacer(modifier = Modifier. height(16.dp))
                CircularProgressIndicator(color = Color.Cyan)
            }
        }
    }
}