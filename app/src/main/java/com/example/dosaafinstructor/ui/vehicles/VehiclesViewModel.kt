package com.example.dosaafinstructor.ui.vehicles

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.dosaafinstructor.data.models.Vehicle

class VehiclesViewModel : ViewModel() {

    private val _vehicles = MutableLiveData<List<Vehicle>>()
    val vehicles: LiveData<List<Vehicle>> = _vehicles

    fun setVehicles(vehicles: List<Vehicle>) {
        _vehicles.value = vehicles
    }
}