package com.example.shieldup

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.example.shieldup.navigation.NavGraph
import com.example.shieldup.navigation.Screen
import com.example.shieldup.ui.components.AppTopBar
import com.example.shieldup.ui.components.TopBarState
import com.example.shieldup.ui.screens.splash.SplashScreen
import com.example.shieldup.ui.theme.ShieldUPTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ShieldUPTheme {
                    val navController = rememberNavController()
                    val splashViewModel: SplashViewModel = hiltViewModel()
                    val splashState by splashViewModel.state.collectAsStateWithLifecycle()
                    var showSplash by remember { mutableStateOf(true) }
                    var hasAlertBeenShownInSession by remember { mutableStateOf(false) }
                    // 🔹 متغير لتتبع إذا تم التنقل بالفعل لتجنب التكرار
                    var hasNavigated by remember { mutableStateOf(false) }

                    RequestUsageStatsPermission()

                    // 🔹 نحدد الـ startDestination بناءً على حالة الـ Splash
                    val startDestination = when {
                        showSplash || splashState is SplashState.Loading -> Screen.Splash.route
                        splashState is SplashState.NavigateTo -> (splashState as SplashState.NavigateTo).route
                        else -> Screen.Splash.route
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        window.navigationBarColor = android.graphics.Color.WHITE
                    }

                    // 🔹 Scaffold يكون موجود دائماً لتجنب إعادة البناء
                    Scaffold(
                        topBar = {
                            // إخفاء الـ TopBar في شاشة Splash
                            if (!showSplash && splashState !is SplashState.Loading) {
                                AppTopBar(
                                    config = TopBarState.state.value,
                                    onBackClick = { navController.popBackStack() }
                                )
                            }
                        }
                    ) { padding ->
                        NavGraph(
                            navController = navController,
                            modifier = Modifier.padding(padding),
                            startDestination = Screen.Splash.route,
                            shouldShowAlert = !hasAlertBeenShownInSession,
                            onAlertShown = { hasAlertBeenShownInSession = true }
                        )
                    }

                    // 🔹 نتعامل مع الـ Splash والتنقل بشكل منفصل
                    if (showSplash || splashState is SplashState.Loading) {
                        // عرض SplashScreen فوق الـ NavGraph
                        SplashScreen(
                            onAnimationComplete = {
                                showSplash = false
                            }
                        )
                    }

                    // 🔹 التنقل يتم مرة واحدة فقط باستخدام LaunchedEffect
                    LaunchedEffect(splashState, showSplash) {
                        if (!showSplash && splashState is SplashState.NavigateTo && !hasNavigated) {
                            hasNavigated = true
                            val destination = (splashState as SplashState.NavigateTo).route

                            // 🔹 استخدام navigate بدون animation للانتقال السلس
                            navController.navigate(destination) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RequestUsageStatsPermission() {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        // بعد العودة من الإعدادات
    }

    LaunchedEffect(Unit) {
        if (!hasUsageStatsPermission(context)) {
            launcher.launch(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }
    }
}

fun hasUsageStatsPermission(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        )
    } else {
        appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        )
    }
    return mode == AppOpsManager.MODE_ALLOWED
}