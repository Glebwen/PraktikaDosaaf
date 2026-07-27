package com.example.dosaafinstructor.data.models

data class LoginResponse(
    val success: Boolean,
    val data: LoginData?,
    val message: String?
)

data class LoginData(
    val token: String,
    val instructor: InstructorProfile
)