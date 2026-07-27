package com.example.dosaafinstructor.ui.vehicles

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dosaafinstructor.data.models.Vehicle
import com.example.dosaafinstructor.databinding.ItemVehicleBinding

class VehicleAdapter(
    private var vehicles: List<Vehicle>
) : RecyclerView.Adapter<VehicleAdapter.VehicleViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VehicleViewHolder {
        val binding = ItemVehicleBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VehicleViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VehicleViewHolder, position: Int) {
        holder.bind(vehicles[position])
    }

    override fun getItemCount(): Int = vehicles.size

    fun updateData(newVehicles: List<Vehicle>) {
        vehicles = newVehicles
        notifyDataSetChanged()
    }

    inner class VehicleViewHolder(
        private val binding: ItemVehicleBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(vehicle: Vehicle) {
            binding.apply {
                ivVehicleIcon.setImageResource(vehicle.getIconForCategory())
                tvVehicleTitle.text = "${vehicle.brand} ${vehicle.model}"
                tvVehicleDetails.text = "Категория: ${vehicle.category} • ${vehicle.transmission}"
                tvLicensePlate.text = vehicle.license_plate
            }
        }
    }
}