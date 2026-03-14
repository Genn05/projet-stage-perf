package com.example.appStage

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.appStage.AppRoutes.GROUP_CHAT_SCREEN
import com.example.appStage.group.GroupScreen
import com.example.appStage.groupchat.GroupChatScreen
import com.example.appStage.profile.ProfileScreen
import androidx.navigation.compose.currentBackStackEntryAsState
import com.google.firebase.auth.FirebaseAuth


// BottomNav items
data class BottomNavItem(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

val bottomNavItems = listOf(
    BottomNavItem(AppRoutes.PROFILE_SCREEN, "Profile", Icons.Default.Person),
    BottomNavItem(AppRoutes.GROUP_SCREEN, "Group", Icons.Default.Group),
    BottomNavItem(GROUP_CHAT_SCREEN, "Messages", Icons.Default.Message)
)


@Composable
fun NavigationBarExample(
    modifier: Modifier = Modifier,
    nav: NavController // NavController du NavHost Principal (Login/Home)
) {
    val navController = rememberNavController() // NavController interne (Onglets)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // --- SÉCURITÉ CRUCIALE ---
    // On observe l'état de l'utilisateur. Si l'utilisateur devient null (logout),
    // on ne rend pas le Scaffold du tout.
    val currentUser = remember { mutableStateOf(FirebaseAuth.getInstance().currentUser) }

    if (currentUser.value == null) {
        // Si l'utilisateur est déconnecté, on affiche un écran vide pendant la transition
        return
    }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick = {
                            if (currentRoute != item.route) {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        // Note: On n'utilise pas un Box supplémentaire avec innerPadding ici
        // car le padding est déjà géré par le Scaffold pour le contenu du NavHost
        NavHost(
            navController = navController,
            startDestination = AppRoutes.GROUP_SCREEN,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppRoutes.PROFILE_SCREEN) {
                // On passe 'nav' (le nav principal) pour pouvoir faire le logout
                ProfileScreen(navController, nav)
            }
            composable(AppRoutes.GROUP_SCREEN) {
                GroupScreen(navController)
            }
            // Modifiez cette ligne pour utiliser le "?" (argument optionnel)
            composable(
                route = "${AppRoutes.GROUP_CHAT_SCREEN}?groupId={groupId}"
            ) { backStackEntry ->
                // On récupère l'ID s'il existe, sinon on met une chaîne vide
                val groupId = backStackEntry.arguments?.getString("groupId") ?: ""

                if (groupId.isNotEmpty()) {
                    GroupChatScreen(navController, groupId)
                } else {
                    // C'est ici qu'on gère le clic sur l'icône du bas !
                    // Si l'ID est vide, on redirige vers la liste des groupes au lieu de crasher
                    LaunchedEffect(Unit) {
                        navController.navigate(AppRoutes.GROUP_SCREEN) {
                            popUpTo(navController.graph.startDestinationId)
                        }
                    }
                }
            }
        }
    }
}