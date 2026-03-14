package com.example.appStage.login

import androidx.compose.runtime.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    registerScreen: () -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    LoginScreenUI(
        email = email,
        onEmailChange = { email = it },
        password = password,
        onPasswordChange = { password = it },
        message = message,
        isLoading = isLoading,
        onLoginClick = {
            if (email.isNotEmpty() && password.isNotEmpty()) {
                isLoading = true
                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        isLoading = false
                        if (task.isSuccessful) {
                            val user = auth.currentUser
                            user?.uid?.let { uid ->
                                val ref = FirebaseDatabase.getInstance()
                                    .getReference("users")
                                    .child(uid)
                                    .child("name")
                                ref.get().addOnSuccessListener { snapshot ->
                                    val name = snapshot.getValue(String::class.java) ?: "Utilisateur"
                                    onLoginSuccess(name)
                                }.addOnFailureListener {
                                    message = "Impossible de récupérer le nom"
                                }
                            }
                        } else message = task.exception?.message ?: "Erreur"
                    }
            } else message = "Remplissez tous les champs"
        },
        onRegisterClick = registerScreen
    )
}
