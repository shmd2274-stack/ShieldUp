package com.example.shieldup.ui.screens.reports

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shieldup.data.repository.ReportsRepository
import com.example.shieldup.data.remote.DailyReportResponse
import com.example.shieldup.data.remote.WeeklyReportResponse
import com.example.shieldup.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val reportsRepository: ReportsRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _dailyReportState = MutableStateFlow<ReportsUiState<DailyReportResponse>>(ReportsUiState.Loading)
    val dailyReportState: StateFlow<ReportsUiState<DailyReportResponse>> = _dailyReportState.asStateFlow()

    private val _weeklyReportState = MutableStateFlow<ReportsUiState<WeeklyReportResponse>>(ReportsUiState.Loading)
    val weeklyReportState: StateFlow<ReportsUiState<WeeklyReportResponse>> = _weeklyReportState.asStateFlow()

    private val _appsListState = MutableStateFlow<ReportsUiState<List<String>>>(ReportsUiState.Loading)
    val appsListState: StateFlow<ReportsUiState<List<String>>> = _appsListState.asStateFlow()

    private val _sevenDaysReportState =
        MutableStateFlow<ReportsUiState<List<DailyReportResponse>>>(ReportsUiState.Loading)

    val sevenDaysReportState: StateFlow<ReportsUiState<List<DailyReportResponse>>> =
        _sevenDaysReportState.asStateFlow()

    fun loadDailyReport(date: Date? = null) {
        viewModelScope.launch {
            _dailyReportState.value = ReportsUiState.Loading

            val userEmail = authRepository.getCurrentUserEmail()
            if (userEmail == null) {
                _dailyReportState.value = ReportsUiState.Error("User not logged in")
                return@launch
            }

            val dateString = date?.let {
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(it)
            }

            val result = reportsRepository.getDailyReport(userEmail, dateString)

            _dailyReportState.value = result.fold(
                onSuccess = {
                    Log.d("ReportsViewModel", "Daily report loaded successfully: $it")
                    ReportsUiState.Success(it) },
                onFailure = { ReportsUiState.Error(it.message ?: "Unknown error") }
            )
        }
    }

    fun load7DaysDailyReport(date: Date? = null) {
        viewModelScope.launch {
            _sevenDaysReportState.value = ReportsUiState.Loading

            val userEmail = authRepository.getCurrentUserEmail()
            if (userEmail == null) {
                _sevenDaysReportState.value = ReportsUiState.Error("User not logged in")
                return@launch
            }

            try {
                val calendar = Calendar.getInstance()
                if (date != null) calendar.time = date

                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

                val reportsList = mutableListOf<DailyReportResponse>()

                repeat(7) {
                    val dateString = sdf.format(calendar.time)

                    val result = reportsRepository.getDailyReport(userEmail, dateString)

                    result.onSuccess { report ->
                        Log.d("ReportsViewModel", "Daily report loaded successfully: $report")
                        reportsList.add(report)
                    }.onFailure {
                        Log.e("ReportsViewModel", "Error loading date $dateString: ${it.message}")
                    }

                    calendar.add(Calendar.DAY_OF_YEAR, -1) // نرجع يوم ورا
                }

                // ترتيب حسب التاريخ (الأقدم → الأحدث)
                val sortedList = reportsList.sortedBy { it.date }

                _sevenDaysReportState.value = ReportsUiState.Success(sortedList)

            } catch (e: Exception) {
                _sevenDaysReportState.value =
                    ReportsUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun loadWeeklyReport(startDate: Date? = null) {
        viewModelScope.launch {
            _weeklyReportState.value = ReportsUiState.Loading

            val userEmail = authRepository.getCurrentUserEmail()
            if (userEmail == null) {
                _weeklyReportState.value = ReportsUiState.Error("User not logged in")
                return@launch
            }

            val dateString = startDate?.let {
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(it)
            }

            val result = reportsRepository.getWeeklyReport(userEmail, dateString)

            _weeklyReportState.value = result.fold(
                onSuccess = {
                    Log.d("ReportsViewModel", "Weekly report loaded successfully: $it")
                    ReportsUiState.Success(it) },
                onFailure = { ReportsUiState.Error(it.message ?: "Unknown error") }
            )
        }
    }

    fun loadAppsList() {
        viewModelScope.launch {
            _appsListState.value = ReportsUiState.Loading

            val userEmail = authRepository.getCurrentUserEmail()
            if (userEmail == null) {
                _appsListState.value = ReportsUiState.Error("User not logged in")
                return@launch
            }

            val result = reportsRepository.getAppsList(userEmail)

            _appsListState.value = result.fold(
                onSuccess = {
                    Log.d("ReportsViewModel", "Apps list loaded successfully: $it")
                    ReportsUiState.Success(it.apps) },
                onFailure = { ReportsUiState.Error(it.message ?: "Unknown error") }
            )
        }
    }
}

sealed class ReportsUiState<out T> {
    object Loading : ReportsUiState<Nothing>()
    data class Success<T>(val data: T) : ReportsUiState<T>()
    data class Error(val message: String) : ReportsUiState<Nothing>()
}