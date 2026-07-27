package com.example.dosaafinstructor.data.models

import androidx.annotation.DrawableRes
import com.example.dosaafinstructor.R

data class Vehicle(
    val id: Int,
    val brand: String,
    val model: String,
    val category: String,
    val transmission: String,
    val license_plate: String,
    val year: Int?,
    val instructor_id: Int,
    @DrawableRes val iconRes: Int = R.drawable.ic_car_default
) {
    fun getIconForCategory(): Int {
        return when (category.uppercase()) {
            "B" -> R.drawable.ic_car_sedan      // Легковой
            "C" -> R.drawable.ic_car_truck      // Грузовой
            "D" -> R.drawable.ic_car_bus        // Автобус (если есть)
            "A", "A1" -> R.drawable.ic_car_motorcycle // Мотоцикл (если есть)
            else -> R.drawable.ic_car_default   // По умолчанию
        }
    }
}