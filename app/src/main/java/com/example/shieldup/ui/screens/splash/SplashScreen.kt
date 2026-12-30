package com.example.shieldup.ui.screens.splash

import android.annotation.SuppressLint
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shieldup.R
import com.example.shieldup.ui.theme.AppBackground
import com.example.shieldup.ui.theme.DINNextArabic
import com.example.shieldup.ui.theme.PrimaryText
import kotlinx.coroutines.delay

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun SplashScreen(
    onAnimationComplete: () -> Unit = {}
) {
    var phase by remember { mutableStateOf(AnimationPhase.BG_APPEAR) }

    val layoutDirection = LocalLayoutDirection.current
    val isRtl = layoutDirection == LayoutDirection.Rtl
    val direction = if (isRtl) -1 else 1

    // 🌊 BG Alpha
    val bgAlpha by animateFloatAsState(
        targetValue = when {
            phase >= AnimationPhase.BG_APPEAR && phase < AnimationPhase.BG_FADE_OUT -> 1f
            phase >= AnimationPhase.BG_FADE_OUT -> 0f
            else -> 0f
        },
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "bgAlpha"
    )

    // 🌊 BG Scale - يبدأ صغير ويكبر
    val bgScale by animateFloatAsState(
        targetValue = when {
            phase >= AnimationPhase.BG_APPEAR -> 1f
            else -> 0f
        },
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = 250f
        ),
        label = "bgScale"
    )

    // 🌊 BG Offset Y - يتحرك للأسفل قبل الاختفاء
    val bgOffsetY by animateFloatAsState(
        targetValue = when {
            phase >= AnimationPhase.BG_MOVE_DOWN -> 250f  // ينزل أكثر عند الاختفاء
            phase >= AnimationPhase.BG_APPEAR -> 80f      // 👈 الموضع الأساسي (تحت شوية)
            else -> 0f                                     // يبدأ من المنتصف بالضبط
        },
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "bgOffsetY"
    )

    // 🔵 Logo Alpha
    val logoAlpha by animateFloatAsState(
        targetValue = when {
            phase >= AnimationPhase.LOGO_RISE -> 1f
            else -> 0f
        },
        animationSpec = tween(500, easing = FastOutLinearInEasing),
        label = "logoAlpha"
    )

    // 🔵 Logo Scale (للـ appear فقط)
    val logoScale by animateFloatAsState(
        targetValue = if (phase < AnimationPhase.LOGO_RISE) 0f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 280f),
        label = "logoScale"
    )

    // 🔵 Logo Width - 194dp كبير ثم يصغر لـ 127dp بعد اختفاء الخلفية
    val logoWidth by animateDpAsState(
        targetValue = if (phase >= AnimationPhase.LOGO_SHRINK) 127.dp else 194.dp,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "logoWidth"
    )

    // 🔵 Logo Height - 173dp كبير ثم يصغر لـ 113dp بعد اختفاء الخلفية
    val logoHeight by animateDpAsState(
        targetValue = if (phase >= AnimationPhase.LOGO_SHRINK) 113.dp else 173.dp,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "logoHeight"
    )

    // 🔵 Logo Offset Y - يخرج من قلب الخلفية للأعلى
    val logoOffsetY by animateFloatAsState(
        targetValue = when {
            phase < AnimationPhase.LOGO_RISE -> 0f        // داخل الخلفية
            phase >= AnimationPhase.LOGO_RISE -> -200f    // يرتفع فوقها
            else -> 0f
        },
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "logoOffsetY"
    )

    // 🟢 Title Alpha
    val titleAlpha by animateFloatAsState(
        targetValue = when {
            phase >= AnimationPhase.TITLE_APPEAR -> 1f
            else -> 0f
        },
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "titleAlpha"
    )

    // 🟢 Title Offset X - يدخل من اليمين
    val titleOffsetX by animateFloatAsState(
        targetValue = if (phase >= AnimationPhase.TITLE_APPEAR) 0f else 50f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "titleOffsetX"
    )

    // ⏱️ Timeline - توقيت متداخل لسلاسة أكبر
    LaunchedEffect(Unit) {
        delay(200)
        phase = AnimationPhase.BG_APPEAR
        delay(500)
        phase = AnimationPhase.LOGO_RISE
        delay(700)
        phase = AnimationPhase.LOGO_SHRINK
        phase = AnimationPhase.BG_MOVE_DOWN
        delay(300)
        phase = AnimationPhase.BG_FADE_OUT
        delay(400)
        phase = AnimationPhase.LOGO_MOVE
        delay(500)
        phase = AnimationPhase.TITLE_APPEAR
        delay(900)
        onAnimationComplete()
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(AppBackground),
            contentAlignment = Alignment.Center
        ) {
            // حساب منتصف الشاشة بالـ px
            val density = androidx.compose.ui.platform.LocalDensity.current
            val screenHalfWidth = with(density) { (maxWidth / 2).toPx() }

            // الموضع النهائي لليسار: ربع الشاشة من المنتصف
            val targetLogoX = with(density) { -(maxWidth * 0.28f).toPx() }

            val logoOffsetXPx by animateFloatAsState(
                targetValue = if (phase >= AnimationPhase.LOGO_MOVE) targetLogoX else 0f,
                animationSpec = tween(600, easing = FastOutSlowInEasing),
                label = "logoOffsetXPx"
            )

            // 🌊 الخلفية البيضاوية (البحيرة)
            Image(
                painter = painterResource(id = R.drawable.splash_bg),
                contentDescription = null,
                modifier = Modifier
                    .size(338.dp, 78.dp)
                    .graphicsLayer {
                        alpha = bgAlpha
                        scaleX = bgScale
                        scaleY = bgScale
                        translationY = bgOffsetY
                    }
            )

            // 🔵 اللوجو - في المنتصف تماماً، بعدين يتحرك لليسار
            Image(
                painter = painterResource(id = R.drawable.small_logo),
                contentDescription = null,
                modifier = Modifier
                    .size(logoWidth, logoHeight)
                    .graphicsLayer {
                        alpha = logoAlpha
                        scaleX = logoScale
                        scaleY = logoScale
                        translationY = logoOffsetY
                        translationX = logoOffsetXPx
                    }
            )

            // 🟢 النص - يظهر على يمين اللوجو
            Text(
                text = "Shield up",
                fontSize = 24.sp,
                fontFamily = DINNextArabic,
                fontWeight = FontWeight.Normal,
                color = PrimaryText,
                modifier = Modifier
                    .graphicsLayer {
                        alpha = titleAlpha
                        translationY = logoOffsetY
                        // يبدأ من يمين اللوجو: موضع اللوجو + نص عرضه/2 + مسافة + حركة الدخول
                        val logoHalfWidth = with(density) { (logoWidth).toPx() }
                        translationX = logoOffsetXPx + logoHalfWidth + with(density) { 28.dp.toPx() } + titleOffsetX
                    }
            )
        }
    }
}

enum class AnimationPhase {
    BG_APPEAR,      // 🌊 الخلفية البيضاوية تظهر من العدم
    LOGO_RISE,      // 🔵 اللوجو يرتفع من قلب الخلفية للأعلى
    LOGO_SHRINK,    // 🔵 اللوجو ينكمش
    BG_MOVE_DOWN,   // 🌊 الخلفية تتحرك للأسفل
    BG_FADE_OUT,    // 🌊 الخلفية تختفي
    LOGO_MOVE,      // 🔵 اللوجو يتحرك جانباً
    TITLE_APPEAR    // 🟢 النص يظهر
}