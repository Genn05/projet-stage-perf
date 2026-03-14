package com.example.appStage.login

import androidx.compose.foundation. background
import androidx.compose.foundation. layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material. icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material. icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime. Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui. text.font.FontWeight
import androidx.compose.ui.text.input. PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose. ui.unit.sp

@Composable
fun LoginScreenUI(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    message: String,
    isLoading: Boolean,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    val darkGray = Color(0xFF2C2C2C)
    val scrollState = rememberScrollState()

    Surface(
        modifier = Modifier. fillMaxSize(),
        color = Color(0xFF1E1E1E)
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
                text = "Bienvenue",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(32.dp))

            // Email
            OutlinedTextField(
                value = email,
                onValueChange = onEmailChange,
                label = { Text("Email", color = Color.Gray) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color.Gray) },
                modifier = Modifier. fillMaxWidth(),
                colors = OutlinedTextFieldDefaults. colors(
                    focusedBorderColor = Color. Cyan,
                    unfocusedBorderColor = Color. Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color.Cyan,
                    focusedContainerColor = darkGray,
                    unfocusedContainerColor = darkGray
                ),
                shape = RoundedCornerShape(8.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Password
            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChange,
                label = { Text("Mot de passe", color = Color.Gray) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color. Gray) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color. Cyan,
                    unfocusedBorderColor = Color. Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color.Cyan,
                    focusedContainerColor = darkGray,
                    unfocusedContainerColor = darkGray
                ),
                shape = RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Login button
            Button(
                onClick = onLoginClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults. buttonColors(containerColor = Color. Cyan)
            ) {
                Text("Se connecter", color = Color.Black, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Register
            TextButton(onClick = onRegisterClick) {
                Text("Créer un compte", color = Color. White)
            }

            // Message d'erreur
            if (message.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(message, color = Color.Red, fontWeight = FontWeight.Bold)
            }

            // Loading
            if (isLoading) {
                Spacer(modifier = Modifier. height(16.dp))
                CircularProgressIndicator(color = Color.Cyan)
            }
        }
    }
}