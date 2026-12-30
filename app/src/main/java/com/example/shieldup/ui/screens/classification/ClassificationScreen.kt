package com.example.shieldup.ui.screens.classification

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.shieldup.R
import com.example.shieldup.domain.model.Game
import com.example.shieldup.service.AppBlockerService
import com.example.shieldup.ui.components.AccessibilityPermissionDialog
import com.example.shieldup.ui.components.GameContainer
import com.example.shieldup.ui.components.TopBarState
import com.example.shieldup.ui.components.TopBarUiState
import com.example.shieldup.ui.theme.DINNextArabic
import com.example.shieldup.ui.theme.PrimaryText

@Composable
fun ClassificationScreen(
    viewModel: GameAnalysisViewModel = hiltViewModel()
){
    val context = LocalContext.current
    var showAccessibilityDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        TopBarState.update(
            TopBarUiState(
                showLogo = true
            )
        )

        // التحقق من تفعيل خدمة Accessibility
        val isEnabled = AppBlockerService.isAccessibilityServiceEnabled(context)
        Log.d("ClassificationScreen", "Accessibility service enabled: $isEnabled")

        if (!isEnabled) {
            showAccessibilityDialog = true
        }

        viewModel.analyzeAllGames()
    }
    val analysisResults by viewModel.analysisResults.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()
    val blockedApps by viewModel.blockedApps.collectAsState()

    // ⭐ استخدام remember مع مفتاح blockedApps لضمان إعادة الحساب عند تغيير القفل
    val gamesWithResults = analysisResults.map { result ->
        val isBlocked = blockedApps.contains(result.game.packageName) || result.isBlocked

        Game(
            name = result.game.name,
            enabled = !isBlocked,
            level = result.riskLevel,
            isInstalled = true,
            packageName = result.game.packageName
        )
    }

    if (showAccessibilityDialog) {
        AccessibilityPermissionDialog(
            onDismiss = {
                showAccessibilityDialog = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(PaddingValues(start = 4.dp, end = 4.dp, top = 0.dp, bottom = 150.dp))
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = stringResource(R.string.classification),
            fontFamily = DINNextArabic,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 32.sp,
            lineHeight = 32.sp,
            textAlign = TextAlign.Center,
            color = PrimaryText,
            letterSpacing = 0.01.em,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(40.dp))
        if (isAnalyzing && gamesWithResults.isEmpty()) {
            // عرض مؤشر تحميل
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "جاري تحليل الألعاب...")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                reverseLayout = false,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                items(
                    items = gamesWithResults,
                    key = { game -> "${game.packageName}_${game.enabled}" } // ⭐ المفتاح يتغير مع تغير enabled
                ) { game ->
                    GameContainer(
                        game = game,
                        onToggleEnabled = {
                            // تحديث ViewModel
                            viewModel.toggleAppBlock(game.packageName)

                            val currentlyBlocked = blockedApps.contains(game.packageName)
                            val newState = !currentlyBlocked

                            val message = if (newState) {
                                "تم قفل ${game.name}"
                            } else {
                                "تم فتح ${game.name}"
                            }
                            Log.d("UI_TEST", "Game: ${game.name}, enabled: ${game.enabled}")
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }

    }
}



@Composable
@Preview(showBackground = true)
fun ClassificationScreenPreview() {
    ClassificationScreen()
}
