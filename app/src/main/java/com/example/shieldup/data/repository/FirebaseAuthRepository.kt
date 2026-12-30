package com.example.shieldup.data.repository

import android.content.Context
import com.example.shieldup.domain.model.User
import com.example.shieldup.domain.repository.AuthRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(
    private val firebaseAuth: FirebaseAuth,
    private val context: Context
) : AuthRepository {

    override suspend fun loginWithEmail(email: String, password: String): User {
        val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
        val firebaseUser = result.user ?: throw Exception("User not found")
        return User(uid = firebaseUser.uid, email = firebaseUser.email)
    }

    override suspend fun loginWithPhone(phone: String, password: String): User {

        val snapshot = Firebase.firestore
            .collection("users")
            .whereEqualTo("phone", phone)
            .get()
            .await()

        if (snapshot.isEmpty) throw Exception("Phone not registered")

        val email = snapshot.documents[0].getString("email")
            ?: throw Exception("Email not found")

        val result = firebaseAuth
            .signInWithEmailAndPassword(email, password)
            .await()

        val firebaseUser = result.user ?: throw Exception("Login failed")

        return User(firebaseUser.uid, firebaseUser.email)
    }

    override suspend fun signUpWithEmail(email: String, password: String): User {
        val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        val firebaseUser = result.user ?: throw Exception("User not created")

        firebaseUser.sendEmailVerification().await()
        if (!firebaseUser.isEmailVerified) {
            throw Exception("Please verify your email first")
        }
        return User(uid = firebaseUser.uid, email = firebaseUser.email)
    }

    override suspend fun signUpWithEmail(
        email: String,
        password: String,
        phone: String,
        countryCode: String,
        childAge: Int
    ): User {

        val result = firebaseAuth
            .createUserWithEmailAndPassword(email, password)
            .await()

        val firebaseUser = result.user ?: throw Exception("User not created")

        val userData = hashMapOf(
            "uid" to firebaseUser.uid,
            "email" to email,
            "phone" to phone,
            "countryCode" to countryCode,
            "childAge" to childAge,
            "createdAt" to System.currentTimeMillis()
        )

        Firebase.firestore
            .collection("users")
            .document(firebaseUser.uid)
            .set(userData)
            .await()

        firebaseUser.sendEmailVerification().await()
        if (!firebaseUser.isEmailVerified) {
            throw Exception("Please verify your email first")
        }

        return User(
            uid = firebaseUser.uid,
            email = firebaseUser.email
        )
    }

    override suspend fun generateAndSendEmailOtp(email: String) {

        val otp = generateOtp()

        Firebase.firestore.collection("email_otps")
            .document(email)
            .set(
                mapOf(
                    "code" to otp,
                    "expire" to System.currentTimeMillis() + 300000
                )
            ).await()

        sendOtpEmail(email, otp)
    }

    override suspend fun verifyEmailOtp(email: String, otp: String): Boolean {

        val snapshot = Firebase.firestore
            .collection("email_otps")
            .document(email)
            .get()
            .await()

        val code = snapshot.getString("code")
        val expire = snapshot.getLong("expire") ?: 0

        return if (otp == code && System.currentTimeMillis() < expire) {
            // حذف OTP
            Firebase.firestore.collection("email_otps")
                .document(email)
                .delete()
                .await()

            // تحديث حالة OTP في users collection
            FirebaseAuth.getInstance().currentUser?.let {
                Firebase.firestore.collection("users")
                    .document(it.uid)
                    .set(
                        mapOf("otpVerified" to true),
                        SetOptions.merge()
                    )
                    .await()
            }

            true
        } else {
            false
        }
    }
    override suspend fun resetPassword(email: String) {
        FirebaseAuth.getInstance().sendPasswordResetEmail(email)
    }

    override suspend fun getUserProfile(uid: String): User {

        val snapshot = Firebase.firestore
            .collection("users")
            .document(uid)
            .get()
            .await()

        return User(
            uid = uid,
            email = snapshot.getString("email"),
            phone = snapshot.getString("phone"),
            childAge = snapshot.getLong("childAge")?.toInt(),
            countryCode = snapshot.getString("countryCode")
        )
    }

    override suspend fun updateUserProfile(
        uid: String,
        phone: String,
        countryCode: String,
        childAge: Int,
        language: String
    ) {

        Firebase.firestore
            .collection("users")
            .document(uid)
            .update(
                mapOf(
                    "phone" to phone,
                    "countryCode" to countryCode,
                    "childAge" to childAge,
                    "language" to language
                )
            ).await()
    }
    override fun getCurrentUserEmail(): String? {
        return firebaseAuth.currentUser?.email
    }

    override fun getCurrentUserId(): String? {
        return firebaseAuth.currentUser?.uid
    }

    override fun logout() {
        firebaseAuth.signOut()

        // ✅ مسح بيانات OTP من SharedPreferences
        val prefs = context.getSharedPreferences("shield_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("otp_verified", false).apply()
    }
    private fun generateOtp(): String {
        return (1000..9999).random().toString()
    }

}