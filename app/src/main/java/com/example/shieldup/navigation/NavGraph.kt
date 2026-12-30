// navigation/NavGraph.kt (أضف composable لـ Splash)
package com.example.shieldup.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.shieldup.ui.screens.about.AboutScreen
import com.example.shieldup.ui.screens.auth.RegistrationScreen
import com.example.shieldup.ui.screens.auth.login.LoginScreen
import com.example.shieldup.ui.screens.auth.otp.OtpScreen
import com.example.shieldup.ui.screens.auth.reset_password.ResetPasswordScreen
import com.example.shieldup.ui.screens.auth.signup.SignUpScreen
import com.example.shieldup.ui.screens.home.HomeScreenFloating
import com.example.shieldup.ui.screens.splash.SplashScreen
import com.example.shieldup.ui.screens.support.CustomerSupportScreen
import com.example.shieldup.ui.screens.welcome.WelcomeScreen
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.Welcome.route,  // 🔹 تغيير إلى Welcome مباشرة
    shouldShowAlert: Boolean = false,
    onAlertShown: () -> Unit = {}
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // 🔹 لا حاجة لـ Splash هنا لأنه يتم التعامل معه في MainActivity
        composable(Screen.Splash.route) {
            // شاشة فارغة - فقط لعمل popUpTo
        }

        composable(Screen.Welcome.route) {
            WelcomeScreen {
                navController.navigate(Screen.Registration.route)
            }
        }

        composable(Screen.Registration.route) {
            RegistrationScreen(navController)
        }

        composable(Screen.About.route) {
            AboutScreen {
                navController.popBackStack()
            }
        }

        composable(Screen.Login.route) {
            LoginScreen(navController = navController)
        }

        composable(Screen.SignUp.route) {
            SignUpScreen(navController)
        }

        composable(Screen.Home.route) {
            HomeScreenFloating(
                rootNavController = navController,
                shouldShowAlert = shouldShowAlert,
                onAlertShown = onAlertShown
            )
        }

        composable(Screen.CustomerSupport.route) {
            CustomerSupportScreen()
        }

        composable(
            route = Screen.Otp.route,
            arguments = listOf(
                navArgument("email") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            OtpScreen(
                email = email,
                navController = navController
            )
        }

        composable(Screen.ResetPassword.route) {
            ResetPasswordScreen(navController)
        }
    }
}