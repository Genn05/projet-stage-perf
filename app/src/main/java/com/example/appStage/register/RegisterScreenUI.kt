package com.example.appStage.register

import androidx.compose.foundation.BorderStroke
import androidx.compose. foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout. Arrangement
import androidx.compose.foundation.layout. Column
import androidx.compose.foundation. layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation. layout.fillMaxSize
import androidx.compose.foundation. layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation. layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation. layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose. foundation.shape.RoundedCornerShape
import androidx.compose. foundation.verticalScroll
import androidx.compose.material. icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material. icons.filled.Lock
import androidx.compose.material. icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx. compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx. compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose. material3.TextButton
import androidx.compose.runtime. Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui. text.font.FontWeight
import androidx.compose.ui.text.input. PasswordVisualTransformation
import androidx.compose. ui.unit.dp
import androidx.compose. ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun RegisterScreenUI(
    name: String,
    onNameChange: (String) -> Unit,
    email:  String,
    onEmailChange:  (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    selectedAvatar: String?,
    onAvatarSelect:  (String) -> Unit,
    avatarUrls: List<String>,
    message: String,
    isLoading: Boolean,
    onRegisterClick: () -> Unit,
    onLoginClick: () -> Unit
) {
    val darkGray = Color(0xFF2C2C2C)
    val scrollState = rememberScrollState()
    val avatarScrollState = rememberScrollState()

    Surface(
        modifier = Modifier. fillMaxSize(),
        color = Color(0xFF1E1E1E)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Créer un compte",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(32.dp))

            // Name
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Nom", color = Color.Gray) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color. Cyan,
                    unfocusedBorderColor = Color.Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color.Cyan,
                    focusedContainerColor = darkGray,
                    unfocusedContainerColor = darkGray
                ),
                shape = RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Email
            OutlinedTextField(
                value = email,
                onValueChange = onEmailChange,
                label = { Text("Email", color = Color. Gray) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default. Email, contentDescription = null, tint = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Cyan,
                    unfocusedBorderColor = Color.Gray,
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
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Cyan,
                    unfocusedBorderColor = Color.Gray,
                    focusedTextColor = Color. White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color.Cyan,
                    focusedContainerColor = darkGray,
                    unfocusedContainerColor = darkGray
                ),
                shape = RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier. height(24.dp))

            Text(
                text = "Choisissez un avatar :",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Liste d'avatars scrollable horizontalement
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(avatarScrollState)
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Spacer(modifier = Modifier. width(4.dp))

                avatarUrls.forEach { url ->
                    Card(
                        modifier = Modifier
                            .size(70.dp)
                            .clickable { onAvatarSelect(url) },
                        border = if (selectedAvatar == url)
                            BorderStroke(3.dp, Color.Cyan)
                        else
                            BorderStroke(1.dp, Color.Gray),
                        shape = CircleShape
                    ) {
                        AsyncImage(
                            model = url,
                            contentDescription = "avatar",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Register button
            Button(
                onClick = onRegisterClick,
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Cyan)
            ) {
                Text(
                    text = "S'inscrire",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier. height(16.dp))

            TextButton(onClick = onLoginClick) {
                Text("Déjà un compte ?  Connectez-vous", color = Color.White)
            }

            // Message d'erreur
            if (message.isNotEmpty()) {
                Spacer(modifier = Modifier. height(16.dp))
                Text(
                    text = message,
                    color = Color. Red,
                    fontWeight = FontWeight.Bold
                )
            }

            // Loading
            if (isLoading) {
                Spacer(modifier = Modifier. height(16.dp))
                CircularProgressIndicator(color = Color.Cyan)
            }
        }
    }
}