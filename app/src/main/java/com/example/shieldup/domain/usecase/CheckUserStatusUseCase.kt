package com.example.shieldup.domain.usecase

import com.google.firebase.auth.FirebaseAuth
import javax.inject.Inject

class CheckUserStatusUseCase @Inject constructor() {
    operator fun invoke(): Boolean {
        return FirebaseAuth.getInstance().currentUser != null
    }
}