package com.example.dosaafinstructor.ui.students

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.dosaafinstructor.data.models.Student
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StudentsViewModel : ViewModel() {

    private val _students = MutableLiveData<List<Student>>()
    val students: LiveData<List<Student>> = _students

    init {
        loadMockData()
    }

    private fun loadMockData() {
        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

        val mockList = listOf(
            Student(
                id = 1,
                fullName = "Иванов Иван Иванович",
                birthDate = dateFormat.parse("15.03.1995") ?: Date(),
                phone = "+7 (999) 123-45-67",
                email = "ivanov@mail.ru",
                category = "B",
                progressHours = 12,
                totalHours = 56,
                enrollmentDate = dateFormat.parse("01.09.2025") ?: Date(),
                instructorId = 1
            ),
            Student(
                id = 2,
                fullName = "Петрова Анна Сергеевна",
                birthDate = dateFormat.parse("22.07.1998") ?: Date(),
                phone = "+7 (888) 234-56-78",
                email = "petrova@mail.ru",
                category = "B",
                progressHours = 30,
                totalHours = 56,
                enrollmentDate = dateFormat.parse("15.08.2025") ?: Date(),
                instructorId = 1
            ),
            Student(
                id = 3,
                fullName = "Сидоров Алексей Дмитриевич",
                birthDate = dateFormat.parse("10.11.1993") ?: Date(),
                phone = "+7 (777) 345-67-89",
                email = "sidorov@mail.ru",
                category = "C",
                progressHours = 8,
                totalHours = 60,
                enrollmentDate = dateFormat.parse("20.09.2025") ?: Date(),
                instructorId = 1
            ),
            Student(
                id = 4,
                fullName = "Козлова Екатерина Павловна",
                birthDate = dateFormat.parse("05.05.2000") ?: Date(),
                phone = "+7 (666) 456-78-90",
                email = "kozlova@mail.ru",
                category = "B",
                progressHours = 45,
                totalHours = 56,
                enrollmentDate = dateFormat.parse("10.07.2025") ?: Date(),
                instructorId = 1
            )
        )
        _students.value = mockList
    }
}