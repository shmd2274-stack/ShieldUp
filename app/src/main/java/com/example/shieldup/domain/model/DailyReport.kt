package com.example.shieldup.domain.model

data class DailyReport(
    val dayTitle: String,
    val mostActive: String,
    val leastActive: String,
    val note: String
)