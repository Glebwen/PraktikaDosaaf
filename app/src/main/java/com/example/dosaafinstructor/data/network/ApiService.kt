package com.example.dosaafinstructor.data.network

import com.example.dosaafinstructor.data.models.*
import retrofit2.Call
import retrofit2.http.*

interface ApiService {
    // 🔓 Авторизация
    @POST("auth.php")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    // 🔥 ТЕСТ: список инструкторов
    @GET("test_instructors.php")
    fun getInstructors(): Call<InstructorsListResponse>

    // 🔒 Защищенные методы
    @GET("slots.php")
    fun getSlots(
        @Header("Authorization") token: String,
        @Query("date") date: String? = null
    ): Call<SlotsResponse>

    @GET("students.php")
    fun getStudents(
        @Header("Authorization") token: String
    ): Call<StudentsResponse>

    @GET("vehicles.php")
    fun getVehicles(
        @Header("Authorization") token: String
    ): Call<VehiclesResponse>

    @PUT("update_slot_status.php")
    fun updateSlotStatus(
        @Header("Authorization") token: String,
        @Body request: UpdateSlotRequest
    ): Call<BaseResponse>

    @GET("history.php")
    fun getHistory(
        @Header("Authorization") token: String,
        @Query("student_id") studentId: Int? = null,
        @Query("date") date: String? = null
    ): Call<HistoryResponse>

    @GET("next_lesson.php")
    fun getNextLesson(
        @Header("Authorization") token: String
    ): Call<SlotResponse>
}