// HomeScreen.kt - محدث مع Weekly Chart
package com.example.shieldup.ui.screens.home

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.shieldup.R
import com.example.shieldup.domain.model.ClassificationLevel
import com.example.shieldup.domain.model.PermissionType
import com.example.shieldup.navigation.BottomNavItem
import com.example.shieldup.navigation.Screen
import com.example.shieldup.ui.components.CustomAlertDialog
import com.example.shieldup.ui.components.TopBarState
import com.example.shieldup.ui.components.TopBarUiState
import com.example.shieldup.ui.components.WeeklyChart
import com.example.shieldup.ui.screens.reports.ReportsWeekTextStyle
import com.example.shieldup.ui.theme.GrayLight
import com.example.shieldup.ui.theme.HomeContainerBackGround
import com.example.shieldup.ui.theme.HomeHeaderTextStyle
import com.example.shieldup.ui.theme.HomeSecoundryTextStyle
import com.example.shieldup.ui.theme.HomeThirdTextStyle
import com.example.shieldup.ui.theme.PrimaryText
import com.example.shieldup.utils.ReportDownloader

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(
    navController: NavHostController,
    shouldShowAlert: Boolean = false,
    onAlertShown: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) {
        TopBarState.update(
            TopBarUiState(
                showLogo = true,
                icon = R.drawable.profile_icon,
                onIconClick = {
                    navController.navigate(Screen.Profile.route)
                }
            )
        )
    }

    val context = LocalContext.current
    var showAlert by remember { mutableStateOf(shouldShowAlert) }
    var showAllGames by remember { mutableStateOf(false) }
    val reportDownloader = remember { ReportDownloader(context) }
    // جمع حالة الـ UI من ViewModel
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // تحميل البيانات عند بدء الشاشة
    LaunchedEffect(Unit) {
        viewModel.loadGamesData(context)
        viewModel.loadWeeklyChartData()
        viewModel.loadDailyReportsForWeek()
    }

    if (showAlert) {
        CustomAlertDialog(
            onDismiss = {
                showAlert = false
                onAlertShown()
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(PaddingValues(start = 12.dp, end = 12.dp, top = 0.dp, bottom = 150.dp))
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = stringResource(R.string.control_page),
            style = HomeHeaderTextStyle,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(40.dp))

        // قائمة الألعاب
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(24.dp))
                .background(HomeContainerBackGround, RoundedCornerShape(24.dp))
                .border(1.dp, HomeContainerBackGround, RoundedCornerShape(24.dp))
                .padding(horizontal = 12.dp, vertical = 20.dp)
        ){
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryText, RoundedCornerShape(24.dp))
                    .border(1.dp, Color(0x8A01366D), RoundedCornerShape(24.dp))
                    .padding(horizontal = 12.dp, vertical = 25.dp)
            ) {
                Column {
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "التصنيفات",
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                            style = HomeSecoundryTextStyle
                        )

                        // خط
                        Spacer(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(1.dp)
                                .background(Color(0xFFBDBDBD))
                        )
                        Text(
                            text = "الاذونات",
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                            style = HomeSecoundryTextStyle
                        )
                        // خط
                        Spacer(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(1.dp)
                                .background(Color(0xFFBDBDBD))
                        )
                        Text(
                            text = "اسم اللعبه",
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                            style = HomeSecoundryTextStyle
                        )
                    }

                    // عرض البيانات الحقيقية
                    when {
                        uiState.isLoading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                        uiState.error != null -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "حدث خطأ: ${uiState.error}",
                                    style = HomeThirdTextStyle,
                                    color = Color.Red
                                )
                            }
                        }
                        uiState.games.isEmpty() -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "لا توجد ألعاب مثبتة",
                                    style = HomeThirdTextStyle,
                                    color = Color.Gray
                                )
                            }
                        }
                        else -> {
                            val gamesToShow = if (showAllGames) uiState.games else uiState.games.take(3)

                            gamesToShow.forEach { gameData ->
                                HomeMainContainer(gameData)
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            if (uiState.games.size > 3) {
                                Spacer(Modifier.height(10.dp))

                                MoreButton(
                                    isExpanded = showAllGames,
                                    onClick = {
                                        showAllGames = !showAllGames
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Weekly Chart Section
        WeeklyChartSection(
            uiState = uiState,
            onMoreClick = {
                navController.navigate(BottomNavItem.Reports.route)
            },
            onDownloadClick = {
                uiState.weeklyReport?.let { weeklyReport ->
                    val dailyReports = uiState.weeklyDailyReports
                    reportDownloader.downloadWeeklyReport(weeklyReport, dailyReports)
                } ?: run {
                    Toast.makeText(context, "لا توجد بيانات للتحميل", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}

@Composable
fun WeeklyChartSection(
    uiState: HomeUiState,
    onMoreClick: () -> Unit,
    onDownloadClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(24.dp))
            .background(Color.White, RoundedCornerShape(24.dp))
            .border(1.dp, Color(0x8A01366D), RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Column {
            // عنوان القسم
            Text(
                text = "الملخص الأسبوعي",
                style = HomeSecoundryTextStyle.copy(
                    fontSize = 20.sp,
                    color = PrimaryText
                ),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // عرض الرسم البياني أو التحميل
            when {
                uiState.isLoadingWeeklyChart -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                uiState.weeklyChartError != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = uiState.weeklyChartError ?: "خطأ في تحميل البيانات",
                            color = Color.Red,
                            style = HomeThirdTextStyle
                        )
                    }
                }
                uiState.weeklyChartData.isNotEmpty() -> {
                    WeeklyChart(data = uiState.weeklyChartData)

                    Spacer(modifier = Modifier.height(16.dp))

                    // عرض نطاق التواريخ إذا كان متوفراً
                    uiState.weeklyReport?.let { report ->
                        Text(
                            text = "${formatDate(report.week_start)} – ${formatDate(report.week_end)}",
                            style = ReportsWeekTextStyle.copy(
                                fontSize = 12.sp,
                                color = GrayLight
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // الأزرار
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // زر المزيد
                HomeActionButton(
                    text = "المزيد",
                    iconRes = R.drawable.arrow_down,
                    onClick = onMoreClick,
                    modifier = Modifier.weight(1f),
                    isPrimary = true
                )

                Spacer(modifier = Modifier.width(12.dp))

                // زر تحميل التقرير
                HomeActionButton(
                    text = "تحميل التقرير",
                    iconRes = R.drawable.download_ic,
                    onClick = onDownloadClick,
                    modifier = Modifier.weight(1f),
                    isPrimary = true
                )
            }
        }
    }
}

@Composable
fun HomeActionButton(
    text: String,
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = false
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isPrimary) Color(0xFF01366D)
                else Color.White
            )
            .border(
                1.dp,
                if (isPrimary) Color.Transparent else Color(0xFF01366D),
                RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                style = HomeThirdTextStyle.copy(
                    fontSize = 14.sp,
                    color = if (isPrimary) Color.White else Color(0xFF01366D)
                ),
                maxLines = 1
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = if (isPrimary) Color.White else Color(0xFF01366D)
            )
        }
    }
}

@Composable
fun HomeMainContainer(gameData: GameDisplayData){
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // التصنيف - نستخدم Box مع weight داخل Row
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            ClassificationChip(level = gameData.riskLevel)
        }

        // الأذونات
        Text(
            text = gameData.permissionsText,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
            style = HomeThirdTextStyle,
            maxLines = 1
        )

        // اسم اللعبة
        Text(
            text = gameData.gameName,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
            style = HomeThirdTextStyle,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun ClassificationChip(level: ClassificationLevel) {
    val (text, textColor) = when (level) {
        ClassificationLevel.HIGH -> Pair("خطر عالي", Color.White)
        ClassificationLevel.MEDIUM -> Pair("خطر متوسط", Color.White)
        ClassificationLevel.LOW -> Pair("خطر منخفض", Color.White)
    }

    Box(
        modifier = Modifier
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = HomeThirdTextStyle.copy(
                fontSize = 12.sp
            ),
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun MoreButton(
    isExpanded: Boolean,
    onClick: () -> Unit = {}
){
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(94.dp)
                .height(31.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.more_bg_ic),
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
                    text = if (isExpanded) "عرض أقل" else "المزيد",
                    style = ReportsWeekTextStyle,
                    fontSize = 17.sp,
                    color = PrimaryText
                )

                Spacer(Modifier.width(6.dp))

                Icon(
                    painter = painterResource(id = R.drawable.arrow_down),
                    tint = PrimaryText,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

// دالة مساعدة لتنسيق التاريخ
fun formatDate(dateString: String): String {
    return try {
        val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val outputFormat = java.text.SimpleDateFormat("dd MMMM yyyy", java.util.Locale("ar"))
        val date = inputFormat.parse(dateString)
        outputFormat.format(date ?: java.util.Date())
    } catch (e: Exception) {
        dateString
    }
}

// Data class للبيانات المعروضة
data class GameDisplayData(
    val gameName: String,
    val packageName: String,
    val riskLevel: ClassificationLevel,
    val permissionsText: String,
    val permissions: List<PermissionType>
)

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
fun HomePreview(){
    val navController = rememberNavController()
    HomeScreen(navController = navController)
}