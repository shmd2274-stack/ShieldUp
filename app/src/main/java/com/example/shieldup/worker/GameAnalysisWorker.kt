package com.example.shieldup.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.example.shieldup.ai.data.GameSafetyChecker
import com.example.shieldup.data.repository.ReportsRepository
import com.example.shieldup.data.repository.sendBlockingNotificationEmail
import com.example.shieldup.data.repository.sendDailyStatusEmail
import com.example.shieldup.data.repository.sendRiskChangeEmail
import com.example.shieldup.domain.model.ClassificationLevel
import com.example.shieldup.domain.model.Game
import com.example.shieldup.domain.model.gamesPackages
import com.example.shieldup.domain.repository.AuthRepository
import com.example.shieldup.domain.repository.UserPrefsRepository
import com.example.shieldup.service.AppBlockerService
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltWorker
class GameAnalysisWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val gameSafetyChecker: GameSafetyChecker,
    private val reportsRepository: ReportsRepository,
    private val authRepository: AuthRepository,
    private val userPrefsRepository: UserPrefsRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                Log.d("GameAnalysisWorker", "========== WORKER STARTED ==========")

                // 1. الحصول على userEmail
                val userEmail = authRepository.getCurrentUserEmail()
                if (userEmail == null) {
                    Log.e("GameAnalysisWorker", "❌ User email not found! Cannot save reports.")
                    return@withContext Result.failure(
                        workDataOf("error" to "User email not found")
                    )
                }
                Log.d("GameAnalysisWorker", "✅ User email: $userEmail")

                // 2. قائمة الألعاب المثبتة
                val gamesToAnalyze = getInstalledGames()
                Log.d("GameAnalysisWorker", "📱 Found ${gamesToAnalyze.size} installed games to analyze")

                var successCount = 0
                var failureCount = 0

                // 3. تحليل كل لعبة وحفظ النتيجة
                for (game in gamesToAnalyze) {
                    try {
                        Log.d("GameAnalysisWorker", "🔍 Analyzing: ${game.name} (${game.packageName})")

                        // تحليل اللعبة
                        val result = gameSafetyChecker.analyzeGame(game)

                        Log.d("GameAnalysisWorker", "📊 Result for ${game.name}: ${result.riskLevel} (confidence: ${result.confidence})")

                        val oldRisk = userPrefsRepository.getGameRisk(game.packageName)
                        val newRisk = result.riskLevel
                        val shouldSendDaily = userPrefsRepository.shouldSendDailyNotification(game.packageName)


                        // Check if we need to send notification
                        val shouldSendNotification = when {
                            // New HIGH risk detection -> block and notify
                            oldRisk == null && newRisk == ClassificationLevel.HIGH -> {
                                Log.w("GameAnalysisWorker", "🚫 Auto-blocking new HIGH risk app: ${game.name}")
                                AppBlockerService.setAppBlocked(applicationContext, game.packageName, true)
                                sendBlockingEmail(userEmail, game.name)
                                true
                            }

                            // Risk changed to HIGH
                            oldRisk != null && oldRisk != newRisk.name && newRisk == ClassificationLevel.HIGH -> {
                                Log.w("GameAnalysisWorker", "🚫 Risk changed to HIGH - blocking: ${game.name}")
                                AppBlockerService.setAppBlocked(applicationContext, game.packageName, true)
                                sendBlockingEmail(userEmail, game.name)
                                true
                            }

                            // Risk changed (but not to HIGH)
                            oldRisk != null && oldRisk != newRisk.name -> {
                                Log.d("GameAnalysisWorker", "⚠️ Risk changed for ${game.name}: $oldRisk -> $newRisk")
                                sendRiskChangeNotificationEmail(userEmail, game.name, oldRisk, newRisk)
                                true
                            }

                            // No risk change, but 24 hours passed since last notification
                            shouldSendDaily -> {
                                Log.d("GameAnalysisWorker", "📅 Daily notification for ${game.name} (no risk change)")
                                sendDailyStatusEmail(userEmail, game.name, newRisk)
                                true
                            }

                            else -> false
                        }

                        // Update last notification timestamp if we sent one
                        if (shouldSendNotification) {
                            userPrefsRepository.setLastNotificationDate(
                                game.packageName,
                                System.currentTimeMillis()
                            )
                        }
                        userPrefsRepository.saveGameRisk(game.packageName, newRisk.name)

                        // حفظ النتيجة في Reports API
                        val saveResult = saveAnalysisResult(
                            userEmail = userEmail,
                            gameName = game.name,
                            packageName = game.packageName,
                            result = result
                        )

                        if (saveResult) {
                            successCount++
                            Log.d("GameAnalysisWorker", "✅ Saved report for ${game.name}")
                        } else {
                            failureCount++
                            Log.e("GameAnalysisWorker", "❌ Failed to save report for ${game.name}")
                        }

                    } catch (e: Exception) {
                        failureCount++
                        Log.e("GameAnalysisWorker", "❌ Error analyzing ${game.name}: ${e.message}")
                        e.printStackTrace()
                    }
                }

                Log.d("GameAnalysisWorker", "========== WORKER COMPLETED ==========")
                Log.d("GameAnalysisWorker", "📊 Summary: $successCount succeeded, $failureCount failed")

                Result.success(
                    workDataOf(
                        "success_count" to successCount,
                        "failure_count" to failureCount,
                        "total_games" to gamesToAnalyze.size
                    )
                )

            } catch (e: Exception) {
                Log.e("GameAnalysisWorker", "❌ Worker failed with exception: ${e.message}")
                e.printStackTrace()
                Result.failure(
                    workDataOf("error" to (e.message ?: "Unknown error"))
                )
            }
        }
    }

    /**
     * ✅ إرسال بريد إلكتروني بالعربية عند حظر لعبة خطيرة جداً
     */
    private suspend fun sendBlockingEmail(userEmail: String, appName: String) {
        try {
            Log.d("GameAnalysisWorker", "📧 [BLOCKING] Preparing to send Arabic email to $userEmail for $appName")

            // استخدام نفس دالة إرسال البريد المستخدمة في OTP ولكن مع محتوى مختلف
            sendBlockingNotificationEmail(
                toEmail = userEmail,
                appName = appName
            )

            Log.d("GameAnalysisWorker", "✅ [BLOCKING] Email sent successfully to $userEmail")

        } catch (e: Exception) {
            Log.e("GameAnalysisWorker", "❌ Exception in sendBlockingEmail: ${e.message}")
            e.printStackTrace()
        }
    }

    /**
     * إرسال بريد إلكتروني عند تغيير مستوى الخطورة (للحالات الأخرى)
     */
    private suspend fun sendRiskChangeNotificationEmail(
        userEmail: String,
        appName: String,
        oldRisk: String,
        newRisk: ClassificationLevel
    ) {
        try {
            Log.d("GameAnalysisWorker", "📧 Preparing to send risk change email to $userEmail for $appName")

            sendRiskChangeEmail(
                toEmail = userEmail,
                appName = appName,
                oldRisk = oldRisk,
                newRisk = newRisk
            )

            Log.d("GameAnalysisWorker", "✅ Risk change email sent successfully to $userEmail")

        } catch (e: Exception) {
            Log.e("GameAnalysisWorker", "❌ Exception in sendRiskChangeNotificationEmail: ${e.message}")
            e.printStackTrace()
        }
    }

    /**
     * الحصول على قائمة الألعاب المثبتة
     */
    private fun getInstalledGames(): List<Game> {
        val installedGames = mutableListOf<Game>()
        val packageManager = applicationContext.packageManager

        for (game in gamesPackages) {
            try {
                packageManager.getPackageInfo(game.packageName, 0)
                installedGames.add(game)
                Log.d("GameAnalysisWorker", "✓ INSTALLED: ${game.name}")
            } catch (e: Exception) {
                Log.d("GameAnalysisWorker", "✗ NOT INSTALLED: ${game.name}")
            }
        }

        return installedGames
    }

    /**
     * حفظ نتيجة التحليل في Reports API
     */
    private suspend fun saveAnalysisResult(
        userEmail: String,
        gameName: String,
        packageName: String,
        result: com.example.shieldup.data.repository.GameAnalysisRepository.GameAnalysisResult
    ): Boolean {
        return try {
            val sessionId = "${packageName}_${System.currentTimeMillis()}"

            val saveResult = reportsRepository.savePrediction(
                userEmail = userEmail,
                appName = gameName,
                sessionId = sessionId,
                riskLevel = result.riskLevel,
                confidence = result.confidence,
                probabilities = result.probabilities
            )

            var isSuccess = false
            saveResult.fold(
                onSuccess = { response ->
                    Log.d("GameAnalysisWorker", "✅ Successfully saved report for $gameName: ${response.status}")
                    isSuccess = true
                },
                onFailure = { error ->
                    Log.e("GameAnalysisWorker", "❌ Failed to save report for $gameName: ${error.message}")
                    isSuccess = false
                }
            )
            isSuccess

        } catch (e: Exception) {
            Log.e("GameAnalysisWorker", "❌ Exception while saving report for $gameName: ${e.message}")
            false
        }
    }
}