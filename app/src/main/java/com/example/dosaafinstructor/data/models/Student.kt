package com.example.dosaafinstructor.data.models

data class Student(
    val id: Int,
    val full_name: String,
    val email: String,
    val phone: String,
    val birth_date: String?,
    val category: String,
    val instructor_id: Int,
    val progress_hours: Int,
    val total_hours: Int,
    val enrollment_date: String?
)