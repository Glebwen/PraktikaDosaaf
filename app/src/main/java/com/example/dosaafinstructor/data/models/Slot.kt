package com.example.dosaafinstructor.data.models

enum class SlotStatus {
    FREE,
    BOOKED,
    COMPLETED,
    CANCELLED,
    NO_SHOW_UNRESOLVED,
    NO_SHOW_RESOLVED
}

data class Slot(
    val id: Int,
    val date: String,
    val startTime: String,
    val endTime: String,
    val vehicleId: Int,
    val vehicleName: String,
    val studentId: Int?,
    val studentName: String?,
    val status: SlotStatus
)