package com.example.teammaravillaapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import com.example.teammaravillaapp.page.session.SessionState

@Composable
fun SessionNavEffect(navController: NavHostController, sessionState: SessionState, splashDelayMs: Long = 0L) {
    LaunchedEffect(sessionState) {
        val current = navController.currentDestination?.route
        when (sessionState) {
            SessionState.Loading -> Unit
            SessionState.LoggedOut -> if (current !in setOf(NavRoute.Login.route, NavRoute.Register.route)) {
                navController.navigate(NavRoute.Login.route) { popUpTo(navController.graph.id) { inclusive = true }; launchSingleTop = true }
            }
            is SessionState.LoggedIn -> if (current in setOf(NavRoute.Splash.route, NavRoute.Login.route, NavRoute.Register.route)) {
                navController.navigate(NavRoute.Home.route) { popUpTo(navController.graph.id) { inclusive = true }; launchSingleTop = true }
            }
        }
    }
}
