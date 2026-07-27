package com.example.dosaafinstructor.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.dosaafinstructor.data.models.Slot

class HomeViewModel : ViewModel() {

    private val _todaySlots = MutableLiveData<List<Slot>>()
    val todaySlots: LiveData<List<Slot>> = _todaySlots

    private val _nextLesson = MutableLiveData<Slot?>()
    val nextLesson: LiveData<Slot?> = _nextLesson

    fun setTodaySlots(slots: List<Slot>) {
        _todaySlots.value = slots
        _nextLesson.value = slots.find {
            it.status == "booked" || it.status == "no_show_unresolved"
        }
    }

    fun refreshData() {
        // Данные обновляются через API в HomeFragment
    }
}