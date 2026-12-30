package com.example.shieldup.ui.screens.classification

import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shieldup.ai.data.GameSafetyChecker
import com.example.shieldup.data.repository.GameAnalysisRepository
import com.example.shieldup.data.repository.ReportsRepository
import com.example.shieldup.domain.model.ClassificationLevel
import com.example.shieldup.domain.model.Game
import com.example.shieldup.domain.model.gamesPackages
import com.example.shieldup.domain.repository.AuthRepository
import com.example.shieldup.service.AppBlockerService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameAnalysisViewModel @Inject constructor(
    private val repository: GameAnalysisRepository,
    private val gameSafetyChecker: GameSafetyChecker,
    private val reportsRepository: ReportsRepository,      // ⭐ إضافة ReportsRepository
    private val authRepository: AuthRepository,            // ⭐ إضافة AuthRepository
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _analysisResults = MutableStateFlow<List<GameAnalysisRepository.GameAnalysisResult>>(emptyList())
    val analysisResults: StateFlow<List<GameAnalysisRepository.GameAnalysisResult>> = _analysisResults

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing

    private val _blockedApps = MutableStateFlow<Set<String>>(emptySet())
    val blockedApps: StateFlow<Set<String>> = _blockedApps

    init {
        loadBlockedApps()
    }

    // ✅ استخدام gamesPackages مباشرة من الملف
    private val gamesList = gamesPackages

    fun analyzeAllGames() {
        viewModelScope.launch {
            _isAnalyzing.value = true
            Log.d("GameAnalysis_DEBUG", "========== STARTING ANALYSIS ==========")
            Log.d("GameAnalysis_DEBUG", "Total games in list: ${gamesList.size}")

            // تصفية الألعاب المثبتة فقط
            val installedGames = gamesList.filter { game ->
                try {
                    context.packageManager.getPackageInfo(game.packageName, 0)
                    Log.d("GameAnalysis_DEBUG", "✓ INSTALLED: ${game.name} - ${game.packageName}")
                    true
                } catch (e: PackageManager.NameNotFoundException) {
                    Log.d("GameAnalysis_DEBUG", "✗ NOT INSTALLED: ${game.name} - ${game.packageName}")
                    false
                }
            }

            installedGames.forEach { game ->
                try {
                    val result = gameSafetyChecker.analyzeGame(game)
                    Log.d("GameAnalysis_DEBUG", "✅ Result for ${game.name}: $result")
                    _analysisResults.update { current -> current + result }
//                    saveAnalysisData(result = result,game = game)
                    // إذا كان خطر، أرسل إشعار
                    if (result.riskLevel == ClassificationLevel.HIGH) {
                        sendBlockNotification(game.name)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            _isAnalyzing.value = false
        }
    }

    private fun sendBlockNotification(gameName: String) {
        // TODO: إرسال إشعار للوالد
    }
    private fun loadBlockedApps() {
        _blockedApps.value = AppBlockerService.getBlockedApps(context)
    }

    fun toggleAppBlock(packageName: String) {

        // ✅ هات الحالة الحقيقية من storage
        val currentlyBlocked = AppBlockerService.isAppBlocked(context, packageName)

        // اقلبها
        val newBlockedState = !currentlyBlocked

        AppBlockerService.setAppBlocked(context, packageName, newBlockedState)

        Log.d("GameAnalysis_DEBUG", "Toggle app block: $packageName")
        Log.d("GameAnalysis_DEBUG", "  Currently blocked: $currentlyBlocked")
        Log.d("GameAnalysis_DEBUG", "  New blocked state: $newBlockedState")

        loadBlockedApps()

        _analysisResults.update { currentResults ->
            currentResults.map { result ->
                if (result.game.packageName == packageName) {
                    result.copy(isBlocked = newBlockedState)
                } else {
                    result
                }
            }
        }
    }

    fun isAppBlocked(packageName: String): Boolean {
        return AppBlockerService.isAppBlocked(context, packageName)
    }

}