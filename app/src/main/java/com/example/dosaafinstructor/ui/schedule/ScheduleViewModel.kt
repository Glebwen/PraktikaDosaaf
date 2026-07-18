package com.example.dosaafinstructor.ui.schedule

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

class ScheduleViewModel : ViewModel() {

    private val _slots = MutableLiveData<List<Slot>>()
    val slots: LiveData<List<Slot>> = _slots

    private val _students = MutableLiveData<List<Student>>()
    val students: LiveData<List<Student>> = _students

    private val _vehicles = MutableLiveData<List<Vehicle>>()
    val vehicles: LiveData<List<Vehicle>> = _vehicles

    init {
        loadMockData()
        loadSlotsForDate(Date())
    }

    private fun loadMockData() {
        // Мок-данные автомобилей с категориями
        val mockVehicles = listOf(
            Vehicle(1, "Lada", "Vesta", "B", "МКПП", "А123ВС 77", R.drawable.ic_car_sedan),
            Vehicle(2, "Toyota", "Camry", "B", "АКПП", "Х987ОК 99", R.drawable.ic_car_sedan),
            Vehicle(3, "ГАЗ", "ГАЗель Next", "C", "МКПП", "М456УН 50", R.drawable.ic_car_truck)
        )
        _vehicles.value = mockVehicles

        // Мок-данные курсантов с категориями
        val mockStudents = listOf(
            Student(1, "Иванов Иван Иванович", Date(), "+7 (999) 123-45-67", "ivanov@mail.ru", "B", 12, 56, Date(), 1),
            Student(2, "Петрова Анна Сергеевна", Date(), "+7 (888) 234-56-78", "petrova@mail.ru", "B", 30, 56, Date(), 1),
            Student(3, "Сидоров Алексей Дмитриевич", Date(), "+7 (777) 345-67-89", "sidorov@mail.ru", "C", 8, 60, Date(), 1),
            Student(4, "Козлова Екатерина Павловна", Date(), "+7 (666) 456-78-90", "kozlova@mail.ru", "B", 45, 56, Date(), 1),
            // Добавим курсанта с категорией C для теста
            Student(5, "Михайлов Петр Сергеевич", Date(), "+7 (555) 567-89-01", "mikhailov@mail.ru", "C", 15, 60, Date(), 1)
        )
        _students.value = mockStudents
    }

    fun loadSlotsForDate(date: Date) {
        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        val dateStr = dateFormat.format(date)

        val calendar = Calendar.getInstance()
        calendar.time = date
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)

        val vehicles = _vehicles.value ?: return
        val selectedVehicle = when (dayOfWeek) {
            Calendar.MONDAY -> vehicles[0]  // Lada Vesta (B)
            Calendar.TUESDAY -> vehicles[1] // Toyota Camry (B)
            Calendar.WEDNESDAY -> vehicles[0] // Lada Vesta (B)
            Calendar.THURSDAY -> vehicles[1] // Toyota Camry (B)
            Calendar.FRIDAY -> vehicles[2] // ГАЗель (C)
            else -> vehicles[0]
        }

        val timeSlots = listOf(
            "09:00" to "11:00",
            "11:00" to "13:00",
            "14:00" to "16:00",
            "16:00" to "18:00"
        )

        val mockSlots = timeSlots.mapIndexed { index, (start, end) ->
            Slot(
                id = index + 1,
                date = dateStr,
                startTime = start,
                endTime = end,
                vehicleId = selectedVehicle.id,
                vehicleName = "${selectedVehicle.brand} ${selectedVehicle.model}",
                studentId = null,
                studentName = null,
                status = SlotStatus.FREE
            )
        }

        _slots.value = mockSlots
    }

    fun updateSlotStatus(slot: Slot, newStatus: SlotStatus) {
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
            // Проверяем соответствие категорий
            val vehicle = _vehicles.value?.find { it.id == slot.vehicleId }
            if (vehicle?.category != student.category) {
                return // Не даем записать, если категории не совпадают
            }

            val updatedSlot = currentSlots[index].copy(
                status = SlotStatus.BOOKED,
                studentId = student.id,
                studentName = student.fullName
            )
            currentSlots[index] = updatedSlot
            _slots.value = currentSlots
        }
    }

    fun getAvailableStudents(): List<Student> {
        return _students.value ?: emptyList()
    }
}