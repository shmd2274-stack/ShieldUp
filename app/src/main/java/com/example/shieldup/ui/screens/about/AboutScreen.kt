package com.example.shieldup.ui.screens.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.shieldup.R
import com.example.shieldup.ui.components.TopBarState
import com.example.shieldup.ui.components.TopBarUiState
import com.example.shieldup.ui.theme.DINNextArabic
import com.example.shieldup.ui.theme.PrimaryText

@Composable
fun AboutScreen(onBack: () -> Unit) {
    LaunchedEffect(Unit) {
        TopBarState.update(
            TopBarUiState(
                showBack = true
            )
        )
    }
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = stringResource(id =R.string.about_us),
            style = MaterialTheme.typography.headlineLarge,
            color = PrimaryText
        )

        Spacer(modifier = Modifier.height(10.dp))

        Image(
            painter = painterResource(id = R.drawable.logo1_edit),
            contentDescription = "App Logo",
            modifier = Modifier.size(height = 202.dp, width = 218.dp),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "تطبيق ShieldUp هو نظام ذكي يجمع بين الأمن السيبراني والذكاء الاصطناعي لحماية الأطفال أثناء استخدامهم للألعاب الإلكترونية .\n\nيُعزز الأمان الرقمي داخل الأسرة عبر تقنيات متقدمة تكشف المخاطر وتُصدر تنبيهات فورية، ليمنح الوالدين متابعة آمنة واطمئنانًا دائمًا.",
            fontFamily = DINNextArabic,
            fontSize = 20.sp,
            lineHeight = 40.sp,
            letterSpacing = 0.01.em,
            textAlign = TextAlign.Center,
            color = PrimaryText
        )

    }
}
@Preview(showBackground = true)
@Composable
fun AboutScreenPreview(){
    AboutScreen {}
}