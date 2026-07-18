package com.example.dosaafinstructor.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.dosaafinstructor.R
import com.example.dosaafinstructor.data.models.Slot
import com.example.dosaafinstructor.data.models.SlotStatus
import com.example.dosaafinstructor.databinding.ItemTodaySlotBinding

class TodaySlotAdapter(
    private var slots: List<Slot>
) : RecyclerView.Adapter<TodaySlotAdapter.TodaySlotViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TodaySlotViewHolder {
        val binding = ItemTodaySlotBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TodaySlotViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TodaySlotViewHolder, position: Int) {
        holder.bind(slots[position])
    }

    override fun getItemCount(): Int = slots.size

    fun updateData(newSlots: List<Slot>) {
        slots = newSlots
        notifyDataSetChanged()
    }

    inner class TodaySlotViewHolder(
        private val binding: ItemTodaySlotBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(slot: Slot) {
            binding.apply {
                tvTime.text = "${slot.startTime} - ${slot.endTime}"
                tvVehicle.text = slot.vehicleName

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