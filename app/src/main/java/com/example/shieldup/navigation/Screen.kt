package com.example.shieldup.navigation

sealed class Screen(
    val route: String
) {
    object Splash : Screen("splash")
    object Welcome : Screen("welcome")
    object Registration : Screen("auth_choice")
    object Login : Screen("login")
    object Otp : Screen("otp/{email}") {
        fun createRoute(email: String) = "otp/$email"
    }
    object SignUp  : Screen("signup")
    object About : Screen("about")
    object Home : Screen("home")
    object ResetPassword : Screen("reset_password")
    object Profile : Screen("profile")
    object CustomerSupport : Screen("customer_support")
}