package com.example.shieldup.ai.data

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.TrafficStats
import com.example.shieldup.data.remote.Event
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NewFeatureCollector(private val context: Context) {

    companion object {
        const val TIMESTEPS = 30              // عدد الخطوات الزمنية (يجب أن يساوي المودل)
        const val INTERVAL_MS = 60_000L       // 1 دقيقة
    }
    private val prefs =
        context.getSharedPreferences("network_stats", Context.MODE_PRIVATE)

    /**
     * جمع بيانات الجلسة لتطبيق معين
     * @param packageName اسم حزمة التطبيق المراد فحصه
     * @return قائمة من 30 Event (لكل دقيقة)
     */
    suspend fun collectSession(packageName: String): List<Event> =
        withContext(Dispatchers.IO) {

            val usageStatsManager =
                context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

            val now = System.currentTimeMillis()
            val events = mutableListOf<Event>()

            val (upload, download) = getNetworkUsageForPackage(packageName)

            for (i in TIMESTEPS downTo 1) {

                val end = now - (i - 1) * INTERVAL_MS
                val start = end - INTERVAL_MS

                val (fgTime, bgTime) = getForegroundBackgroundTime(
                    usageStatsManager,
                    packageName,
                    start,
                    end
                )

                val totalTime = fgTime + bgTime

                val event = Event(
                    cam_count = estimateCameraUsage(fgTime).coerceAtMost(100f),
                    cam_duration = fgTime.coerceAtMost(200f),
                    cam_bg_ratio = ratio(bgTime, totalTime).coerceAtMost(1f),

                    loc_freq = (fgTime / 30f).coerceAtMost(50f),
                    loc_bg_ratio = ratio(bgTime, totalTime).coerceAtMost(1f),

                    mic_duration = fgTime.coerceAtMost(200f),
                    mic_bg_flag = if (bgTime > 0) 1 else 0,

                    // ✅ نفس القيمة لكل timestep (حل مؤقت)
                    data_upload = upload.coerceAtMost(2000f),
                    data_download = download.coerceAtMost(3000f),
                    bg_data = (if (bgTime > 0) upload * 0.5f else 0f).coerceAtMost(800f),

                    reserved = 0f
                )

                events.add(event)
            }

            events
        }

    // ----------------------------
    // حساب وقت المقدمة والخلفية باستخدام UsageEvents
    // ----------------------------
    private fun getForegroundBackgroundTime(
        usageStatsManager: UsageStatsManager,
        packageName: String,
        start: Long,
        end: Long
    ): Pair<Float, Float> {

        val usageEvents = usageStatsManager.queryEvents(start, end)
        var event = UsageEvents.Event()

        var lastForegroundTime = 0L
        var fgTime = 0L

        while (usageEvents.hasNextEvent()) {
            usageEvents.getNextEvent(event)

            if (event.packageName != packageName) continue

            when (event.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND -> {
                    lastForegroundTime = event.timeStamp
                }

                UsageEvents.Event.MOVE_TO_BACKGROUND -> {
                    if (lastForegroundTime != 0L) {
                        fgTime += (event.timeStamp - lastForegroundTime)
                        lastForegroundTime = 0L
                    }
                }
            }
        }

        // إذا كان التطبيق لا يزال في المقدمة في نهاية الفترة
        if (lastForegroundTime != 0L) {
            fgTime += (end - lastForegroundTime)
        }

        val total = end - start
        val bgTime = total - fgTime

        return Pair(fgTime / 1000f, bgTime / 1000f)
    }

    // ----------------------------
    // بيانات الشبكة الحقيقية للتطبيق المطلوب
    // ----------------------------
    private fun getNetworkUsageForPackage(packageName: String): Pair<Float, Float> {
        return try {
            val appInfo = context.packageManager.getApplicationInfo(packageName, 0)
            val uid = appInfo.uid

            val currentRx = TrafficStats.getUidRxBytes(uid).toFloat()
            val currentTx = TrafficStats.getUidTxBytes(uid).toFloat()

            val lastRx = prefs.getFloat("${packageName}_rx", -1f)
            val lastTx = prefs.getFloat("${packageName}_tx", -1f)

            // 🧠 أول مرة → نعمل init بس
            if (lastRx == -1f || lastTx == -1f) {
                prefs.edit()
                    .putFloat("${packageName}_rx", currentRx)
                    .putFloat("${packageName}_tx", currentTx)
                    .apply()

                return Pair(0f, 0f)
            }

            val deltaRx = (currentRx - lastRx).coerceAtLeast(0f)
            val deltaTx = (currentTx - lastTx).coerceAtLeast(0f)

            // تحديث القيم
            prefs.edit()
                .putFloat("${packageName}_rx", currentRx)
                .putFloat("${packageName}_tx", currentTx)
                .apply()

            val uploadKB = deltaTx / 1024f
            val downloadKB = deltaRx / 1024f

            Pair(uploadKB, downloadKB)

        } catch (e: Exception) {
            Pair(0f, 0f)
        }
    }

    // ----------------------------
    // تقدير استخدام الكاميرا
    // ----------------------------
    private fun estimateCameraUsage(fgTime: Float): Float {
        return fgTime / 60f
    }

    // ----------------------------
    // دوال مساعدة
    // ----------------------------
    private fun ratio(a: Float, b: Float): Float {
        return if (b == 0f) 0f else a / b
    }
}
