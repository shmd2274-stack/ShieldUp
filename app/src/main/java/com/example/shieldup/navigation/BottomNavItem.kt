package com.example.shieldup.navigation

import com.example.shieldup.R

sealed class BottomNavItem(val route: String, val icon: Int) {
    object Home : BottomNavItem("home_tab", R.drawable.ic_home)
    object Categories : BottomNavItem("categories_tab", R.drawable.ic_categories)
    object Games : BottomNavItem("games_tab", R.drawable.ic_games)
    object Reports : BottomNavItem("reports_tab", R.drawable.ic_reports)
    object Notifications : BottomNavItem("notifications_tab", R.drawable.ic_permessions)
}