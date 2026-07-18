package com.example.dosaafinstructor.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.dosaafinstructor.R
import com.example.dosaafinstructor.data.models.Slot
import com.example.dosaafinstructor.data.models.SlotStatus
import com.example.dosaafinstructor.data.models.Student
import com.example.dosaafinstructor.data.models.Vehicle
import java.text.SimpleDateFormat
import java.util.*

class HomeViewModel : ViewModel() {

    private val _todaySlots = MutableLiveData<List<Slot>>()
    val todaySlots: LiveData<List<Slot>> = _todaySlots

    private val _studentsCount = MutableLiveData<Int>()
    val studentsCount: LiveData<Int> = _studentsCount

    private val _vehiclesCount = MutableLiveData<Int>()
    val vehiclesCount: LiveData<Int> = _vehiclesCount

    private val _nextLesson = MutableLiveData<Slot?>()
    val nextLesson: LiveData<Slot?> = _nextLesson

    private val _instructorName = MutableLiveData<String>()
    val instructorName: LiveData<String> = _instructorName

    init {
        loadMockData()
        loadTodaySchedule()
    }

    private fun loadMockData() {
        // Имя инструктора (в реальном приложении берется из профиля)
        _instructorName.value = "Иванов Иван Петрович"

        // Количество курсантов (из мок-данных)
        _studentsCount.value = 5

        // Количество автомобилей (из мок-данных)
        _vehiclesCount.value = 3
    }

    private fun loadTodaySchedule() {
        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        val today = Date()
        val dateStr = dateFormat.format(today)

        // Определяем день недели
        val calendar = Calendar.getInstance()
        calendar.time = today
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)

        // Мок-данные автомобилей
        val vehicles = listOf(
            Vehicle(1, "Lada", "Vesta", "B", "МКПП", "А123ВС 77", R.drawable.ic_car_sedan),
            Vehicle(2, "Toyota", "Camry", "B", "АКПП", "Х987ОК 99", R.drawable.ic_car_sedan),
            Vehicle(3, "ГАЗ", "ГАЗель Next", "C", "МКПП", "М456УН 50", R.drawable.ic_car_truck)
        )

        val selectedVehicle = when (dayOfWeek) {
            Calendar.MONDAY -> vehicles[0]
            Calendar.TUESDAY -> vehicles[1]
            Calendar.WEDNESDAY -> vehicles[0]
            Calendar.THURSDAY -> vehicles[1]
            Calendar.FRIDAY -> vehicles[2]
            else -> vehicles[0]
        }

        // Мок-данные курсантов
        val students = listOf(
            "Иванов Иван Иванович",
            "Петрова Анна Сергеевна",
            "Сидоров Алексей Дмитриевич",
            "Козлова Екатерина Павловна"
        )

        // Создаем слоты на сегодня с разными статусами для демонстрации
        val timeSlots = listOf(
            "09:00" to "11:00",
            "11:00" to "13:00",
            "14:00" to "16:00",
            "16:00" to "18:00"
        )

        val mockSlots = timeSlots.mapIndexed { index, (start, end) ->
            val status = when (index) {
                0 -> SlotStatus.BOOKED
                1 -> SlotStatus.COMPLETED
                2 -> SlotStatus.NO_SHOW_UNRESOLVED
                3 -> SlotStatus.FREE
                else -> SlotStatus.FREE
            }

            val studentName = if (status == SlotStatus.FREE || status == SlotStatus.CANCELLED) {
                null
            } else {
                students[index % students.size]
            }

            Slot(
                id = index + 1,
                date = dateStr,
                startTime = start,
                endTime = end,
                vehicleId = selectedVehicle.id,
                vehicleName = "${selectedVehicle.brand} ${selectedVehicle.model}",
                studentId = if (studentName != null) index + 1 else null,
                studentName = studentName,
                status = status
            )
        }

        _todaySlots.value = mockSlots

        // Находим ближайшее занятие (первое забронированное или со статусом, требующим внимания)
        val next = mockSlots.find {
            it.status == SlotStatus.BOOKED ||
                    it.status == SlotStatus.NO_SHOW_UNRESOLVED
        }
        _nextLesson.value = next
    }

    fun refreshData() {
        loadTodaySchedule()
    }
}