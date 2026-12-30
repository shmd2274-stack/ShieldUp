package com.example.shieldup.ui.screens.support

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shieldup.R
import com.example.shieldup.ui.components.MessageBubble
import com.example.shieldup.ui.components.TopBarState
import com.example.shieldup.ui.components.TopBarUiState
import com.example.shieldup.ui.theme.DINNextArabic
import com.example.shieldup.ui.theme.PrimaryText

data class Message(
    val id: Int,
    val text: String,
    val isFromUser: Boolean,
    val time: String,
    val options: List<String> = emptyList()
)

@Composable
fun CustomerSupportScreen() {
    LaunchedEffect(Unit) {
        TopBarState.update(
            TopBarUiState(
                showLogo = true,
                showBack = true
            )
        )
    }

    var messages by remember {
        mutableStateOf(
            listOf(
                Message(
                    id = 1,
                    text = "مرحبًا بك في الدعم الفني لتطبيق ShieldUP \uD83D\uDC4B\n" +
                            "اختر نوع المشكلة: ",
                    isFromUser = false,
                    time = "الآن",
                    options = listOf(
                        "مشكلة في تسجيل الدخول",
                        "التطبيق لا يعمل",
                        "التنبيهات لا تصل",
                        "مشكلة في الحساب"
                    )
                )
            )
        )
    }
    fun onOptionClicked(option: String) {

        val userMsg = Message(
            id = messages.size + 1,
            text = option,
            isFromUser = true,
            time = "الآن"
        )

        val botReply = handleBotReply(option)

        messages = messages + userMsg + botReply
    }

    // State for message input
    var messageText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Text(
            text = stringResource(R.string.customer_support),
            fontFamily = DINNextArabic,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 32.sp,
            lineHeight = 32.sp,
            textAlign = TextAlign.Center,
            color = PrimaryText,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(50.dp))
        //MainMessageBox()
        // Chat messages area
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            reverseLayout = false,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { message ->

                val isLastMessage = message == messages.last()

                MessageBubble(message = message)

                if (!message.isFromUser && message.options.isNotEmpty() && isLastMessage) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        message.options.forEach { option ->
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFEAF2FF), RoundedCornerShape(20.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .clickable {
                                        onOptionClicked(option)
                                    }
                            ) {
                                Text(text = option)
                            }
                        }
                    }
                }
            }
        }

    }
}

fun handleBotReply(userMessage: String): Message {
    return when (userMessage) {
        "مشكلة في تسجيل الدخول" -> Message(
            id = 0,
            text = "ما المشكلة؟",
            isFromUser = false,
            time = "الآن",
            options = listOf(
                "نسيت كلمة المرور",
                "لا يصلني رمز التحقق",
                "لا أستطيع تسجيل الدخول"
            )
        )

        "التطبيق لا يعمل" -> Message(
            id = 0,
            text = "ما المشكلة التي تواجهها؟",
            isFromUser = false,
            time = "الآن",
            options = listOf(
                "التطبيق يعلق",
                "التطبيق يغلق فجأة",
                "التطبيق لا يفتح"
            )
        )

        "التطبيق يعلق" -> Message(
            id = 0,
            text = "جرّب:\n1️⃣ تحديث التطبيق\n2️⃣ إعادة التشغيل",
            isFromUser = false,
            time = "الآن",
            options = listOf("نعم", "لا")
        )

        "التنبيهات لا تصل" -> Message(
            id = 0,
            text = "ما المشكلة؟",
            isFromUser = false,
            time = "الآن",
            options = listOf(
                "لا تصلني أي تنبيهات",
                "تصل متأخرة",
                "لا تظهر في التطبيق"
            )
        )

        "مشكلة في الحساب" -> Message(
            id = 0,
            text = "اختر:",
            isFromUser = false,
            time = "الآن",
            options = listOf(
                "تغيير كلمة المرور",
                "تغيير البريد الإلكتروني",
                "حذف الحساب"
            )
        )
        "نسيت كلمة المرور" -> Message(
            id = 0,
            text = "لا تقلق، يمكنك إعادة تعيين كلمة المرور بسهولة.\n\n" +
                    "1️⃣ اضغط 'نسيت كلمة المرور'\n" +
                    "2️⃣ أدخل بريدك الإلكتروني\n" +
                    "3️⃣ سيتم إرسال رابط إعادة التعيين",
            isFromUser = false,
            time = "الآن",
            options = listOf("نعم", "لا")
        )
        "لا يصلني رمز التحقق" -> Message(
            id = 0,
            text = "جرّب:\n" +
                    "• تأكد من البريد\n" +
                    "• افحص Spam\n" +
                    "• أعد إرسال الرمز",
            isFromUser = false,
            time = "الآن",
            options = listOf("نعم", "لا")
        )
        "لا أستطيع تسجيل الدخول" -> Message(
            id = 0,
            text = "قد يكون السبب:\n" +
                    "• بيانات غير صحيحة\n" +
                    "• الحساب غير مفعل\n" +
                    "• مشكلة إنترنت",
            isFromUser = false,
            time = "الآن",
            options = listOf("نعم", "لا")
        )

        "لا" -> Message(
            id = 0,
            text = "سيتم تحويلك إلى الدعم الفني 👨‍💻",
            isFromUser = false,
            time = "الآن",
            options = listOf("رجوع للقائمة الرئيسية")
        )

        "لا, شكراً" -> Message(
            id = 0,
            text = "اتمني لك يوم سعيد!",
            isFromUser = false,
            time = "الآن",
            options = listOf("رجوع للقائمة الرئيسية")
        )

        "نعم" -> Message(
            id = 0,
            text = "سعيد إن المشكلة اتحلت ❤️\nهل تحتاج مساعدة أخرى؟",
            isFromUser = false,
            time = "الآن",
            options = listOf("رجوع للقائمة الرئيسية", "لا, شكراً")
        )
        "رجوع للقائمة الرئيسية" -> Message(
            id = 0,
            text = "اختر المشكلة:",
            isFromUser = false,
            time = "الآن",
            options = listOf(
                "مشكلة في تسجيل الدخول",
                "التطبيق لا يعمل",
                "التنبيهات لا تصل",
                "مشكلة في الحساب"
            )
        )

        else -> Message(
            id = 0,
            text = "يرجى اختيار خيار من القائمة",
            isFromUser = false,
            time = "الآن",
            options = listOf("رجوع للقائمة الرئيسية")
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CustomerSupportPreview(){
    CustomerSupportScreen()
}
@Composable
fun MainMessageBox() {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 8.dp, bottom = 24.dp)
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = Color(0x21000000),
                spotColor = Color(0x21000000)
            )
            .background(Color.White, RoundedCornerShape(16.dp))
            .border(
                width = 0.7.dp,
                color = Color(0xFFDDDDDD),
                shape = RoundedCornerShape(16.dp)
            )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {

            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF01366D),
                                Color(0x8001366D)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_out),
                        contentDescription = null,
                        tint = PrimaryText,
                        modifier = Modifier.size(16.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "ShieldUP",
                        fontFamily = DINNextArabic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = PrimaryText
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "مرحبًا بك في الدعم الفني لتطبيق ShieldUP \uD83D\uDC4B\n" +
                            "كيف يمكنني مساعدتك اليوم؟ ",
                    fontFamily = DINNextArabic,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = Color.Black.copy(alpha = 0.8f)
                )
            }
        }

    }
}
