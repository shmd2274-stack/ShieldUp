package com.example.shieldup.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.em
import com.example.shieldup.R

val DINNextArabic = FontFamily(
    Font(R.font.dinnextltarabic_regular_3, FontWeight.Normal),
    Font(R.font.dinnextltarabic_mediem_2, FontWeight.Medium),
    Font(R.font.dinnextltarabic_bold_2, FontWeight.Bold),
    Font(R.font.dinnextltarabic_light_2, FontWeight.Light)
)

/* Welcome Screen Style */
val WelcomeTextStyle = TextStyle(
    fontFamily = DINNextArabic,
    fontWeight = FontWeight.Medium,
    fontSize = 32.sp,
    lineHeight = 40.sp,
    letterSpacing = 0.01.em
)
val AppButtonTextStyle = TextStyle(
    fontFamily = DINNextArabic,
    fontWeight = FontWeight.Medium,
    fontSize = 30.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.01.em
)
val AboutUsTextStyle = TextStyle(
    fontFamily = DINNextArabic,
    fontWeight = FontWeight.Medium,
    fontSize = 28.sp,
    lineHeight = 40.sp,
    letterSpacing = 0.01.em
)
val LoginSmallTextStyle = TextStyle(
    fontFamily = DINNextArabic,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
    lineHeight = 18.sp,
    letterSpacing = 0.em
)
val tableHeaderTextStyle = TextStyle(
    fontFamily = DINNextArabic,
    fontWeight = FontWeight.Medium,
    fontSize = 20.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.01.em,
    color = PrimaryText
)
val gameTextStyle = TextStyle(
    fontFamily = DINNextArabic,
    fontWeight = FontWeight.Medium,
    fontSize = 20.sp,
    lineHeight = 15.sp,
    color = TableGamesText
)
val HomeHeaderTextStyle = TextStyle(
    fontFamily = DINNextArabic,
    fontWeight = FontWeight.Medium,
    fontSize = 32.sp,
    lineHeight = 40.sp,
    textAlign = TextAlign.Center,
    color = PrimaryText,
    letterSpacing = 0.01.em
)
val HomeSecoundryTextStyle = TextStyle(
    fontFamily = DINNextArabic,
    fontWeight = FontWeight.Medium,
    fontSize = 16.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.01.em,
    color = Color.White
)
val HomeThirdTextStyle = TextStyle(
    fontFamily = DINNextArabic,
    fontWeight = FontWeight.Normal,
    fontSize = 13.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.01.em,
    color = Color.White
)
val AlertTitleTextStyle = TextStyle(
    fontFamily = DINNextArabic,
    fontWeight = FontWeight.Medium,
    fontSize = 24.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.01.em,
    color = PrimaryText
)
val AlertMessageTextStyle = TextStyle(
    fontFamily = DINNextArabic,
    fontWeight = FontWeight.Normal,
    fontSize = 18.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.01.em,
    color = PrimaryText
)
/* App Typography */
val Typography = Typography(
    headlineLarge = TextStyle(
        fontFamily = DINNextArabic,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp
    ),

    titleLarge = TextStyle(
        fontFamily = DINNextArabic,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp
    ),

    bodyLarge = TextStyle(
        fontFamily = DINNextArabic,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp
    )
)