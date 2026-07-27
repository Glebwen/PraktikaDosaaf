package com.example.dosaafinstructor.ui.history

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.dosaafinstructor.data.models.HistoryItem
import com.example.dosaafinstructor.data.models.Student

class HistoryViewModel : ViewModel() {

    private val _allItems = MutableLiveData<List<HistoryItem>>()
    val allItems: LiveData<List<HistoryItem>> = _allItems

    private val _filteredItems = MutableLiveData<List<HistoryItem>>()
    val filteredItems: LiveData<List<HistoryItem>> = _filteredItems

    private val _students = MutableLiveData<List<Student>>()
    val students: LiveData<List<Student>> = _students

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private var selectedStudentId: Int? = null
    private var selectedDate: String? = null

    fun setHistoryItems(items: List<HistoryItem>) {
        _allItems.value = items
        _filteredItems.value = items
    }

    fun setStudents(students: List<Student>) {
        _students.value = students
    }

    fun setLoading(isLoading: Boolean) {
        _isLoading.value = isLoading
    }

    fun setError(message: String) {
        _errorMessage.value = message
    }

    fun clearError() {
        _errorMessage.value = null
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
        applyFilters()
    }

    private fun applyFilters() {
        val all = _allItems.value ?: return
        var filtered = all

        if (selectedStudentId != null) {
            val student = _students.value?.find { it.id == selectedStudentId }
            filtered = filtered.filter { it.student_id == selectedStudentId }
        }

        if (selectedDate != null) {
            filtered = filtered.filter { it.slot_date == selectedDate }
        }

        _filteredItems.value = filtered
    }

    fun getAvailableStudents(): List<Student> {
        return _students.value ?: emptyList()
    }
}