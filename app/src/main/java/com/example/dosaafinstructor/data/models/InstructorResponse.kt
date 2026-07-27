package com.example.dosaafinstructor.data.models

data class InstructorResponse(
    val success: Boolean,
    val data: InstructorProfile?
)

data class InstructorProfile(
    val id: Int,
    val full_name: String,
    val email: String,
    val phone: String? = null,
    val experience_years: Int? = null,
    val students_count: Int? = null,
    val vehicles_count: Int? = null,
    val booked_slots: Int? = null
)
data class InstructorsListResponse(
    val success: Boolean,
    val data: List<InstructorProfile>
)