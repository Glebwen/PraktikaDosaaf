package com.example.dosaafinstructor.ui.vehicles

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.dosaafinstructor.R
import com.example.dosaafinstructor.data.models.Vehicle

class VehiclesViewModel : ViewModel() {

    private val _vehicles = MutableLiveData<List<Vehicle>>()
    val vehicles: LiveData<List<Vehicle>> = _vehicles

    init {
        loadMockData()
    }

    private fun loadMockData() {
        val mockList = listOf(
            Vehicle(
                id = 1,
                brand = "Lada",
                model = "Vesta",
                category = "B",
                transmission = "МКПП",
                licensePlate = "А123ВС 77",
                iconRes = R.drawable.ic_car_sedan
            ),
            Vehicle(
                id = 2,
                brand = "Toyota",
                model = "Camry",
                category = "B",
                transmission = "АКПП",
                licensePlate = "Х987ОК 99",
                iconRes = R.drawable.ic_car_sedan
            ),
            Vehicle(
                id = 3,
                brand = "ГАЗ",
                model = "ГАЗель Next",
                category = "C",
                transmission = "МКПП",
                licensePlate = "М456УН 50",
                iconRes = R.drawable.ic_car_truck
            )
        )
        _vehicles.value = mockList
    }
}