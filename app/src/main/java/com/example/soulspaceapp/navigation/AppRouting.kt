package com.example.soulspaceapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.soulspaceapp.repository.AuthRepository
import com.example.soulspaceapp.repository.UserRepository
import com.example.soulspaceapp.screens.DashboardScreen
import com.example.soulspaceapp.screens.HistoryScreen
import com.example.soulspaceapp.screens.HomeScreen
import com.example.soulspaceapp.screens.LoginScreen
import com.example.soulspaceapp.screens.MoodScreen
import com.example.soulspaceapp.screens.PetScreen
import com.example.soulspaceapp.screens.ProfileScreen
import com.example.soulspaceapp.screens.RantScreen
import com.example.soulspaceapp.screens.RegistrationScreen
import com.example.soulspaceapp.screens.SecRegistrationScreen
import com.example.soulspaceapp.screens.SplashScreen
import com.example.soulspaceapp.viewmodel.AuthViewModel
import com.example.soulspaceapp.viewmodel.UserViewModel

class AuthViewModelFactory(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(authRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

class UserViewModelFactory(
    private val userRepository: UserRepository = UserRepository()
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UserViewModel(userRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

@Composable
fun AppNavigation(
    navrouting: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(
        factory = remember { AuthViewModelFactory(AuthRepository()) }
    ),
    userViewModel: UserViewModel = viewModel(
        factory = remember { UserViewModelFactory(UserRepository()) }
    )
) {
    NavHost(
        navController = navrouting,
        startDestination = "splash"
    ) {
        composable(route = "splash") {
            SplashScreen(
                navController = navrouting,
                viewModel = authViewModel
            )
        }

        composable(route = "login") {
            LoginScreen(
                navController = navrouting,
                viewModel = authViewModel,
                userViewModel = userViewModel
            )
        }

        composable(route = "register") {
            RegistrationScreen(
                navController = navrouting,
                viewModel = authViewModel
            )
        }

        composable(
            route = "sec_register?email={email}&password={password}",
            arguments = listOf(
                navArgument(name = "email") {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument(name = "password") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            val password = backStackEntry.arguments?.getString("password") ?: ""
            SecRegistrationScreen(
                navController = navrouting,
                userViewModel = userViewModel,
                email = email,
                password = password
            )
        }

        composable(
            route = "sec_registration/{email}/{password}",
            arguments = listOf(
                navArgument(name = "email") {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument(name = "password") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            val password = backStackEntry.arguments?.getString("password") ?: ""
            SecRegistrationScreen(
                navController = navrouting,
                userViewModel = userViewModel,
                email = email,
                password = password
            )
        }

        composable(route = "home") {
            HomeScreen(
                navController = navrouting,
                viewModel = userViewModel
            )
        }

        composable(route = "dashboard") {
            DashboardScreen(
                navController = navrouting,
                viewModel = userViewModel
            )
        }

        composable(route = "mood") {
            MoodScreen(
                navController = navrouting,
                viewModel = userViewModel
            )
        }

        composable(route = "pet") {
            PetScreen(
                navController = navrouting,
                viewModel = userViewModel
            )
        }

        composable(route = "rant") {
            RantScreen(
                navController = navrouting,
                viewModel = userViewModel
            )
        }

        composable(route = "history") {
            HistoryScreen(
                navController = navrouting,
                viewModel = userViewModel
            )
        }

        composable(route = "profile") {
            ProfileScreen(
                navController = navrouting,
                viewModel = userViewModel
            )
        }
    }
}