package com.example.dosaafinstructor.ui.schedule

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.dosaafinstructor.data.models.Slot
import com.example.dosaafinstructor.data.models.Student
import com.example.dosaafinstructor.data.models.StudentsResponse
import com.example.dosaafinstructor.data.network.ApiClient
import com.example.dosaafinstructor.utils.TokenManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ScheduleViewModel(private val context: Context) : ViewModel() {

    private val _slots = MutableLiveData<List<Slot>>()
    val slots: LiveData<List<Slot>> = _slots

    private val _students = MutableLiveData<List<Student>>()
    val students: LiveData<List<Student>> = _students

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private var currentInstructorId: Int = 0

    init {
        val tokenManager = TokenManager(context)
        currentInstructorId = tokenManager.getInstructorId()

        // Загружаем студентов из API
        loadStudentsFromApi()
    }

    fun getCurrentInstructorId(): Int {
        return currentInstructorId
    }

    private fun loadStudentsFromApi() {
        val tokenManager = TokenManager(context)
        val token = tokenManager.getToken()

        if (token == null) {
            _errorMessage.value = "Ошибка авторизации. Войдите заново."
            return
        }

        _isLoading.value = true
        _errorMessage.value = null

        ApiClient.apiService.getStudents("Bearer $token")
            .enqueue(object : Callback<StudentsResponse> {
                override fun onResponse(
                    call: Call<StudentsResponse>,
                    response: Response<StudentsResponse>
                ) {
                    _isLoading.value = false

                    if (response.isSuccessful && response.body()?.success == true) {
                        val students = response.body()?.data ?: emptyList()
                        _students.value = students
                    } else {
                        when (response.code()) {
                            401 -> _errorMessage.value = "Сессия истекла. Войдите заново."
                            else -> _errorMessage.value = "Ошибка загрузки студентов: ${response.code()}"
                        }
                    }
                }

                override fun onFailure(call: Call<StudentsResponse>, t: Throwable) {
                    _isLoading.value = false
                    _errorMessage.value = "Нет подключения к серверу: ${t.message}"
                }
            })
    }

    fun setSlots(slots: List<Slot>) {
        _slots.value = slots
    }

    fun updateSlotStatus(slot: Slot, newStatus: String) {
        val currentSlots = _slots.value?.toMutableList() ?: return
        val index = currentSlots.indexOfFirst { it.id == slot.id }
        if (index != -1) {
            val updatedSlot = currentSlots[index].copy(status = newStatus)
            currentSlots[index] = updatedSlot
            _slots.value = currentSlots
        }
    }

    fun assignStudentToSlot(slot: Slot, student: Student) {
        val currentSlots = _slots.value?.toMutableList() ?: return
        val index = currentSlots.indexOfFirst { it.id == slot.id }
        if (index != -1) {
            val updatedSlot = currentSlots[index].copy(
                status = "booked",
                student_id = student.id,
                student_name = student.full_name,
                student_category = student.category
            )
            currentSlots[index] = updatedSlot
            _slots.value = currentSlots
        }
    }

    fun getAvailableStudents(): List<Student> {
        return _students.value ?: emptyList()
    }

    fun refreshStudents() {
        loadStudentsFromApi()
    }
}