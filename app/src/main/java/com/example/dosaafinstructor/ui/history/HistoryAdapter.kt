package com.example.dosaafinstructor.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.dosaafinstructor.R
import com.example.dosaafinstructor.data.models.HistoryItem
import com.example.dosaafinstructor.data.models.HistoryStatus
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
                tvDateTime.text = "${item.date} ${item.startTime} - ${item.endTime}"
                tvStudent.text = item.studentName
                tvVehicle.text = "${item.vehicleName} (Категория: ${item.vehicleCategory})"

                when (item.status) {
                    HistoryStatus.COMPLETED -> {
                        tvStatus.text = "Проведено"
                        tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.green))
                        ivStatusIcon.setImageResource(R.drawable.ic_check_circle)
                    }
                    HistoryStatus.NO_SHOW -> {
                        tvStatus.text = "Неявка"
                        tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.orange))
                        ivStatusIcon.setImageResource(R.drawable.ic_cancel_circle)
                    }
                }
            }
        }
    }
}