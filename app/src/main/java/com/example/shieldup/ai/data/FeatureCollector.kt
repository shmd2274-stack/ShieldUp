package com.example.shieldup.ai.data

import android.annotation.SuppressLint
import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.TrafficStats
import android.os.Build
import com.example.shieldup.data.remote.Event
import com.example.shieldup.domain.model.Game
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.lang.reflect.Method
import java.time.LocalDate
import java.time.ZoneId

class FeatureCollector(private val context: Context) {

    companion object {
        const val TIMESTEPS = 30  // عدد الخطوات الزمنية المطلوبة للمودل
        const val INTERVAL_MS = 60000L  // كل فترة = دقيقة واحدة (60,000 ميلي ثانية)
    }

    /**
     * جمع الميزات للعبة
     * يعيد قائمة من TIMESTEPS من FeatureEvent (كل حدث يمثل دقيقة واحدة)
     */
    suspend fun collectFeaturesForGame(game: Game): List<Event> = withContext(Dispatchers.IO) {
        val events = mutableListOf<Event>()

        val endTime = System.currentTimeMillis()
        val startTime = endTime - (TIMESTEPS * INTERVAL_MS)  // آخر 30 دقيقة

        // نجمع البيانات لكل دقيقة على حدة
        for (i in 0 until TIMESTEPS) {
            val intervalStart = startTime + (i * INTERVAL_MS)
            val intervalEnd = intervalStart + INTERVAL_MS

            val features = collectFeaturesForInterval(
                game.packageName,
                intervalStart,
                intervalEnd
            )
            events.add(features)
        }

        events
    }

    private fun collectFeaturesForInterval(
        packageName: String,
        startTime: Long,
        endTime: Long
    ): Event {
        val usageStats = getUsageStatsForInterval(packageName, startTime, endTime)

        // وقت الاستخدام في المقدمة (بالثواني)
        val foregroundTime = (usageStats?.totalTimeInForeground ?: 0) / 1000f

        // وقت الاستخدام في الخلفية (بالثواني)
        val backgroundTime = getBackgroundTimeViaReflection(usageStats) / 1000f

        val totalTime = foregroundTime + backgroundTime

        // الحصول على أذونات التطبيق
        val permissions = getAppPermissions(packageName)

        return Event(
            // ميزات الكاميرا
            cam_count = if (permissions.contains("CAMERA")) {
                (foregroundTime / 60f).coerceAtMost(100f)
            } else 0f,

            cam_duration = if (permissions.contains("CAMERA")) foregroundTime else 0f,

            cam_bg_ratio = if (permissions.contains("CAMERA") && totalTime > 0) {
                (backgroundTime / totalTime).coerceAtMost(1f)
            } else 0f,

            // ميزات الموقع
            loc_freq = if (permissions.contains("ACCESS_FINE_LOCATION") ||
                permissions.contains("ACCESS_COARSE_LOCATION")) {
                (foregroundTime / 30f).coerceAtMost(50f)
            } else 0f,

            loc_bg_ratio = if ((permissions.contains("ACCESS_FINE_LOCATION") ||
                        permissions.contains("ACCESS_COARSE_LOCATION")) && totalTime > 0) {
                (backgroundTime / totalTime).coerceAtMost(1f)
            } else 0f,

            // ميزات الميكروفون
            mic_duration = if (permissions.contains("RECORD_AUDIO")) foregroundTime else 0f,

            mic_bg_flag = if (permissions.contains("RECORD_AUDIO") && backgroundTime > 0) 1 else 0,

            // ميزات البيانات
            data_upload = if (permissions.contains("INTERNET")) {
                (foregroundTime * 5f).coerceAtMost(1000f)
            } else 0f,

            data_download = if (permissions.contains("INTERNET")) {
                (foregroundTime * 10f).coerceAtMost(2000f)
            } else 0f,

            bg_data = if (permissions.contains("INTERNET") && backgroundTime > 0) {
                (backgroundTime * 8f).coerceAtMost(500f)
            } else 0f,

            reserved = 0f
        )
    }

    @SuppressLint("SoonBlockedPrivateApi")
    private fun getBackgroundTimeViaReflection(usageStats: UsageStats?): Long {
        if (usageStats == null) return 0L

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val field = UsageStats::class.java.getDeclaredField("mTotalTimeInBackground")
                field.isAccessible = true
                field.getLong(usageStats)
            } else {
                0L
            }
        } catch (e: Exception) {
            try {
                val method: Method = UsageStats::class.java.getDeclaredMethod("getTotalTimeInBackground")
                method.isAccessible = true
                (method.invoke(usageStats) as? Long) ?: 0L
            } catch (e2: Exception) {
                0L
            }
        }
    }

    private fun getUsageStatsForInterval(
        packageName: String,
        startTime: Long,
        endTime: Long
    ): UsageStats? {
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startTime,
            endTime
        )

        return stats?.find { it.packageName == packageName }
    }
    private fun getNetworkUsage(packageName: String): Pair<Float, Float> {
        val uid = context.packageManager.getApplicationInfo(packageName, 0).uid
        val rx = TrafficStats.getUidRxBytes(uid).toFloat()
        val tx = TrafficStats.getUidTxBytes(uid).toFloat()
        return Pair(tx / 1024f, rx / 1024f)
    }

    private fun getAppPermissions(packageName: String): List<String> {
        val permissions = mutableListOf<String>()

        try {
            val packageInfo = context.packageManager.getPackageInfo(
                packageName,
                PackageManager.GET_PERMISSIONS
            )

            packageInfo.requestedPermissions?.forEach { permission ->
                when {
                    permission.contains("CAMERA", ignoreCase = true) -> permissions.add("CAMERA")
                    permission.contains("LOCATION", ignoreCase = true) -> permissions.add("ACCESS_FINE_LOCATION")
                    permission.contains("RECORD_AUDIO", ignoreCase = true) -> permissions.add("RECORD_AUDIO")
                    permission.contains("INTERNET", ignoreCase = true) -> permissions.add("INTERNET")
                }
            }
        } catch (e: PackageManager.NameNotFoundException) {
            // اللعبة غير مثبتة
        }

        return permissions
    }
}