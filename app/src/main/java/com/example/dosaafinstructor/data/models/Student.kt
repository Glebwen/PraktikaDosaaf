package com.example.dosaafinstructor.data.models

import java.util.Date

data class Student(
    val id: Int,
    val fullName: String,
    val birthDate: Date,
    val phone: String,
    val email: String,
    val category: String,
    val progressHours: Int,
    val totalHours: Int,
    val enrollmentDate: Date,
    val instructorId: Int
)