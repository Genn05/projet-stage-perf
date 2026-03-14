package com.example.appStage.profile

import androidx.compose.runtime.*
import androidx.navigation.NavController
import com.example.appStage.AppRoutes
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database

@Composable
fun ProfileScreen(nav: NavController, nav1: NavController) {
    // 1. Utiliser une variable d'état pour suivre l'utilisateur
    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser

    // 2. PROTECTION CRITIQUE : Si l'utilisateur est null, on arrête tout immédiatement
    // Cela empêche le rafraîchissement de l'UI avec des données nulles
    if (user == null) {
        return
    }

    var name by remember { mutableStateOf("Chargement...") }
    var email by remember { mutableStateOf(user.email ?: "") } // Initialisation sécurisée
    var avatarUrl by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    // Récupérer nom et avatar depuis Realtime Database
    LaunchedEffect(user.uid) {
        val ref = Firebase.database.getReference("users").child(user.uid)
        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // On vérifie encore si l'utilisateur n'est pas devenu null entre temps
                if (auth.currentUser != null) {
                    name = snapshot.child("name").getValue(String::class.java) ?: "Utilisateur"
                    avatarUrl = snapshot.child("avatar").getValue(String::class.java)
                    isLoading = false
                }
            }

            override fun onCancelled(error: DatabaseError) {
                isLoading = false
            }
        })
    }

    ProfileScreenUI(
        name = name,
        email = email,
        avatarUrl = avatarUrl,
        isLoading = isLoading,
        onLogoutClick = {
            // 3. ORDRE DE DÉCONNEXION : Navigation d'abord, SignOut après
            // On utilise 'nav1' si c'est lui qui gère le NavHost parent (Login)
            // Sinon utilise 'nav'
            try {
                // Redirection immédiate
                nav1.navigate(AppRoutes.LOGIN_SCREEN) {
                    popUpTo(0) { inclusive = true }
                }
                // Déconnexion effective
                auth.signOut()
            } catch (e: Exception) {
                // En cas d'erreur de navigation, on force quand même le logout
                auth.signOut()
            }
        }
    )
}