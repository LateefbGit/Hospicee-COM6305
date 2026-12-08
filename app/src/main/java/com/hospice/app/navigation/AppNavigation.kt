package com.hospice.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hospice.app.data.repository.AuthRepository
import com.hospice.app.security.SessionManager
import com.hospice.app.ui.auth.LoginScreen
import com.hospice.app.ui.dashboard.DashboardScreen

object Routes {
    const val LOGIN = "login"
    const val DASHBOARD = "dashboard"
}

@Composable
fun AppNavigation(auth: AuthRepository) {
    val nav = rememberNavController()
    val session by SessionManager.session.collectAsState()

    NavHost(navController = nav, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(auth) {
                nav.navigate(Routes.DASHBOARD) { popUpTo(Routes.LOGIN) { inclusive = true } }
            }
        }
        composable(Routes.DASHBOARD) {
            val s = session
            if (s == null) {
                // Session ended or expired: return to login.
                nav.navigate(Routes.LOGIN) { popUpTo(Routes.DASHBOARD) { inclusive = true } }
            } else {
                DashboardScreen(s) {
                    SessionManager.end()
                    nav.navigate(Routes.LOGIN) { popUpTo(Routes.DASHBOARD) { inclusive = true } }
                }
            }
        }
    }
}
