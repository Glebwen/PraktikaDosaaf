package com.example.dosaafinstructor.ui.history

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.dosaafinstructor.R
import com.example.dosaafinstructor.data.models.HistoryItem
import com.example.dosaafinstructor.databinding.ItemHistoryBinding

class HistoryAdapter(
    private var items: List<HistoryItem>
) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<HistoryItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    inner class HistoryViewHolder(
        private val binding: ItemHistoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: HistoryItem) {
            binding.apply {
                tvDateTime.text = "${item.slot_date} ${item.start_time} - ${item.end_time}"

                // Показываем студента, если он есть
                if (item.student_name != null) {
                    tvStudent.text = item.student_name
                    tvStudent.visibility = View.VISIBLE
                } else {
                    tvStudent.visibility = View.GONE
                }

                tvVehicle.text = "${item.brand} ${item.model} (Категория: ${item.vehicle_category})"

                // Показываем описание изменения
                tvChangeText.text = item.change_text ?: "Изменение статуса"

                // Настройка иконки и цвета в зависимости от нового статуса
                when (item.new_status) {
                    "completed" -> {
                        tvStatus.text = "✅ Проведено"
                        tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.green))
                        ivStatusIcon.setImageResource(R.drawable.ic_check_circle)
                    }
                    "booked" -> {
                        tvStatus.text = "📌 Забронирован"
                        tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.blue))
                        ivStatusIcon.setImageResource(R.drawable.ic_calendar)
                    }
                    "cancelled" -> {
                        tvStatus.text = "❌ Отменено"
                        tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.red))
                        ivStatusIcon.setImageResource(R.drawable.ic_cancel_circle)
                    }
                    "no_show_unresolved" -> {
                        tvStatus.text = "⚠️ Неявка (не урег.)"
                        tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.orange))
                        ivStatusIcon.setImageResource(R.drawable.ic_cancel_circle)
                    }
                    "no_show_resolved" -> {
                        tvStatus.text = "✅ Неявка (урег.)"
                        tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.green_dark))
                        ivStatusIcon.setImageResource(R.drawable.ic_check_circle)
                    }
                    "free" -> {
                        tvStatus.text = "🔄 Освобожден"
                        tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.gray_600))
                        ivStatusIcon.setImageResource(R.drawable.ic_cancel_circle)
                    }
                    else -> {
                        tvStatus.text = item.new_status
                        tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.gray_600))
                        ivStatusIcon.setImageResource(R.drawable.ic_cancel_circle)
                    }
                }
            }
        }
    }
}