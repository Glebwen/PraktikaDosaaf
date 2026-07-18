package com.example.dosaafinstructor.data.models

import java.util.Date

data class HistoryItem(
    val id: Int,
    val studentName: String,
    val studentCategory: String,
    val date: String,
    val startTime: String,
    val endTime: String,
    val vehicleName: String,
    val vehicleCategory: String,
    val status: HistoryStatus,
    val durationHours: Float = 2.0f
)

enum class HistoryStatus {
    COMPLETED,
    NO_SHOW
}