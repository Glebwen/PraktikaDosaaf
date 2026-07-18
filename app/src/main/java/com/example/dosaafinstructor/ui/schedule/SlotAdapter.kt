package com.example.dosaafinstructor.ui.schedule

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.dosaafinstructor.R
import com.example.dosaafinstructor.data.models.Slot
import com.example.dosaafinstructor.data.models.SlotStatus
import com.example.dosaafinstructor.databinding.ItemSlotBinding

class SlotAdapter(
    private var slots: List<Slot>,
    private val onSlotClick: (Slot) -> Unit
) : RecyclerView.Adapter<SlotAdapter.SlotViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SlotViewHolder {
        val binding = ItemSlotBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SlotViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SlotViewHolder, position: Int) {
        holder.bind(slots[position])
        holder.itemView.setOnClickListener { onSlotClick(slots[position]) }
    }

    override fun getItemCount(): Int = slots.size

    fun updateData(newSlots: List<Slot>) {
        slots = newSlots
        notifyDataSetChanged()
    }

    inner class SlotViewHolder(
        private val binding: ItemSlotBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(slot: Slot) {
            binding.apply {
                tvStartTime.text = slot.startTime
                tvEndTime.text = slot.endTime
                tvVehicle.text = slot.vehicleName

                // Настройка статуса
                when (slot.status) {
                    SlotStatus.FREE -> {
                        tvStatus.text = "Свободен"
                        tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.green))
                        tvStudent.visibility = View.GONE
                        viewStatusIndicator.setBackgroundColor(
                            ContextCompat.getColor(root.context, R.color.green)
                        )
                    }
                    SlotStatus.BOOKED -> {
                        tvStatus.text = "Забронирован"
                        tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.blue))
                        tvStudent.text = slot.studentName ?: "Курсант"
                        tvStudent.visibility = View.VISIBLE
                        viewStatusIndicator.setBackgroundColor(
                            ContextCompat.getColor(root.context, R.color.blue)
                        )
                    }
                    SlotStatus.COMPLETED -> {
                        tvStatus.text = "Проведено"
                        tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.gray_600))
                        tvStudent.text = slot.studentName ?: "Курсант"
                        tvStudent.visibility = View.VISIBLE
                        viewStatusIndicator.setBackgroundColor(
                            ContextCompat.getColor(root.context, R.color.gray_600)
                        )
                    }
                    SlotStatus.CANCELLED -> {
                        tvStatus.text = "Отменено"
                        tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.red))
                        tvStudent.visibility = View.GONE
                        viewStatusIndicator.setBackgroundColor(
                            ContextCompat.getColor(root.context, R.color.red)
                        )
                    }
                    SlotStatus.NO_SHOW_UNRESOLVED -> {
                        tvStatus.text = "Неявка (не урегулирована)"
                        tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.orange))
                        tvStudent.text = slot.studentName ?: "Курсант"
                        tvStudent.visibility = View.VISIBLE
                        viewStatusIndicator.setBackgroundColor(
                            ContextCompat.getColor(root.context, R.color.orange)
                        )
                    }
                    SlotStatus.NO_SHOW_RESOLVED -> {
                        tvStatus.text = "Неявка (урегулирована)"
                        tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.green_dark))
                        tvStudent.text = slot.studentName ?: "Курсант"
                        tvStudent.visibility = View.VISIBLE
                        viewStatusIndicator.setBackgroundColor(
                            ContextCompat.getColor(root.context, R.color.green_dark)
                        )
                    }
                }
            }
        }
    }
}