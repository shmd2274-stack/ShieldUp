package com.example.shieldup.domain.model

data class User(
    val uid: String,
    val email: String? = null,
    val phone: String? = null,
    val childAge: Int? = null,
    val countryCode: String? = null,
)