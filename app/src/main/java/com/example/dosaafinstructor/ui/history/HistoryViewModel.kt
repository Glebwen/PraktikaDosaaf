package com.example.dosaafinstructor.ui.history

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.dosaafinstructor.data.models.HistoryItem
import com.example.dosaafinstructor.data.models.HistoryStatus
import com.example.dosaafinstructor.data.models.Student
import java.text.SimpleDateFormat
import java.util.*

class HistoryViewModel : ViewModel() {

    private val _allItems = MutableLiveData<List<HistoryItem>>()
    val allItems: LiveData<List<HistoryItem>> = _allItems

    private val _filteredItems = MutableLiveData<List<HistoryItem>>()
    val filteredItems: LiveData<List<HistoryItem>> = _filteredItems

    private val _students = MutableLiveData<List<Student>>()
    val students: LiveData<List<Student>> = _students

    private var selectedStudentId: Int? = null
    private var selectedDate: String? = null

    init {
        loadMockData()
    }

    private fun loadMockData() {
        // Мок-данные курсантов для фильтрации
        val mockStudents = listOf(
            Student(1, "Иванов Иван Иванович", Date(), "+7 (999) 123-45-67", "ivanov@mail.ru", "B", 12, 56, Date(), 1),
            Student(2, "Петрова Анна Сергеевна", Date(), "+7 (888) 234-56-78", "petrova@mail.ru", "B", 30, 56, Date(), 1),
            Student(3, "Сидоров Алексей Дмитриевич", Date(), "+7 (777) 345-67-89", "sidorov@mail.ru", "C", 8, 60, Date(), 1),
            Student(4, "Козлова Екатерина Павловна", Date(), "+7 (666) 456-78-90", "kozlova@mail.ru", "B", 45, 56, Date(), 1)
        )
        _students.value = mockStudents

        // Создаем историю за последние 2 недели
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        val items = mutableListOf<HistoryItem>()

        // Берем даты за последние 14 дней
        for (i in 0 until 14) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            // Пропускаем выходные (для реалистичности)
            val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
            if (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY) {
                continue
            }

            val dateStr = dateFormat.format(calendar.time)

            // 2 слота в день (утро и день)
            val slots = listOf(
                "09:00" to "11:00",
                "14:00" to "16:00"
            )

            slots.forEachIndexed { index, (start, end) ->
                val studentIndex = (i + index) % mockStudents.size
                val student = mockStudents[studentIndex]

                // Чередуем статусы для разнообразия
                val status = if (i % 3 == 0 && index == 0) {
                    HistoryStatus.NO_SHOW
                } else {
                    HistoryStatus.COMPLETED
                }

                val vehicleName = if (student.category == "C") {
                    "ГАЗ ГАЗель Next"
                } else {
                    if (i % 2 == 0) "Lada Vesta" else "Toyota Camry"
                }

                items.add(
                    HistoryItem(
                        id = i * 10 + index + 1,
                        studentName = student.fullName,
                        studentCategory = student.category,
                        date = dateStr,
                        startTime = start,
                        endTime = end,
                        vehicleName = vehicleName,
                        vehicleCategory = student.category,
                        status = status
                    )
                )
            }
        }

        // Сортируем по дате (сначала новые)
        items.sortByDescending { it.date + it.startTime }
        _allItems.value = items
        _filteredItems.value = items
    }

    fun filterByStudent(studentId: Int?) {
        selectedStudentId = studentId
        applyFilters()
    }

    fun filterByDate(date: String?) {
        selectedDate = date
        applyFilters()
    }

    fun clearFilters() {
        selectedStudentId = null
        selectedDate = null
        _filteredItems.value = _allItems.value
    }

    private fun applyFilters() {
        val all = _allItems.value ?: return
        var filtered = all

        if (selectedStudentId != null) {
            val student = _students.value?.find { it.id == selectedStudentId }
            filtered = filtered.filter { it.studentName == student?.fullName }
        }

        if (selectedDate != null) {
            filtered = filtered.filter { it.date == selectedDate }
        }

        _filteredItems.value = filtered
    }

    fun getAvailableStudents(): List<Student> {
        return _students.value ?: emptyList()
    }
}