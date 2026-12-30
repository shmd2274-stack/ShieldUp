package com.example.shieldup.ai.data

import android.content.Context
import android.util.Log
import com.example.shieldup.data.remote.ApiService
import com.example.shieldup.data.remote.PredictionResponse
import com.example.shieldup.data.remote.SessionRequest
import com.example.shieldup.data.repository.GameAnalysisRepository
import com.example.shieldup.data.repository.GameAnalysisRepository.GameAnalysisResult
import com.example.shieldup.domain.model.ClassificationLevel
import com.example.shieldup.domain.model.Game
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// مثال: فحص لعبة معينة
class GameSafetyChecker(
    private val context: Context,
    private val apiService: ApiService
) {

    private val featureCollector = FeatureCollector(context)


    suspend fun checkGameSafety(game: Game): PredictionResponse {
        // 1. جمع البيانات
        val events = featureCollector.collectFeaturesForGame(game)

        // 2. إرسال إلى API
        val request = SessionRequest(
            session_id = "${game.packageName.replace(".", "_")}_${System.currentTimeMillis()}",
            events = events
        )
        Log.d("GameSafetyChecker", "API Request: $request")
        // 3. استلام النتيجة
        val response = apiService.predictSession(request).execute()
        if (response.isSuccessful && response.body() != null) {
            Log.d("GameSafetyChecker", "API Response: ${response.body()}")
            return response.body()!!
        } else {
            Log.e("GameSafetyChecker", "API call failed: ${response.code()}")
            Log.e("GameSafetyChecker", "Response body: ${response.errorBody()?.string()}")
            throw Exception("API call failed: ${response.code()}")
        }
    }
    suspend fun analyzeGame(game: Game):GameAnalysisResult = withContext(Dispatchers.IO){
        val result = checkGameSafety(game)
        Log.d("GameSafetyChecker", "API Response: $result")
        return@withContext GameAnalysisResult(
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
    }
}