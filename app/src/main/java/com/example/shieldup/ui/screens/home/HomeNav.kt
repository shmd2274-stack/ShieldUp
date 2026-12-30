package com.example.shieldup.ui.screens.home

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.shieldup.navigation.BottomNavItem
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.ui.draw.clip
import androidx.navigation.NavHostController
import com.example.shieldup.navigation.Screen
import com.example.shieldup.ui.screens.classification.ClassificationScreen
import com.example.shieldup.ui.screens.games.GamesScreen
import com.example.shieldup.ui.screens.permissions.PermissionsScreen
import com.example.shieldup.ui.screens.profile.ProfileScreen
import com.example.shieldup.ui.screens.reports.ReportsScreen

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreenFloating(
    rootNavController: NavHostController,
    shouldShowAlert: Boolean = false,
    onAlertShown: () -> Unit
) {
    val navController = rememberNavController()
    val items = listOf(
        BottomNavItem.Notifications,
        BottomNavItem.Categories,
        BottomNavItem.Games,
        BottomNavItem.Reports
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // NavHost
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Home.route,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(BottomNavItem.Home.route) {
                HomeScreen(
                navController = navController,
                shouldShowAlert = shouldShowAlert,  // 🔹 تمرير
                onAlertShown = onAlertShown         // 🔹 تمرير
                )
            }
            composable(BottomNavItem.Categories.route) { ClassificationScreen() }
            composable(BottomNavItem.Games.route) { GamesScreen() }
            composable(BottomNavItem.Reports.route) { ReportsScreen() }
            composable(BottomNavItem.Notifications.route) { PermissionsScreen() }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    navController,
                    onLogout = {
                        rootNavController.navigate(Screen.Registration.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    },
                    onCustomerSupport = {
                        rootNavController.navigate(Screen.CustomerSupport.route)
                    }
                )
            }
        }

        // Bottom Navigation + Floating Home Icon
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            NavigationBar(
                containerColor = Color.White,
                modifier = Modifier.height(100.dp)
                    .clip(BottomBarShape()),
                windowInsets = WindowInsets(0)
            ) {
                val currentRoute by navController.currentBackStackEntryAsState()
                val current = currentRoute?.destination?.route

                items.take(2).forEach { item ->
                    NavigationBarItem(
                        modifier = Modifier.padding(start = 8.dp),
                        icon = { Icon(painterResource(item.icon),
                            null,
                            modifier = Modifier.size(40.dp)
                        ) },
                        selected = current == item.route,
                        onClick = { navController.navigate(item.route) },
                        alwaysShowLabel = false,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF01366D),
                            unselectedIconColor = Color.Gray,
                            indicatorColor = Color.Transparent
                        )
                    )
                }

                // 👇 المسافة في النص
                Spacer(modifier = Modifier.weight(1f))

                // آخر عنصرين
                items.takeLast(2).forEach { item ->
                    NavigationBarItem(
                        modifier = Modifier.padding(end = 8.dp),
                        icon = { Icon(painterResource(item.icon),
                            null,
                            modifier = Modifier.size(40.dp)
                        ) },
                        selected = current == item.route,
                        onClick = { navController.navigate(item.route) },
                        alwaysShowLabel = false,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF01366D),
                            unselectedIconColor = Color.Gray,
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }

            // Floating Home Icon
            Icon(
                painter = painterResource(id = BottomNavItem.Home.icon),
                contentDescription = "Home",
                tint = Color.Unspecified,
                modifier = Modifier
                    .size(75.dp)
                    .align(Alignment.TopCenter)
                    .offset(y = (-40).dp) // يظهر نصفه فوق البار
                    .clickable {
                        navController.navigate(BottomNavItem.Home.route)
                    }
            )
        }
    }
}


