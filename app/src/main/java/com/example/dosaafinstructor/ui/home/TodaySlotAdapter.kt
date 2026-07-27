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
                tvTime.text = "${slot.start_time} - ${slot.end_time}"
                tvVehicle.text = "${slot.brand} ${slot.model}"

                when (slot.status) {
                    "free" -> {
                        tvStatus.text = "Свободен"
                        tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.green))
                        tvStudent.visibility = View.GONE
                        viewStatusIndicator.setBackgroundColor(
                            ContextCompat.getColor(root.context, R.color.green)
                        )
                    }
                    "booked" -> {
                        tvStatus.text = "Забронирован"
                        tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.blue))
                        tvStudent.text = slot.student_name ?: "Курсант"
                        tvStudent.visibility = View.VISIBLE
                        viewStatusIndicator.setBackgroundColor(
                            ContextCompat.getColor(root.context, R.color.blue)
                        )
                    }
                    "completed" -> {
                        tvStatus.text = "Проведено"
                        tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.gray_600))
                        tvStudent.text = slot.student_name ?: "Курсант"
                        tvStudent.visibility = View.VISIBLE
                        viewStatusIndicator.setBackgroundColor(
                            ContextCompat.getColor(root.context, R.color.gray_600)
                        )
                    }
                    "cancelled" -> {
                        tvStatus.text = "Отменено"
                        tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.red))
                        tvStudent.visibility = View.GONE
                        viewStatusIndicator.setBackgroundColor(
                            ContextCompat.getColor(root.context, R.color.red)
                        )
                    }
                    "no_show_unresolved" -> {
                        tvStatus.text = "Неявка (не урегулирована)"
                        tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.orange))
                        tvStudent.text = slot.student_name ?: "Курсант"
                        tvStudent.visibility = View.VISIBLE
                        viewStatusIndicator.setBackgroundColor(
                            ContextCompat.getColor(root.context, R.color.orange)
                        )
                    }
                    "no_show_resolved" -> {
                        tvStatus.text = "Неявка (урегулирована)"
                        tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.green_dark))
                        tvStudent.text = slot.student_name ?: "Курсант"
                        tvStudent.visibility = View.VISIBLE
                        viewStatusIndicator.setBackgroundColor(
                            ContextCompat.getColor(root.context, R.color.green_dark)
                        )
                    }
                    else -> {
                        tvStatus.text = slot.status
                        tvStudent.visibility = View.GONE
                        viewStatusIndicator.setBackgroundColor(
                            ContextCompat.getColor(root.context, R.color.gray_600)
                        )
                    }
                }
            }
        }
    }
}