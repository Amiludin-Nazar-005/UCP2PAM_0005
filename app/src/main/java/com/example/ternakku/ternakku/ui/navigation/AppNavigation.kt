package com.example.ternakku.ui.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.ui.screen.*
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel

@Composable
fun AppNavigation(authVm: AuthViewModel, hewanVm: HewanViewModel) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val startRoute by authVm.startRoute.collectAsStateWithLifecycle()
    val expired by hewanVm.sessionExpired.collectAsStateWithLifecycle()

    // Token ditolak backend (401/403) -> kembali ke login
    LaunchedEffect(expired, startRoute) {
        if (expired && startRoute != null) {
            hewanVm.ackSessionExpired()
            hewanVm.reset()
            Toast.makeText(context, "Sesi berakhir, silakan login kembali", Toast.LENGTH_SHORT).show()
            navController.navigate(Routes.LOGIN) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    val start = startRoute
    if (start == null) {
        Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        return
    }

    NavHost(navController = navController, startDestination = start) {

        composable(Routes.LOGIN) {
            LoginScreen(
                vm = authVm,
                onLoginSuccess = {
                    navController.navigate(Routes.LIST) { popUpTo(Routes.LOGIN) { inclusive = true } }
                },
                onGoRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                vm = authVm,
                onRegistered = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.LIST) {
            ListScreen(
                vm = hewanVm,
                onAdd = { navController.navigate(Routes.FORM_ADD) },
                onDetail = { id -> navController.navigate(Routes.detail(id)) },
                onLogout = {
                    authVm.logout()
                    hewanVm.reset()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("id") ?: 0
            DetailScreen(
                id = id,
                vm = hewanVm,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.formEdit(it)) }
            )
        }

        composable(Routes.FORM_ADD) {
            FormScreen(
                id = null,
                vm = hewanVm,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.FORM_EDIT,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("id") ?: 0
            FormScreen(
                id = id,
                vm = hewanVm,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}
