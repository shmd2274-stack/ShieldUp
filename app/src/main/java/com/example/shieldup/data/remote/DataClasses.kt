package com.example.shieldup.data.remote

// Data classes
data class Event(
    val cam_count: Float,
    val cam_duration: Float,
    val cam_bg_ratio: Float,
    val loc_freq: Float,
    val loc_bg_ratio: Float,
    val mic_duration: Float,
    val mic_bg_flag: Int,
    val data_upload: Float,
    val data_download: Float,
    val bg_data: Float,
    val reserved: Float = 0f
)

data class SessionRequest(
    val session_id: String,
    val events: List<Event>
)

data class PredictionResponse(
    val session_id: String,
    val prediction: Int,
    val label: String,
    val confidence: Float,
    val probabilities: Probabilities
)

data class Probabilities(
    val safe: Float,
    val suspicious: Float,
    val dangerous: Float
)