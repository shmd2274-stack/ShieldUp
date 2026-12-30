package com.example.shieldup.data.repository

import java.util.Properties
import javax.mail.*
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun sendOtpEmail(email: String, otp: String) {
    withContext(Dispatchers.IO) {
        try {
            val props = Properties().apply {
                put("mail.smtp.auth", "true")
                put("mail.smtp.starttls.enable", "true")
                put("mail.smtp.host", "smtp.gmail.com")
                put("mail.smtp.port", "587")
            }

            val session = Session.getInstance(props, object : Authenticator() {
                override fun getPasswordAuthentication(): PasswordAuthentication {
                    return PasswordAuthentication(
                        "shieldup.ksa@gmail.com",   // الإيميل اللي عامل App Password عليه
                        "REMOVED_SECRET"       // الـ App Password
                    )
                }
            })

            val message = MimeMessage(session).apply {
                setFrom(InternetAddress("shieldup.ksa@gmail.com","ShieldUP"))
                setRecipients(Message.RecipientType.TO, InternetAddress.parse(email))
                subject = "رمز التحقق"
                setText("رمز التحقق الخاص بك هو: $otp")
            }

            Transport.send(message)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}