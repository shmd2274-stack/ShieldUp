package com.example.shieldup.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import androidx.core.content.edit
import com.example.shieldup.MainActivity

@SuppressLint("AccessibilityPolicy")
class AppBlockerService : AccessibilityService() {

    companion object {
        private const val TAG = "AppBlockerService"
        private const val PREFS_NAME = "app_blocker_prefs"
        private var instance: AppBlockerService? = null

        fun isAppBlocked(context: Context, packageName: String): Boolean {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val isBlocked = prefs.getBoolean(packageName, false)
            Log.d(TAG, "Checking if $packageName is blocked: $isBlocked")
            return isBlocked
        }

        fun setAppBlocked(context: Context, packageName: String, blocked: Boolean) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit { putBoolean(packageName, blocked) }
            Log.d(TAG, "✅ Set $packageName blocked = $blocked")

            // طباعة جميع التطبيقات المقفلة حالياً
            val allBlocked = prefs.all.keys
            Log.d(TAG, "Currently blocked apps: $allBlocked")
        }

        fun getBlockedApps(context: Context): Set<String> {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.all.filter { it.value == true }.keys
        }

        fun isAccessibilityServiceEnabled(context: Context): Boolean {
            val expectedComponentName = ComponentName(context, AppBlockerService::class.java)
            val flatName = expectedComponentName.flattenToString()

            val enabledServices = try {
                Settings.Secure.getString(
                    context.contentResolver,
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error getting enabled services", e)
                ""
            }

            val isEnabled = enabledServices?.contains(flatName) == true ||
                    enabledServices?.contains(expectedComponentName.flattenToShortString()) == true

            Log.d(TAG, "Accessibility service enabled: $isEnabled")
            Log.d(TAG, "Enabled services: $enabledServices")
            Log.d(TAG, "Expected component: $flatName")

            return isEnabled
        }

        fun getCurrentForegroundPackage(context: Context): String? {
            return try {
                val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    val tasks = activityManager.appTasks
                    if (tasks.isNotEmpty()) {
                        val taskInfo = tasks[0].taskInfo
                        taskInfo?.topActivity?.packageName
                    } else {
                        null
                    }
                } else {
                    val runningTasks = activityManager.getRunningTasks(1)
                    if (runningTasks.isNotEmpty()) {
                        runningTasks[0].topActivity?.packageName
                    } else {
                        null
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error getting foreground package", e)
                null
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this

        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                    AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED or
                    AccessibilityEvent.TYPE_VIEW_CLICKED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                    AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS or
                    AccessibilityServiceInfo.DEFAULT
            notificationTimeout = 50
        }
        serviceInfo = info

        Log.d(TAG, "==========================================")
        Log.d(TAG, "AppBlockerService CONNECTED successfully!")
        Log.d(TAG, "Service Info: $serviceInfo")
        Log.d(TAG, "==========================================")

        Toast.makeText(this, "خدمة ShieldUP للحماية مفعلة", Toast.LENGTH_SHORT).show()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        try {
            when (event.eventType) {
                AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                    val packageName = event.packageName?.toString() ?: return

                    Log.d(TAG, "Window changed to: $packageName")

                    if (packageName == "com.example.shieldup" ||
                        packageName == "android" ||
                        packageName == "com.android.systemui" ||
                        packageName.startsWith("com.android.")) {
                        return
                    }

                    val isBlocked = isAppBlocked(this, packageName)
                    Log.d(TAG, "Checking if $packageName is blocked: $isBlocked")

                    if (isBlocked) {
                        Log.w(TAG, "🚫 BLOCKED APP DETECTED: $packageName")
                        blockApp(packageName)
                    } else {
                        Log.d(TAG, "✅ App allowed: $packageName")
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in onAccessibilityEvent", e)
        }
    }

    private fun blockApp(packageName: String) {
        try {
            Log.d(TAG, "Blocking app: $packageName")

            // إظهار رسالة للمستخدم
            Toast.makeText(this, "⛔ هذا التطبيق مقفل بواسطة ShieldUP", Toast.LENGTH_LONG).show()

            // فتح تطبيق ShieldUP
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP)
                putExtra("blocked_package", packageName)
            }
            startActivity(intent)

            // العودة إلى الشاشة الرئيسية
            Thread.sleep(100) // انتظار قصير
            performGlobalAction(GLOBAL_ACTION_HOME)

            Log.d(TAG, "Successfully blocked $packageName and returned to home")
        } catch (e: Exception) {
            Log.e(TAG, "Error blocking app: ${e.message}", e)
        }
    }

    override fun onInterrupt() {
        Log.d(TAG, "AppBlockerService interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
        Log.d(TAG, "AppBlockerService destroyed")
    }
}