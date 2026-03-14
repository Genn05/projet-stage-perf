package com.example.appStage.groupchat

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.*
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

// ============================================================================
// MODÈLE DE DONNÉES
// ============================================================================

data class GroupMessage(
    val senderId: String = "",
    val senderName: String = "",
    val senderAvatarUrl: String? = null,
    val text: String = "",
    val timestamp: Long = 0
)

// ============================================================================
// LOGIQUE FIREBASE
// ============================================================================

fun sendGroupMessage(groupId: String, text: String) {
    if (text.isBlank()) return

    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val db = FirebaseDatabase.getInstance()

    // Récupérer les infos de l'expéditeur avant d'envoyer
    db.getReference("users").child(uid).get().addOnSuccessListener { snapshot ->
        val name = snapshot.child("name").getValue(String::class.java) ?: "Anonyme"
        val avatar = snapshot.child("avatar").getValue(String::class.java)

        val newMessage = GroupMessage(
            senderId = uid,
            senderName = name,
            senderAvatarUrl = avatar,
            text = text,
            timestamp = System.currentTimeMillis()
        )

        // 1. Ajouter le message dans group_messages
        db.getReference("group_messages").child(groupId).push().setValue(newMessage)

        // 2. Mettre à jour les infos du dernier message dans le groupe pour la liste
        val updates = mapOf(
            "lastMessage" to text,
            "lastMessageTime" to System.currentTimeMillis()
        )
        db.getReference("groups").child(groupId).updateChildren(updates)
    }
}

// ============================================================================
// ÉCRAN PRINCIPAL (LOGIQUE)
// ============================================================================

@Composable
fun GroupChatScreen(
    navController: NavController,
    groupId: String
) {
    val currentUser = FirebaseAuth.getInstance().currentUser
    val listState = rememberLazyListState()

    var messages by remember { mutableStateOf(listOf<GroupMessage>()) }
    var inputText by remember { mutableStateOf("") }
    var groupName by remember { mutableStateOf("Chargement...") }

    val db = FirebaseDatabase.getInstance()

    // 1. Charger le nom du groupe
    LaunchedEffect(groupId) {
        db.getReference("groups").child(groupId).child("name").get()
            .addOnSuccessListener {
                groupName = it.getValue(String::class.java) ?: "Groupe"
            }
    }

    // 2. Écouter les nouveaux messages en temps réel
    DisposableEffect(groupId) {
        val messagesRef = db.getReference("group_messages").child(groupId).orderByChild("timestamp")

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val tempMessages = mutableListOf<GroupMessage>()
                snapshot.children.forEach { child ->
                    child.getValue(GroupMessage::class.java)?.let { tempMessages.add(it) }
                }
                messages = tempMessages
            }
            override fun onCancelled(error: DatabaseError) {}
        }

        messagesRef.addValueEventListener(listener)

        onDispose {
            messagesRef.removeEventListener(listener)
        }
    }

    // 3. Auto-scroll vers le bas quand un message arrive
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    // 4. Appel du composant UI (Fichier GroupChatScreenUI.kt)
    GroupChatScreenUI(
        groupName = groupName,
        messages = messages,
        currentUserId = currentUser?.uid ?: "",
        inputText = inputText,
        listState = listState,
        onBackClick = {
            navController.popBackStack()
        },
        onInfoClick = {
            // Optionnel : naviguer vers les détails du groupe
        },
        onInputChange = {
            inputText = it
        },
        onSendMessage = {
            if (inputText.isNotBlank()) {
                sendGroupMessage(groupId, inputText)
                inputText = "" // Vider le champ après envoi
            }
        }
    )
}