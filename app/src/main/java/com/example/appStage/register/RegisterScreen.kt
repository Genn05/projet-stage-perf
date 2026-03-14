package com.example.appStage.register

import androidx.compose.runtime.*
import com.google.firebase.Firebase
import com.google.firebase.auth. FirebaseAuth
import com.google. firebase.database.database

@Composable
fun RegisterScreen(
    onRegisterSuccess:  () -> Unit,
    loginScreen: () -> Unit,
) {
    val auth = FirebaseAuth.getInstance()
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedAvatar by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    // Liste étendue d'avatars pour le scroll horizontal
    val avatarUrls = listOf(
        "https://robohash.org/user1.png?size=150x150&set=set1",
        "https://robohash.org/user2.png?size=150x150&set=set1",
        "https://robohash.org/user3.png? size=150x150&set=set1",
        "https://robohash.org/user4.png?size=150x150&set=set1",
        "https://robohash.org/user5.png?size=150x150&set=set1",
        "https://robohash.org/user6.png?size=150x150&set=set1",
        "https://robohash.org/user7.png?size=150x150&set=set1",
        "https://robohash.org/user8.png?size=150x150&set=set1",
        "https://robohash.org/user9.png?size=150x150&set=set1",
        "https://robohash.org/user10.png?size=150x150&set=set1",
        "https://robohash.org/user11.png? size=150x150&set=set1",
        "https://robohash.org/user12.png?size=150x150&set=set1",
        "https://robohash.org/user13.png?size=150x150&set=set1",
        "https://robohash.org/user14.png?size=150x150&set=set1",
        "https://robohash.org/user15.png?size=150x150&set=set1"
    )

    RegisterScreenUI(
        name = name,
        onNameChange = { name = it },
        email = email,
        onEmailChange = { email = it },
        password = password,
        onPasswordChange = { password = it },
        selectedAvatar = selectedAvatar,
        onAvatarSelect = { selectedAvatar = it },
        avatarUrls = avatarUrls,
        message = message,
        isLoading = isLoading,
        onRegisterClick = {
            if (name.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty() && selectedAvatar != null) {
                isLoading = true
                message = ""
                auth.createUserWithEmailAndPassword(email, password)
                    . addOnCompleteListener { task ->
                        isLoading = false
                        if (task.isSuccessful) {
                            val user = auth.currentUser
                            user?. uid?.let { uid ->
                                val ref = Firebase. database.getReference("users").child(uid)
                                val userData = mapOf(
                                    "name" to name,
                                    "email" to email,
                                    "avatar" to selectedAvatar
                                )
                                ref. setValue(userData)
                                    .addOnSuccessListener {
                                        onRegisterSuccess()
                                    }
                                    .addOnFailureListener { e ->
                                        message = "Erreur lors de l'enregistrement:  ${e.message}"
                                    }
                            }
                        } else {
                            message = task.exception?.message ?:  "Erreur inconnue"
                        }
                    }
            } else {
                message = "Veuillez remplir tous les champs et choisir un avatar"
            }
        },
        onLoginClick = loginScreen
    )
}