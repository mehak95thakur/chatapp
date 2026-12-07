package com.example.labchatapp.navigation

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

sealed class NavRoutes(val route: String) {
    object Login : NavRoutes("login")
    object Register : NavRoutes("register")
    object Conversations : NavRoutes("conversations")
    object Chat : NavRoutes("chat/{otherUid}/{otherName}") {
        fun createRoute(otherUid: String, otherName: String): String {
            val encodedName = URLEncoder.encode(otherName, StandardCharsets.UTF_8.name())
            return "chat/$otherUid/$encodedName"
        }
    }
}