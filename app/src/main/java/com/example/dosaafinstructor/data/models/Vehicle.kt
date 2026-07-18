package com.example.dosaafinstructor.data.models

import androidx.annotation.DrawableRes
import com.example.dosaafinstructor.R

data class Vehicle(
    val id: Int,
    val brand: String,
    val model: String,
    val category: String,
    val transmission: String,
    val licensePlate: String,
    @DrawableRes val iconRes: Int = R.drawable.ic_car_default
)