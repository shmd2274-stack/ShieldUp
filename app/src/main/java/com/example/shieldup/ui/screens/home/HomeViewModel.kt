package com.example.shieldup.ui.screens.home

import android.content.Context
import android.icu.text.SimpleDateFormat
import android.icu.util.Calendar
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shieldup.data.remote.DailyReportResponse
import com.example.shieldup.data.remote.WeeklyReportResponse
import com.example.shieldup.data.repository.ReportsRepository
import com.example.shieldup.domain.model.ClassificationLevel
import com.example.shieldup.domain.model.PermissionType
import com.example.shieldup.domain.model.WeeklyChartData
import com.example.shieldup.domain.model.gamesPackages
import com.example.shieldup.domain.repository.AuthRepository
import com.example.shieldup.domain.repository.UserPrefsRepository
import com.example.shieldup.ui.screens.games.getAppPermissions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userPrefsRepository: UserPrefsRepository,
    private val reportsRepository: ReportsRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun loadGamesData(context: Context) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val gamesData = withContext(Dispatchers.IO) {
                    getInstalledGamesWithRiskLevels(context)
                }

                _uiState.value = _uiState.value.copy(
                    games = gamesData,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "حدث خطأ غير معروف"
                )
            }
        }
    }

    fun loadWeeklyChartData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingWeeklyChart = true)

            val userEmail = authRepository.getCurrentUserEmail()
            if (userEmail == null) {
                _uiState.value = _uiState.value.copy(
                    isLoadingWeeklyChart = false,
                    weeklyChartError = "يجب تسجيل الدخول"
                )
                return@launch
            }

            val result = reportsRepository.getWeeklyReport(userEmail, null)

            result.fold(
                onSuccess = { weeklyReport ->
                    val chartData = convertWeeklyReportToChartData(weeklyReport)
                    _uiState.value = _uiState.value.copy(
                        weeklyChartData = chartData,
                        weeklyReport = weeklyReport,
                        isLoadingWeeklyChart = false
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoadingWeeklyChart = false,
                        weeklyChartError = error.message ?: "خطأ في تحميل البيانات"
                    )
                }
            )
        }
    }

    private suspend fun getInstalledGamesWithRiskLevels(context: Context): List<GameDisplayData> {
        val packageManager = context.packageManager
        val gamesData = mutableListOf<GameDisplayData>()

        for (game in gamesPackages) {
            try {
                // التحقق من تثبيت اللعبة
                packageManager.getPackageInfo(game.packageName, 0)

                // الحصول على مستوى الخطورة من SharedPreferences
                val riskLevelString = userPrefsRepository.getGameRisk(game.packageName)
                val riskLevel = when (riskLevelString) {
                    "HIGH" -> ClassificationLevel.HIGH
                    "MEDIUM" -> ClassificationLevel.MEDIUM
                    "LOW" -> ClassificationLevel.LOW
                    else -> ClassificationLevel.LOW // القيمة الافتراضية
                }

                // الحصول على الأذونات باستخدام الدالة من AppUtils
                val permissions = getAppPermissions(context, game.packageName)
                val permissionsText = formatPermissionsText(permissions)

                gamesData.add(
                    GameDisplayData(
                        gameName = game.name,
                        packageName = game.packageName,
                        riskLevel = riskLevel,
                        permissionsText = permissionsText,
                        permissions = permissions
                    )
                )
            } catch (e: Exception) {
                // اللعبة غير مثبتة - تجاهلها
            }
        }

        // ترتيب الألعاب حسب مستوى الخطورة (عالي -> متوسط -> منخفض)
        return gamesData.sortedByDescending { it.riskLevel.ordinal }
    }

    private fun formatPermissionsText(permissions: List<PermissionType>): String {
        if (permissions.isEmpty()) {
            return "لا توجد أذونات"
        }

        val permissionNames = permissions.map { permission ->
            when (permission) {
                PermissionType.CAMERA -> "الكاميرا"
                PermissionType.MICROPHONE -> "الميكروفون"
                PermissionType.LOCATION -> "الموقع"
                PermissionType.STORAGE -> "التخزين"
            }
        }

        return when {
            permissionNames.size <= 2 -> permissionNames.joinToString("، ")
            else -> permissionNames.take(2).joinToString("، ") + "..."
        }
    }

    fun convertWeeklyReportToChartData(weeklyReport: WeeklyReportResponse): List<WeeklyChartData> {

        val riskValueMap = mapOf(
            "Low Risk" to 0.2f,
            "Medium Risk" to 0.5f,
            "High Risk" to 0.9f,
            "منخفض" to 0.2f,
            "متوسط" to 0.5f,
            "مرتفع" to 0.9f
        )

        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dayFormat = SimpleDateFormat("EEEE", Locale("ar")) // اسم اليوم بالعربي

        // ✅ توليد أيام الأسبوع من week_start
        val startDate = inputFormat.parse(weeklyReport.week_start) ?: Date()
        val calendar = Calendar.getInstance()
        calendar.time = startDate

        val weekDates = mutableListOf<Date>()
        repeat(7) {
            weekDates.add(calendar.time)
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }

        // Map: date string -> list of risk values
        val dailyRiskValues = mutableMapOf<String, MutableList<Float>>()

        weeklyReport.apps.forEach { app ->
            app.daily_risks.forEach { (date, riskLevel) ->
                val riskValue = riskValueMap[riskLevel] ?: 0.2f
                dailyRiskValues.getOrPut(date) { mutableListOf() }.add(riskValue)
            }
        }

        // ✅ بناء الداتا بشكل صحيح حسب التاريخ
        return weekDates.map { date ->
            val dateString = inputFormat.format(date)
            val dayName = dayFormat.format(date)

            val values = dailyRiskValues[dateString] ?: emptyList()
            val avg = if (values.isNotEmpty()) values.average().toFloat() else 0.2f

            WeeklyChartData(dayName, avg)
        }
    }
    fun loadDailyReportsForWeek() {
        viewModelScope.launch {
            val userEmail = authRepository.getCurrentUserEmail()
            if (userEmail == null) return@launch

            try {
                val calendar = Calendar.getInstance()
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val reportsList = mutableListOf<DailyReportResponse>()

                repeat(7) {
                    val dateString = sdf.format(calendar.time)
                    val result = reportsRepository.getDailyReport(userEmail, dateString)

                    result.onSuccess { report ->
                        reportsList.add(report)
                    }

                    calendar.add(Calendar.DAY_OF_YEAR, -1)
                }

                _uiState.value = _uiState.value.copy(
                    weeklyDailyReports = reportsList.sortedBy { it.date }
                )
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}

data class HomeUiState(
    val games: List<GameDisplayData> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val weeklyChartData: List<WeeklyChartData> = emptyList(),
    val weeklyReport: WeeklyReportResponse? = null,
    val weeklyDailyReports: List<DailyReportResponse> = emptyList(),
    val isLoadingWeeklyChart: Boolean = false,
    val weeklyChartError: String? = null
)