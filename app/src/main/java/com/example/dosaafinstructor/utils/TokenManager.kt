package com.example.dosaafinstructor.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.dosaafinstructor.data.models.InstructorData

class TokenManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        prefs.edit().putString("auth_token", token).apply()
    }

    fun getToken(): String? {
        return prefs.getString("auth_token", null)
    }

    fun saveInstructor(instructor: InstructorData) {
        prefs.edit()
            .putInt("instructor_id", instructor.id)
            .putString("instructor_name", instructor.full_name)
            .putString("instructor_email", instructor.email)
            .apply()
    }

    fun getInstructorId(): Int {
        return prefs.getInt("instructor_id", 0)
    }

    fun getInstructorName(): String? {
        return prefs.getString("instructor_name", null)
    }

    fun getInstructorEmail(): String? {
        return prefs.getString("instructor_email", null)
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    fun isLoggedIn(): Boolean {
        return getToken() != null
    }
}