package com.example.digitalmemento.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.digitalmemento.ui.auth.AuthViewModel
import com.example.digitalmemento.ui.auth.LoginScreen
import com.example.digitalmemento.ui.auth.RegisterScreen
import com.example.digitalmemento.ui.auth.SplashScreen
import com.example.digitalmemento.ui.organizer.CreateEventScreen
import com.example.digitalmemento.ui.organizer.CreateMementoScreen
import com.example.digitalmemento.ui.organizer.MementoPreviewScreen
import com.example.digitalmemento.ui.organizer.OrganizerHomeScreen
import com.example.digitalmemento.ui.organizer.OrganizerViewModel
import com.example.digitalmemento.ui.recipient.MementoScreen
import com.example.digitalmemento.ui.recipient.MyMementosScreen
import com.example.digitalmemento.ui.recipient.RecipientHomeScreen
import com.example.digitalmemento.ui.recipient.RecipientViewModel
import com.example.digitalmemento.ui.recipient.ScanQrScreen

/**
 * Centralized navigation routes for Digital Memento.
 * Clean, predictable RESTful routing structure avoiding scattered string literals.
 */
object NavRoutes {
    const val SPLASH = "auth/splash"
    const val LOGIN = "auth/login"
    const val REGISTER = "auth/register"

    const val ORGANIZER_HOME = "organizer/home"
    const val ORGANIZER_CREATE_EVENT = "organizer/create-event"
    const val ORGANIZER_CREATE_MEMENTO = "organizer/create-memento"
    const val ORGANIZER_MEMENTO_PREVIEW = "organizer/memento-preview/{mementoId}"

    const val RECIPIENT_HOME = "recipient/home"
    const val RECIPIENT_SCAN = "recipient/scan"
    const val RECIPIENT_MEMENTO = "recipient/memento/{mementoId}"
    const val RECIPIENT_MY_MEMENTOS = "recipient/my-mementos"

    fun organizerPreview(mementoId: String) = "organizer/memento-preview/$mementoId"
    fun recipientMemento(mementoId: String) = "recipient/memento/$mementoId"
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    val authViewModel: AuthViewModel = viewModel()
    val organizerViewModel: OrganizerViewModel = viewModel()
    val recipientViewModel: RecipientViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = NavRoutes.SPLASH
    ) {
        // --- AUTH FLOW ---
        composable(NavRoutes.SPLASH) {
            SplashScreen(
                viewModel = authViewModel,
                onNavigateToOrganizer = {
                    navController.navigate(NavRoutes.ORGANIZER_HOME) {
                        popUpTo(NavRoutes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToRecipient = {
                    navController.navigate(NavRoutes.RECIPIENT_HOME) {
                        popUpTo(NavRoutes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(NavRoutes.LOGIN) {
                        popUpTo(NavRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToRegister = {
                    navController.navigate(NavRoutes.REGISTER)
                },
                onNavigateToOrganizer = {
                    navController.navigate(NavRoutes.ORGANIZER_HOME) {
                        popUpTo(NavRoutes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRecipient = {
                    navController.navigate(NavRoutes.RECIPIENT_HOME) {
                        popUpTo(NavRoutes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToOrganizer = {
                    navController.navigate(NavRoutes.ORGANIZER_HOME) {
                        popUpTo(NavRoutes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRecipient = {
                    navController.navigate(NavRoutes.RECIPIENT_HOME) {
                        popUpTo(NavRoutes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // --- ORGANIZER FLOW ---
        composable(NavRoutes.ORGANIZER_HOME) {
            OrganizerHomeScreen(
                viewModel = organizerViewModel,
                onCreateEventClick = {
                    navController.navigate(NavRoutes.ORGANIZER_CREATE_EVENT)
                },
                onCreateMementoClick = {
                    navController.navigate(NavRoutes.ORGANIZER_CREATE_MEMENTO)
                },
                onMementoClick = { mementoId ->
                    navController.navigate(NavRoutes.organizerPreview(mementoId))
                },
                onLogoutClick = {
                    authViewModel.logout()
                    navController.navigate(NavRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.ORGANIZER_CREATE_EVENT) {
            CreateEventScreen(
                viewModel = organizerViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onEventCreated = {
                    navController.popBackStack()
                }
            )
        }

        composable(NavRoutes.ORGANIZER_CREATE_MEMENTO) {
            CreateMementoScreen(
                viewModel = organizerViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToCreateEvent = {
                    navController.navigate(NavRoutes.ORGANIZER_CREATE_EVENT)
                },
                onMementoCreated = { mementoId ->
                    navController.navigate(NavRoutes.organizerPreview(mementoId)) {
                        popUpTo(NavRoutes.ORGANIZER_HOME)
                    }
                }
            )
        }

        composable(
            route = NavRoutes.ORGANIZER_MEMENTO_PREVIEW,
            arguments = listOf(navArgument("mementoId") { type = NavType.StringType })
        ) { backStackEntry ->
            val mementoId = backStackEntry.arguments?.getString("mementoId") ?: ""
            MementoPreviewScreen(
                mementoId = mementoId,
                viewModel = organizerViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToHome = {
                    navController.navigate(NavRoutes.ORGANIZER_HOME) {
                        popUpTo(NavRoutes.ORGANIZER_HOME) { inclusive = true }
                    }
                }
            )
        }

        // --- RECIPIENT FLOW ---
        composable(NavRoutes.RECIPIENT_HOME) {
            RecipientHomeScreen(
                viewModel = recipientViewModel,
                onNavigateToScan = {
                    navController.navigate(NavRoutes.RECIPIENT_SCAN)
                },
                onNavigateToMyMementos = {
                    navController.navigate(NavRoutes.RECIPIENT_MY_MEMENTOS)
                },
                onNavigateToMemento = { mementoId ->
                    navController.navigate(NavRoutes.recipientMemento(mementoId))
                },
                onLogoutClick = {
                    authViewModel.logout()
                    navController.navigate(NavRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.RECIPIENT_SCAN) {
            ScanQrScreen(
                viewModel = recipientViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onMementoVerified = { mementoId ->
                    navController.navigate(NavRoutes.recipientMemento(mementoId)) {
                        popUpTo(NavRoutes.RECIPIENT_HOME)
                    }
                }
            )
        }

        composable(
            route = NavRoutes.RECIPIENT_MEMENTO,
            arguments = listOf(navArgument("mementoId") { type = NavType.StringType })
        ) { backStackEntry ->
            val mementoId = backStackEntry.arguments?.getString("mementoId") ?: ""
            MementoScreen(
                mementoId = mementoId,
                viewModel = recipientViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToHome = {
                    navController.navigate(NavRoutes.RECIPIENT_HOME) {
                        popUpTo(NavRoutes.RECIPIENT_HOME) { inclusive = true }
                    }
                },
                onNavigateToMyMementos = {
                    navController.navigate(NavRoutes.RECIPIENT_MY_MEMENTOS) {
                        popUpTo(NavRoutes.RECIPIENT_HOME)
                    }
                }
            )
        }

        composable(NavRoutes.RECIPIENT_MY_MEMENTOS) {
            MyMementosScreen(
                viewModel = recipientViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToScan = {
                    navController.navigate(NavRoutes.RECIPIENT_SCAN)
                },
                onMementoClick = { mementoId ->
                    navController.navigate(NavRoutes.recipientMemento(mementoId))
                }
            )
        }
    }
}
