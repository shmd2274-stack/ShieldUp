package com.example.shieldup.ui.components

import android.content.Context
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shieldup.R
import com.example.shieldup.domain.model.ClassificationLevel
import com.example.shieldup.domain.model.Game
import com.example.shieldup.ui.theme.DINNextArabic
import com.example.shieldup.ui.theme.GrayDark
import com.example.shieldup.ui.theme.GrayLight
import com.example.shieldup.ui.theme.PrimaryText
import androidx.core.graphics.createBitmap
import com.example.shieldup.service.AppBlockerService

@Composable
fun GameContainer(
    game: Game,
    onToggleEnabled: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(24.dp)
            )
            .background(
                color = Color.White,
                shape = RoundedCornerShape(24.dp)
            )
            .border(
                width = 1.dp,
                color = Color(0x8A01366D),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(16.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            // صورة اللعبة

            val iconDrawable = remember(game.packageName) {
                getAppIcon(context, game.packageName)
            }

            val bitmap = remember(iconDrawable) {
                iconDrawable?.let { drawableToBitmap(it) }
            }

            if (bitmap != null) {
                Image(
                    painter = BitmapPainter(bitmap.asImageBitmap()),
                    contentDescription = game.name,
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(24.dp))
                )
            } else {
                Image(
                    painter = painterResource(game.image),
                    contentDescription = game.name,
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(24.dp))
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {

                // اسم اللعبة
                Text(
                    text = game.name,
                    fontFamily = DINNextArabic,
                    fontWeight = FontWeight.Medium,
                    color = PrimaryText,
                    lineHeight = 15.sp,
                    fontSize = 20.sp
                )

                Spacer(modifier = Modifier.height(5.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // ⭐ قسم القفل - فقط استدعاء الـ callback
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable {
                            // فقط استدعاء الـ callback - ViewModel هو المسؤول عن حفظ الحالة
                            onToggleEnabled?.invoke()
                        }
                    ) {
                        Text(
                            text = if (game.enabled) "غير مقفل" else "مقفل",
                            fontFamily = DINNextArabic,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 15.sp,
                            color = GrayLight
                        )
                        Icon(
                            painter = painterResource(
                                if (game.enabled) R.drawable.ic_unlock else R.drawable.ic_lock
                            ),
                            contentDescription = null,
                            tint = Color.Unspecified
                        )
                    }


                    // منخفض
                    LevelItem(ClassificationLevel.LOW, game.level)

                    // متوسط
                    LevelItem(ClassificationLevel.MEDIUM, game.level)

                    // عالي
                    LevelItem(ClassificationLevel.HIGH, game.level)

                }
            }
        }
    }
}
fun getAppIcon(context: Context, packageName: String): Drawable? {
    return try {
        context.packageManager.getApplicationIcon(packageName)
    } catch (e: Exception) {
        null
    }
}
fun drawableToBitmap(drawable: Drawable): android.graphics.Bitmap {
    if (drawable is BitmapDrawable) {
        return drawable.bitmap
    }

    val bitmap = createBitmap(drawable.intrinsicWidth.takeIf { it > 0 } ?: 100,
        drawable.intrinsicHeight.takeIf { it > 0 } ?: 100)

    val canvas = android.graphics.Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)

    return bitmap
}
@Composable
fun LevelItem(level: ClassificationLevel, selectedLevel: ClassificationLevel ) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val label = if (level == ClassificationLevel.LOW) "منخفض"
        else if(level==ClassificationLevel.MEDIUM) "متوسط"
        else "عالي"
        Text(
            text = label,
            fontFamily = DINNextArabic,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 15.sp,
            color = if(level==selectedLevel) GrayDark else GrayLight
        )

        Spacer(modifier = Modifier.height(4.dp))
        var imageResource : Int
        if (selectedLevel == ClassificationLevel.LOW && selectedLevel == level)
            imageResource = R.drawable.ic_low_level_square
        else if (selectedLevel == ClassificationLevel.MEDIUM && selectedLevel == level)
            imageResource = R.drawable.ic_mediem_level_square
        else if (selectedLevel == ClassificationLevel.HIGH && selectedLevel == level)
            imageResource = R.drawable.ic_high_level_square
        else
            imageResource = R.drawable.ic_level_square
        Icon(
            painter = painterResource(imageResource),
            contentDescription = label,
            modifier = Modifier.size(20.dp),
            tint = Color.Unspecified
        )
    }
}

@Composable
@Preview
fun GameContainerPreview(){
    GameContainer(Game(R.drawable.game_image,"Talking Angela 2",true , ClassificationLevel.HIGH))
}