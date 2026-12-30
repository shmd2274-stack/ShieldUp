package com.example.shieldup.ui.screens.reports

import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.shieldup.R
import com.example.shieldup.data.remote.DailyAppSummary
import com.example.shieldup.data.remote.DailyReportResponse
import com.example.shieldup.data.remote.WeeklyReportResponse
import com.example.shieldup.domain.model.WeeklyChartData
import com.example.shieldup.ui.components.TopBarState
import com.example.shieldup.ui.components.TopBarUiState
import com.example.shieldup.ui.components.WeeklyChart
import com.example.shieldup.ui.theme.DINNextArabic
import com.example.shieldup.ui.theme.GrayLight
import com.example.shieldup.ui.theme.HomeHeaderTextStyle
import com.example.shieldup.ui.theme.PrimaryText
import com.example.shieldup.utils.ReportDownloader
import java.text.SimpleDateFormat
import java.util.*

val ReportsWeekTextStyle = TextStyle(
    fontFamily = DINNextArabic,
    fontWeight = FontWeight.Medium,
    fontSize = 14.sp,
    lineHeight = 20.sp,
    textAlign = TextAlign.Start,
    color = PrimaryText,
    letterSpacing = 0.01.em
)

val ReportsGeneralTextStyle = TextStyle(
    fontFamily = DINNextArabic,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 20.sp,
    textAlign = TextAlign.Start,
    color = PrimaryText,
    letterSpacing = 0.01.em
)

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ReportsScreen() {
    LaunchedEffect(Unit) {
        TopBarState.update(
            TopBarUiState(
                showLogo = true
            )
        )
    }
    val viewModel: ReportsViewModel = hiltViewModel()

    LaunchedEffect(Unit) {
        viewModel.loadDailyReport()
        viewModel.loadWeeklyReport()
        viewModel.load7DaysDailyReport()

    }

    val dailyReportState by viewModel.dailyReportState.collectAsState()
    val weeklyReportState by viewModel.weeklyReportState.collectAsState()
    val sevenDaysReportState by viewModel.sevenDaysReportState.collectAsState()

    val context = LocalContext.current
    val reportDownloader = remember { ReportDownloader(context) }
    // تنسيق التاريخ بالعربية
    val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale("ar"))
    val currentDate = dateFormat.format(Date())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(PaddingValues(start = 12.dp, end = 12.dp, bottom = 150.dp))
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = stringResource(R.string.reports_header),
            style = HomeHeaderTextStyle,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(30.dp))

        // ✅ Weekly Summary
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(24.dp))
                .background(Color.White, RoundedCornerShape(24.dp))
                .border(1.dp, Color(0x8A01366D), RoundedCornerShape(24.dp))
                .padding(16.dp)
        ) {
            // عرض الرسم البياني الأسبوعي
            when (weeklyReportState) {
                is ReportsUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is ReportsUiState.Success -> {
                    val weeklyReport = (weeklyReportState as ReportsUiState.Success<WeeklyReportResponse>).data

                    // عرض نطاق التواريخ الأسبوعي
                    Text(
                        text = "${formatDate(weeklyReport.week_start)} – ${formatDate(weeklyReport.week_end)}",
                        style = ReportsWeekTextStyle,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // عرض الملخص العام بناءً على التقرير
                    val generalReportText = generateGeneralReportText(weeklyReport, dailyReportState)
                    Text(
                        text = generalReportText,
                        style = ReportsGeneralTextStyle
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // عرض التقارير اليومية
                    when (sevenDaysReportState) {
                        is ReportsUiState.Loading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                        is ReportsUiState.Success -> {
                            val sevenDaysReport = (sevenDaysReportState as ReportsUiState.Success<List<DailyReportResponse>>).data
                            for (dailyReport in sevenDaysReport) {
                                if (dailyReport.apps.isNotEmpty()){
                                    DailyReportItemFromData(dailyReport)
                                }
                            }
                        }
                        is ReportsUiState.Error -> {
                            Text(
                                text = "خطأ في تحميل التقارير اليومية: ${(sevenDaysReportState as ReportsUiState.Error).message}",
                                color = Color.Red,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // عرض الرسم البياني
                    val chartData = convertWeeklyReportToChartData(weeklyReport)
                    WeeklyChart(chartData)

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        DownloadReportButton(
                            onClick = {
                                when (weeklyReportState) {
                                    is ReportsUiState.Success -> {
                                        val weeklyReport = (weeklyReportState as ReportsUiState.Success<WeeklyReportResponse>).data
                                        val dailyReports = if (sevenDaysReportState is ReportsUiState.Success) {
                                            (sevenDaysReportState as ReportsUiState.Success<List<DailyReportResponse>>).data
                                        } else {
                                            emptyList()
                                        }
                                        reportDownloader.downloadWeeklyReport(weeklyReport, dailyReports)
                                    }
                                    else -> {
                                        Toast.makeText(context, "لا توجد بيانات للتحميل", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        )
                    }
                }
                is ReportsUiState.Error -> {
                    Text(
                        text = "خطأ في تحميل التقرير الأسبوعي: ${(weeklyReportState as ReportsUiState.Error).message}",
                        color = Color.Red,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun DailyReportItemFromData(dailyReport: DailyReportResponse) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(5.dp)
    ) {
        Text(
            text = formatDate(dailyReport.date),
            style = ReportsWeekTextStyle,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))


        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .clip(RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.CenterStart
        ) {
            Image(
                painter = painterResource(id = R.drawable.report_bg),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                // عرض التطبيقات الأكثر والأقل خطورة
                if (dailyReport.apps.size > 1) {
                    if (dailyReport.most_dangerous_app != null) {
                        Text(
                            text = "الألعاب الأكثر نشاطا: ${dailyReport.most_dangerous_app}",
                            style = ReportsGeneralTextStyle,
                            color = Color.White
                        )
                    }

                    if (dailyReport.safest_app != null) {
                        Text(
                            text = "الأقل نشاطا: ${dailyReport.safest_app}",
                            style = ReportsGeneralTextStyle,
                            color = Color.White
                        )
                    }
                }else{
                    if (dailyReport.safest_app != null) {
                        Text(
                            text = "الألعاب : ${dailyReport.safest_app}",
                            style = ReportsGeneralTextStyle,
                            color = Color.White
                        )
                    }
                }
                // عرض مستوى الخطورة العام
                val riskText = when (dailyReport.overall_risk_level) {
                    "منخفض" -> "منخفض"
                    "متوسط" -> "متوسط"
                    "مرتفع" -> "مرتفع"
                    else -> dailyReport.overall_risk_level
                }

                Text(
                    text = "ملاحظه : $riskText مع تغيّرات ملحوظة في منتصف الأسبوع.",
                    style = ReportsGeneralTextStyle,
                    color = Color.White
                )
            }
        }

    }
}

@Composable
fun DownloadReportButton(
    onClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(180.dp)
                .height(40.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.download_report_btn),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.FillBounds
            )

            Row(
                modifier = Modifier
                    .matchParentSize()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "تحميل التقرير",
                    style = ReportsWeekTextStyle,
                    fontSize = 14.sp,
                    color = Color.White
                )
                Spacer(Modifier.width(6.dp))
                Image(
                    painter = painterResource(id = R.drawable.download_ic),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// دالة مساعدة لتنسيق التاريخ
fun formatDate(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val outputFormat = SimpleDateFormat("dd MMMM yyyy", Locale("ar"))
        val date = inputFormat.parse(dateString)
        outputFormat.format(date ?: Date())
    } catch (e: Exception) {
        dateString
    }
}

// دالة لتحويل التقرير الأسبوعي إلى بيانات الرسم البياني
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

// دالة لتوليد نص الملخص العام
fun generateGeneralReportText(weeklyReport: WeeklyReportResponse, dailyReportState: ReportsUiState<DailyReportResponse>): String {
    val mostDangerous = weeklyReport.most_dangerous_app ?: "لا يوجد"

    return when {
        mostDangerous != "لا يوجد" -> "مستوى النشاط العام: مرتفع مع تغيّرات ملحوظة في منتصف الأسبوع. التطبيق الأكثر خطورة هذا الأسبوع هو $mostDangerous."
        else -> "مستوى النشاط العام: متوسط مع نشاط مستقر طوال الأسبوع."
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
@Preview(showBackground = true)
fun ReportsScreenPreview() {
    ReportsScreen()
}