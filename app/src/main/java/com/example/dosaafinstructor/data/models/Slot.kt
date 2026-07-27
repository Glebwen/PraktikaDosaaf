package com.example.dosaafinstructor.data.models

data class Slot(
    val id: Int,
    val instructor_id: Int,
    val vehicle_id: Int,
    val slot_date: String,
    val start_time: String,
    val end_time: String,
    val student_id: Int?,
    val status: String,
    val student_name: String?,
    val vehicle_category: String?,
    val student_category: String?,
    val brand: String,
    val model: String
) {
    fun getStatusEnum(): SlotStatus {
        return when (status) {
            "free" -> SlotStatus.FREE
            "booked" -> SlotStatus.BOOKED
            "completed" -> SlotStatus.COMPLETED
            "cancelled" -> SlotStatus.CANCELLED
            "no_show_unresolved" -> SlotStatus.NO_SHOW_UNRESOLVED
            "no_show_resolved" -> SlotStatus.NO_SHOW_RESOLVED
            else -> SlotStatus.FREE
        }
    }
}

enum class SlotStatus {
    FREE,
    BOOKED,
    COMPLETED,
    CANCELLED,
    NO_SHOW_UNRESOLVED,
    NO_SHOW_RESOLVED
}