package com.example.labchatapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.labchatapp.ui.screens.ChatScreen
import com.example.labchatapp.ui.screens.ConversationsScreen
import com.example.labchatapp.ui.screens.LoginScreen
import com.example.labchatapp.ui.screens.RegisterScreen
import com.google.firebase.auth.FirebaseAuth
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
) {
    val startDestination = if (FirebaseAuth.getInstance().currentUser != null) {
        NavRoutes.Conversations.route
    } else {
        NavRoutes.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(NavRoutes.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(NavRoutes.Conversations.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(NavRoutes.Register.route)
                },
            )
        }

        composable(NavRoutes.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(NavRoutes.Conversations.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(NavRoutes.Login.route) {
                        popUpTo(NavRoutes.Login.route) { inclusive = true }
                    }
                },
            )
        }

        composable(NavRoutes.Conversations.route) {
            ConversationsScreen(
                onConversationClick = { otherUid, otherName ->
                    navController.navigate(NavRoutes.Chat.createRoute(otherUid, otherName))
                },
                onLogout = {
                    navController.navigate(NavRoutes.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }

        composable(
            route = NavRoutes.Chat.route,
            arguments = listOf(
                navArgument("otherUid") { type = NavType.StringType },
                navArgument("otherName") { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val otherUid = backStackEntry.arguments?.getString("otherUid") ?: ""
            val rawName = backStackEntry.arguments?.getString("otherName") ?: ""
            val otherName = try {
                URLDecoder.decode(rawName, StandardCharsets.UTF_8.name())
            } catch (_: Exception) {
                rawName
            }

            ChatScreen(
                otherUid = otherUid,
                otherName = otherName,
                onBackClick = {
                    navController.popBackStack()
                },
            )
        }
    }
}