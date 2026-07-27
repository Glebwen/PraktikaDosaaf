package com.example.dosaafinstructor.data.models

data class UpdateSlotRequest(
    val slot_id: Int,
    val status: String,
    val student_id: Int? = null
)

data class BaseResponse(
    val success: Boolean,
    val message: String
)