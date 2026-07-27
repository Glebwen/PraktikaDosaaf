package com.example.dosaafinstructor.data.models

data class HistoryItem(
    val id: Int,
    val slot_id: Int,
    val student_id: Int?,
    val instructor_id: Int,
    val vehicle_id: Int,
    val slot_date: String,
    val start_time: String,
    val end_time: String,
    val old_status: String,
    val new_status: String,
    val action_by: String,
    val created_at: String,
    val student_name: String?,
    val student_category: String?,
    val brand: String,
    val model: String,
    val vehicle_category: String,
    val change_text: String?  // Человекочитаемое описание изменения
)

data class HistoryResponse(
    val success: Boolean,
    val data: List<HistoryItem>
)