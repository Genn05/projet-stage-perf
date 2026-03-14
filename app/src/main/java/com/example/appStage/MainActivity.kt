package com.example.appStage

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import androidx.compose.runtime.Composable

import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.appStage.groupchat.GroupChatScreen
import com.example.appStage.login.LoginScreen
import com.example.appStage.register.RegisterScreen
import com.example.appStage.ui.theme.MyAppTheme
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MyAppTheme { AppNavHost() } }
    }
}

object AppRoutes {
    const val LOGIN_SCREEN = "login"
    const val REGISTER_SCREEN = "register"
    const val HOME_SCREEN = "home"
    const val PROFILE_SCREEN = "profile"
    const val GROUP_SCREEN = "group"
    const val MESSAGES_SCREEN = "messages"
   // const val GROUP_CHAT_SCREEN = "group_chat"
    const val GROUP_CHAT_SCREEN = "group_chat/{groupId}"
}

@Composable
fun AppNavHost() {
    val user = FirebaseAuth.getInstance().currentUser
    val startDestination = if (user != null) AppRoutes.HOME_SCREEN else AppRoutes.LOGIN_SCREEN
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(AppRoutes.LOGIN_SCREEN) {

            LoginScreen(

                onLoginSuccess = { navController.navigate(AppRoutes.HOME_SCREEN) },
                registerScreen = { navController.navigate(AppRoutes.REGISTER_SCREEN) }
            )
        }
        composable(AppRoutes.REGISTER_SCREEN) {
            RegisterScreen(
                onRegisterSuccess = { navController.navigate(AppRoutes.LOGIN_SCREEN) },
                loginScreen = { navController.navigate(AppRoutes.LOGIN_SCREEN) }
            )
        }
        composable(
            route = AppRoutes.GROUP_CHAT_SCREEN
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getString("groupId")!!

            GroupChatScreen(
                navController = navController,
                groupId = groupId
            )
        }



        composable(AppRoutes.HOME_SCREEN) {
            NavigationBarExample(nav = navController) // <-- BottomNav avec HomeScreen, Profile, Group, Messages
        }
}}


