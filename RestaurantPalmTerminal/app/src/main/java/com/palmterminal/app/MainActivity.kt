package com.palmterminal.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.palmterminal.app.data.UserRepository
import com.palmterminal.app.palmscan.StubPalmScanProvider
import com.palmterminal.app.ui.screens.HomeScreen
import com.palmterminal.app.ui.screens.PaymentSuccessScreen
import com.palmterminal.app.ui.screens.RegisterScreen
import com.palmterminal.app.ui.theme.PalmTerminalTheme

private object Routes {
    const val HOME = "home"
    const val REGISTER = "register/{palmId}"
    const val SUCCESS = "success/{palmId}"
    fun register(palmId: String) = "register/$palmId"
    fun success(palmId: String) = "success/$palmId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Draws the app fully edge-to-edge behind the status/navigation bars
        // instead of leaving black system-bar strips — this is what gives
        // you "just the screen" with no border.
        enableEdgeToEdge()

        setContent {
            PalmTerminalTheme {
                val navController = rememberNavController()
                val userRepository = remember { UserRepository(applicationContext) }

                // Swap StubPalmScanProvider() for your real PalmID-backed
                // implementation here — see PalmScanProvider.kt for details.
                val palmScanProvider = remember { StubPalmScanProvider() }

                NavHost(navController = navController, startDestination = Routes.HOME) {

                    composable(Routes.HOME) {
                        HomeScreen(
                            palmScanProvider = palmScanProvider,
                            onNewUser = { palmId ->
                                navController.navigate(Routes.register(palmId))
                            },
                            onKnownUser = { palmId ->
                                navController.navigate(Routes.success(palmId)) {
                                    popUpTo(Routes.HOME)
                                }
                            }
                        )
                    }

                    composable(
                        route = Routes.REGISTER,
                        arguments = listOf(navArgument("palmId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val palmId = backStackEntry.arguments?.getString("palmId").orEmpty()
                        RegisterScreen(
                            palmId = palmId,
                            onComplete = { name, phone ->
                                userRepository.registerUser(palmId, name, phone)
                                navController.navigate(Routes.success(palmId)) {
                                    popUpTo(Routes.HOME)
                                }
                            }
                        )
                    }

                    composable(
                        route = Routes.SUCCESS,
                        arguments = listOf(navArgument("palmId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val palmId = backStackEntry.arguments?.getString("palmId").orEmpty()
                        val user = userRepository.getUser(palmId)
                        PaymentSuccessScreen(
                            userName = user?.name,
                            onDone = {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.HOME) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
