package com.example.appStage.group

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.appStage.AppRoutes
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

// ============================================================================
// MODÈLES DE DONNÉES
// ============================================================================

data class Group(
    val id: String = "",
    val name: String = "",
    val owner: String = "",
    val members: Map<String, String> = emptyMap(),
    val lastMessage: String = "",
    val lastMessageTime: Long = 0
)

// ============================================================================
// FONCTIONS FIREBASE - GESTION DES GROUPES
// ============================================================================

fun updateGroupName(groupId: String, newName: String) {
    FirebaseDatabase.getInstance()
        .getReference("groups")
        .child(groupId)
        .child("name")
        .setValue(newName)
}

fun deleteGroup(groupId: String, onResult: (Boolean) -> Unit) {
    val db = FirebaseDatabase.getInstance()
    db.getReference("groups").child(groupId).removeValue()
        .addOnSuccessListener {
            db.getReference("group_messages").child(groupId).removeValue()
            onResult(true)
        }
        .addOnFailureListener {
            onResult(false)
        }
}

fun findUserByName(name: String, onResult: (String?, String?) -> Unit) {
    FirebaseDatabase.getInstance()
        .getReference("users")
        .orderByChild("name")
        .equalTo(name)
        .addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val user = snapshot.children.first()
                    val uid = user.key
                    val userName = user.child("name").value?.toString()
                    onResult(uid, userName)
                } else {
                    onResult(null, null)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                onResult(null, null)
            }
        })
}

fun removeMemberFromGroup(
    groupId: String,
    memberUid: String,
    onResult: (Boolean) -> Unit
) {
    FirebaseDatabase.getInstance()
        .getReference("groups")
        .child(groupId)
        .child("members")
        .child(memberUid)
        .removeValue()
        .addOnSuccessListener { onResult(true) }
        .addOnFailureListener { onResult(false) }
}

fun addMemberToGroup(
    groupId: String,
    memberUid: String,
    memberName: String,
    onResult: (Boolean) -> Unit
) {
    FirebaseDatabase.getInstance()
        .getReference("groups")
        .child(groupId)
        .child("members")
        .child(memberUid)
        .setValue(memberName)
        .addOnSuccessListener { onResult(true) }
        .addOnFailureListener { onResult(false) }
}

fun createGroup(
    name: String,
    ownerId: String,
    members: Map<String, String>,
    onResult: (Boolean) -> Unit
) {
    if (name.isBlank()) {
        onResult(false)
        return
    }

    FirebaseDatabase.getInstance()
        .getReference("users")
        .child(ownerId)
        .get()
        .addOnSuccessListener { snapshot ->
            val ownerName = snapshot.child("name").getValue(String::class.java) ?: "Moi"
            val ref = FirebaseDatabase.getInstance().getReference("groups").push()
            val allMembers = members.toMutableMap()

            if (!allMembers.containsKey(ownerId)) {
                allMembers[ownerId] = ownerName
            }

            val groupData = mapOf(
                "name" to name,
                "owner" to ownerId,
                "members" to allMembers,
                "lastMessage" to "",
                "lastMessageTime" to System.currentTimeMillis()
            )

            ref.setValue(groupData)
                .addOnSuccessListener { onResult(true) }
                .addOnFailureListener { onResult(false) }
        }
        .addOnFailureListener {
            onResult(false)
        }
}

// ============================================================================
// ÉCRAN PRINCIPAL - LISTE DES GROUPES
// ============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupScreen(navController: NavController) {
    val currentUser = FirebaseAuth.getInstance().currentUser
    var groups by remember { mutableStateOf(listOf<Group>()) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var selectedGroup by remember { mutableStateOf<Group?>(null) }
    var message by remember { mutableStateOf("") }

    // Charger les groupes avec nettoyage du listener
    DisposableEffect(currentUser) {
        val listener = currentUser?.uid?.let { uid ->
            val ref = FirebaseDatabase.getInstance().getReference("groups")
            val valueEventListener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val tempGroups = mutableListOf<Group>()

                    for (groupSnapshot in snapshot.children) {
                        try {
                            val groupId = groupSnapshot.key ?: continue
                            val name = groupSnapshot.child("name").getValue(String::class.java) ?: ""
                            val owner = groupSnapshot.child("owner").getValue(String::class.java) ?: ""
                            val lastMessage = groupSnapshot.child("lastMessage").getValue(String::class.java) ?: ""
                            val lastMessageTime = groupSnapshot.child("lastMessageTime").getValue(Long::class.java) ?: 0L

                            // Récupérer les membres
                            val membersMap = mutableMapOf<String, String>()
                            groupSnapshot.child("members").children.forEach { memberSnapshot ->
                                val memberUid = memberSnapshot.key
                                val memberName = memberSnapshot.getValue(String::class.java)
                                if (memberUid != null && memberName != null) {
                                    membersMap[memberUid] = memberName
                                }
                            }


                            // Ne garder que les groupes où l'utilisateur est membre
                            if (membersMap.containsKey(uid)) {
                                tempGroups.add(
                                    Group(
                                        id = groupId,
                                        name = name,
                                        owner = owner,
                                        members = membersMap,
                                        lastMessage = lastMessage,
                                        lastMessageTime = lastMessageTime
                                    )
                                )
                            }
                        } catch (e: Exception) {

                            e.printStackTrace()
                        }
                    }

                    groups = tempGroups.sortedByDescending { it.lastMessageTime }
                }

                override fun onCancelled(error: DatabaseError) {
                    message = "Erreur de chargement: ${error.message}"
                }
            }

            ref.addValueEventListener(valueEventListener)
            valueEventListener
        }

        onDispose {
            listener?.let {
                FirebaseDatabase.getInstance()
                    .getReference("groups")
                    .removeEventListener(it)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mes Groupes") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Cyan,
                    titleContentColor = Color.White,
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Créer un groupe",)

            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)

        ) {
            if (groups.isEmpty()) {
                // Message si aucun groupe
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Aucun groupe",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Appuyez sur + pour créer votre premier groupe",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                // Liste des groupes
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(groups) { group ->
                        GroupItem(
                            group = group,
                            currentUserId = currentUser?.uid ?: "",
                            onClick = {
                                navController.navigate("${AppRoutes.GROUP_CHAT_SCREEN}?groupId=${group.id}")                            },

                                    onEdit = {
                                selectedGroup = group
                                showEditDialog = true
                            },
                            onDelete = {
                                deleteGroup(group.id) { ok ->
                                    message = if (ok) "Groupe supprimé" else "Erreur de suppression"
                                }
                            }
                        )
                    }
                }
            }


        }
    }

    // Dialogs
    if (showCreateDialog) {
        CreateGroupDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { groupName, members ->
                createGroup(groupName, currentUser?.uid ?: "", members) { success ->
                    message = if (success) "Groupe créé avec succès" else "Erreur lors de la création"
                    if (success) {
                        showCreateDialog = false
                    }
                }
            }
        )
    }

    if (showEditDialog && selectedGroup != null) {
        EditGroupDialog(
            group = selectedGroup!!,
            currentUserId = currentUser?.uid ?: "",
            onDismiss = { showEditDialog = false },
            onUpdate = { newName ->
                updateGroupName(selectedGroup!!.id, newName)
                showEditDialog = false
                message = "Groupe modifié avec succès"
            },
            onAddMember = { userName ->
                findUserByName(userName) { uid, name ->
                    if (uid != null && name != null) {
                        addMemberToGroup(selectedGroup!!.id, uid, name) { success ->
                            message = if (success) "Membre ajouté avec succès" else "Erreur lors de l'ajout"
                        }
                    } else {
                        message = "Utilisateur non trouvé"
                    }
                }
            },
            onRemoveMember = { memberId ->
                removeMemberFromGroup(selectedGroup!!.id, memberId) { success ->
                    message = if (success) "Membre retiré avec succès" else "Erreur lors de la suppression"
                }
            }
        )
    }
}

// ============================================================================
// COMPOSANT - ITEM DE GROUPE
// ============================================================================

@Composable
fun GroupItem(
    group: Group,
    currentUserId: String,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = group.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${group.members.size} membre(s)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (group.lastMessage.isNotEmpty()) {
                    Text(
                        text = group.lastMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            Row {
                IconButton(onClick = onEdit) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Modifier",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                if (group.owner == currentUserId) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Supprimer",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// DIALOG - CRÉATION DE GROUPE
// ============================================================================

@Composable
fun CreateGroupDialog(
    onDismiss: () -> Unit,
    onCreate: (String, Map<String, String>) -> Unit
) {
    var groupName by remember { mutableStateOf("") }
    var searchUser by remember { mutableStateOf("") }
    var searchMessage by remember { mutableStateOf("") }
    val members = remember { mutableStateMapOf<String, String>() }
    val currentUser = FirebaseAuth.getInstance().currentUser

    LaunchedEffect(currentUser) {
        currentUser?.uid?.let { uid ->
            FirebaseDatabase.getInstance()
                .getReference("users")
                .child(uid)
                .get()
                .addOnSuccessListener { snapshot ->
                    val name = snapshot.child("name").getValue(String::class.java) ?: "Moi"
                    members[uid] = name
                }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nouveau Groupe") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = groupName,
                    onValueChange = { groupName = it },
                    label = { Text("Nom du groupe") },
                    placeholder = { Text("Ex: Équipe projet") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider()

                OutlinedTextField(
                    value = searchUser,
                    onValueChange = {
                        searchUser = it
                        searchMessage = ""
                    },
                    label = { Text("Ajouter un membre (par nom)") },
                    placeholder = { Text("Entrez le nom") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        if (searchUser.isNotBlank()) {
                            findUserByName(searchUser) { uid, name ->
                                if (uid != null && name != null) {
                                    if (members.containsKey(uid)) {
                                        searchMessage = "Déjà dans le groupe"
                                    } else {
                                        members[uid] = name
                                        searchUser = ""
                                        searchMessage = "$name ajouté"
                                    }
                                } else {
                                    searchMessage = "Utilisateur non trouvé"
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = searchUser.isNotBlank()
                ) {
                    Text("Rechercher et ajouter")
                }

                if (searchMessage.isNotEmpty()) {
                    Text(
                        text = searchMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (searchMessage.contains("ajouté"))
                            androidx.compose.ui.graphics.Color.Green
                        else
                            androidx.compose.ui.graphics.Color.Red
                    )
                }

                HorizontalDivider()

                Text(
                    text = "Membres (${members.size}):",
                    style = MaterialTheme.typography.titleSmall
                )

                members.forEach { (uid, name) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (uid == currentUser?.uid) "$name (Vous)" else name,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        if (uid != currentUser?.uid) {
                            TextButton(onClick = { members.remove(uid) }) {
                                Text("Retirer", color = androidx.compose.ui.graphics.Color.Red)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(groupName, members.toMap()) },
                enabled = groupName.isNotBlank() && members.isNotEmpty()
            ) {
                Text("Créer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}

// ============================================================================
// DIALOG - MODIFICATION DE GROUPE
// ============================================================================

@Composable
fun EditGroupDialog(
    group: Group,
    currentUserId: String,
    onDismiss: () -> Unit,
    onUpdate: (String) -> Unit,
    onAddMember: (String) -> Unit,
    onRemoveMember: (String) -> Unit
) {
    var newGroupName by remember { mutableStateOf(group.name) }
    var searchUser by remember { mutableStateOf("") }
    var searchMessage by remember { mutableStateOf("") }
    val isOwner = group.owner == currentUserId

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Modifier le groupe") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (isOwner) {
                    OutlinedTextField(
                        value = newGroupName,
                        onValueChange = { newGroupName = it },
                        label = { Text("Nom du groupe") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider()

                    OutlinedTextField(
                        value = searchUser,
                        onValueChange = {
                            searchUser = it
                            searchMessage = ""
                        },
                        label = { Text("Ajouter un membre") },
                        placeholder = { Text("Entrez le nom") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            if (searchUser.isNotBlank()) {
                                onAddMember(searchUser)
                                searchUser = ""
                                searchMessage = "Recherche en cours..."
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = searchUser.isNotBlank()
                    ) {
                        Text("Ajouter")
                    }

                    if (searchMessage.isNotEmpty()) {
                        Text(
                            text = searchMessage,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    HorizontalDivider()
                }

                Text(
                    text = "Membres (${group.members.size}):",
                    style = MaterialTheme.typography.titleSmall
                )

                group.members.forEach { (uid, name) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (uid == currentUserId) "$name (Vous)" else name,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            if (uid == group.owner) {
                                Text(
                                    text = "Propriétaire",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = androidx.compose.ui.graphics.Color.Blue
                                )
                            }
                        }

                        if (isOwner && uid != currentUserId) {
                            TextButton(onClick = { onRemoveMember(uid) }) {
                                Text("Retirer", color = androidx.compose.ui.graphics.Color.Red)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (isOwner) {
                Button(
                    onClick = { onUpdate(newGroupName) },
                    enabled = newGroupName.isNotBlank() && newGroupName != group.name
                ) {
                    Text("Enregistrer")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Fermer")
            }
        }
    )
}