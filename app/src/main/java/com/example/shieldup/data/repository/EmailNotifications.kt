// data/repository/EmailNotifications.kt
package com.example.shieldup.data.repository

import android.util.Log
import com.example.shieldup.domain.model.ClassificationLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Properties
import javax.mail.*
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

/**
 * إرسال بريد إلكتروني عند حظر تطبيق (خطر عالي)
 */
suspend fun sendBlockingNotificationEmail(
    toEmail: String,
    appName: String
) {
    val subject = "⚠️ تنبيه ShieldUP: تم حظر تطبيق خطير"
    val body = """
        <html>
        <body dir="rtl" style="font-family: Arial, sans-serif; text-align: right;">
            <h2 style="color: #d32f2f;">⚠️ تنبيه أمان من ShieldUP</h2>
            <p>عزيزي ولي الأمر،</p>
            <p>تم اكتشاف أن تطبيق <strong>"$appName"</strong> يشكل خطراً <span style="color: #d32f2f; font-weight: bold;">عالياً جداً</span> على طفلك.</p>
            <p>تم <strong>حظر التطبيق تلقائياً</strong> لحماية طفلك.</p>
            <p>إذا كنت ترغب في السماح بهذا التطبيق، يمكنك فتح تطبيق ShieldUP وإلغاء الحظر من الإعدادات.</p>
            <br>
            <p>مع تحيات فريق ShieldUP 🛡️</p>
            <hr>
            <p style="color: #666; font-size: 12px;">هذه رسالة تلقائية، يرجى عدم الرد عليها.</p>
        </body>
        </html>
    """.trimIndent()

    sendEmail(toEmail, subject, body)
}

/**
 * إرسال بريد إلكتروني عند تغيير مستوى الخطورة
 */
suspend fun sendRiskChangeEmail(
    toEmail: String,
    appName: String,
    oldRisk: String,
    newRisk: ClassificationLevel
) {
    val oldRiskArabic = when (oldRisk) {
        "LOW", "Low Risk" -> "منخفض ✅"
        "MEDIUM", "Medium Risk" -> "متوسط ⚠️"
        "HIGH", "High Risk" -> "مرتفع 🔴"
        else -> oldRisk
    }

    val newRiskArabic = when (newRisk) {
        ClassificationLevel.LOW -> "منخفض ✅"
        ClassificationLevel.MEDIUM -> "متوسط ⚠️"
        ClassificationLevel.HIGH -> "مرتفع 🔴"
    }

    val riskColor = when (newRisk) {
        ClassificationLevel.LOW -> "#4caf50"
        ClassificationLevel.MEDIUM -> "#ff9800"
        ClassificationLevel.HIGH -> "#d32f2f"
    }

    val subject = "🔔 ShieldUP: تغير مستوى خطورة تطبيق $appName"
    val body = """
        <html>
        <body dir="rtl" style="font-family: Arial, sans-serif; text-align: right;">
            <h2 style="color: #01366D;">🔔 تحديث مستوى الأمان</h2>
            <p>عزيزي ولي الأمر،</p>
            <p>تم تحديث تقييم تطبيق <strong>"$appName"</strong>:</p>
            <ul style="list-style: none; padding: 0;">
                <li>📊 المستوى السابق: <strong>$oldRiskArabic</strong></li>
                <li>📊 المستوى الحالي: <strong style="color: $riskColor;">$newRiskArabic</strong></li>
            </ul>
            <p>يرجى فتح تطبيق ShieldUP للمزيد من التفاصيل ومراجعة التطبيقات.</p>
            <br>
            <p>مع تحيات فريق ShieldUP 🛡️</p>
            <hr>
            <p style="color: #666; font-size: 12px;">هذه رسالة تلقائية، يرجى عدم الرد عليها.</p>
        </body>
        </html>
    """.trimIndent()

    sendEmail(toEmail, subject, body)
}

/**
 * إرسال بريد إلكتروني يومي بحالة التطبيق (حتى لو لم يتغير مستوى الخطورة)
 */
suspend fun sendDailyStatusEmail(
    toEmail: String,
    appName: String,
    riskLevel: ClassificationLevel
) {
    val riskArabic = when (riskLevel) {
        ClassificationLevel.LOW -> "منخفض ✅"
        ClassificationLevel.MEDIUM -> "متوسط ⚠️"
        ClassificationLevel.HIGH -> "مرتفع 🔴"
    }

    val riskColor = when (riskLevel) {
        ClassificationLevel.LOW -> "#4caf50"
        ClassificationLevel.MEDIUM -> "#ff9800"
        ClassificationLevel.HIGH -> "#d32f2f"
    }

    val subject = "📊 ShieldUP: التقرير اليومي لتطبيق $appName"
    val body = """
        <html>
        <body dir="rtl" style="font-family: Arial, sans-serif; text-align: right;">
            <h2 style="color: #01366D;">📊 التقرير اليومي من ShieldUP</h2>
            <p>عزيزي ولي الأمر،</p>
            <p>هذا هو التقرير اليومي لحالة تطبيق <strong>"$appName"</strong>:</p>
            <ul style="list-style: none; padding: 0;">
                <li>📊 مستوى الخطورة الحالي: <strong style="color: $riskColor;">$riskArabic</strong></li>
                <li>🛡️ الحالة: ${if (riskLevel == ClassificationLevel.HIGH) "محظور" else "مسموح"}</li>
            </ul>
            <p>لم يتغير مستوى الخطورة خلال الـ 24 ساعة الماضية.</p>
            <p>يرجى فتح تطبيق ShieldUP للمزيد من التفاصيل ومراجعة التطبيقات.</p>
            <br>
            <p>مع تحيات فريق ShieldUP 🛡️</p>
            <hr>
            <p style="color: #666; font-size: 12px;">هذه رسالة تلقائية يومية، يرجى عدم الرد عليها.</p>
        </body>
        </html>
    """.trimIndent()

    sendEmail(toEmail, subject, body)
}

/**
 * الدالة الأساسية لإرسال البريد الإلكتروني
 */
private suspend fun sendEmail(
    toEmail: String,
    subject: String,
    body: String
) {
    withContext(Dispatchers.IO) {
        try {
            Log.d("EmailNotifications", "📧 Sending email to: $toEmail")
            Log.d("EmailNotifications", "📧 Subject: $subject")

            val props = Properties().apply {
                put("mail.smtp.auth", "true")
                put("mail.smtp.starttls.enable", "true")
                put("mail.smtp.host", "smtp.gmail.com")
                put("mail.smtp.port", "587")
            }

            val session = Session.getInstance(props, object : Authenticator() {
                override fun getPasswordAuthentication(): PasswordAuthentication {
                    return PasswordAuthentication(
                        "shieldup.ksa@gmail.com",   // نفس الإيميل المستخدم في OTP
                        "REMOVED_SECRET"    // نفس App Password
                    )
                }
            })

            val message = MimeMessage(session).apply {
                setFrom(InternetAddress("shieldup.ksa@gmail.com","ShieldUP"))
                setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail))
                this.subject = subject
                setContent(body, "text/html; charset=utf-8")
            }

            Transport.send(message)
            Log.d("EmailNotifications", "✅ Email sent successfully to $toEmail")

        } catch (e: Exception) {
            Log.e("EmailNotifications", "❌ Failed to send email: ${e.message}")
            e.printStackTrace()
            throw e
        }
    }
}