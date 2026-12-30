// data/repository/GameAnalysisRepository.kt
package com.example.shieldup.data.repository

import android.content.Context
import com.example.shieldup.ai.data.FeatureCollector
import com.example.shieldup.data.remote.ApiService
import com.example.shieldup.data.remote.Event
import com.example.shieldup.data.remote.Probabilities
import com.example.shieldup.data.remote.SessionRequest
import com.example.shieldup.domain.model.ClassificationLevel
import com.example.shieldup.domain.model.Game
import com.example.shieldup.domain.model.gamesPackages
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

class GameAnalysisRepository(
    private val context: Context,
    private val apiService: ApiService
) {

    private val featureCollector = FeatureCollector(context)

    /**
     * تحليل لعبة واحدة
     */
    suspend fun analyzeGame(game: Game): GameAnalysisResult = withContext(Dispatchers.IO) {
        // 1. جمع الميزات
        val events = featureCollector.collectFeaturesForGame(game)

        // 2. إرسال إلى الـ API
        val request = SessionRequest(
            session_id = game.packageName,
            events = events.map { event ->
                Event(
                    cam_count = event.cam_count,
                    cam_duration = event.cam_duration,
                    cam_bg_ratio = event.cam_bg_ratio,
                    loc_freq = event.loc_freq,
                    loc_bg_ratio = event.loc_bg_ratio,
                    mic_duration = event.mic_duration,
                    mic_bg_flag = event.mic_bg_flag,
                    data_upload = event.data_upload,
                    data_download = event.data_download,
                    bg_data = event.bg_data,
                    reserved = event.reserved
                )
            }
        )

        // 3. استدعاء الـ API
        val response = apiService.predictSession(request).execute()

        return@withContext if (response.isSuccessful) {
            val result = response.body()
            GameAnalysisResult(
                game = game,
                riskLevel = when (result?.label) {
                    "Safe" -> ClassificationLevel.LOW
                    "Suspicious" -> ClassificationLevel.MEDIUM
                    "Dangerous" -> ClassificationLevel.HIGH
                    else -> ClassificationLevel.LOW
                },
                confidence = result?.confidence ?: 0f,
                probabilities = result?.probabilities,
                isBlocked = result?.label == "Dangerous"
            )
        } else {
            GameAnalysisResult(
                game = game,
                riskLevel = ClassificationLevel.LOW,
                confidence = 0f,
                isBlocked = false
            )
        }
    }

    /**
     * تحليل جميع الألعاب المثبتة
     */
    fun analyzeAllInstalledGames(): Flow<GameAnalysisResult> = flow {
        for (game in gamesPackages.filter { isAppInstalled(it.packageName) }) {
            emit(analyzeGame(game))
        }
    }

    private fun isAppInstalled(packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (e: Exception) {
            false
        }
    }

    // GameAnalysisRepository.kt
    suspend fun analyzeAllInstalledGamesOnce(): List<GameAnalysisResult> {
        val results = mutableListOf<GameAnalysisResult>()
        for (game in gamesPackages.filter { isAppInstalled(it.packageName) }) {
            try {
                val result = analyzeGame(game)
                results.add(result)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return results
    }

    data class GameAnalysisResult(
        val game: Game,
        val riskLevel: ClassificationLevel,
        val confidence: Float,
        val probabilities: Probabilities? = null,
        val isBlocked: Boolean = false
    )
}