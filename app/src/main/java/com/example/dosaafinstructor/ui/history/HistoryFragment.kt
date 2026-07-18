package com.example.dosaafinstructor.ui.history

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dosaafinstructor.R
import com.example.dosaafinstructor.data.models.Student
import com.example.dosaafinstructor.databinding.FragmentHistoryBinding
import java.text.SimpleDateFormat
import java.util.*

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: HistoryViewModel
    private lateinit var adapter: HistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[HistoryViewModel::class.java]

        setupRecyclerView()
        setupFilterButtons()
        observeData()
    }

    private fun setupRecyclerView() {
        adapter = HistoryAdapter(emptyList())
        binding.rvHistory.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@HistoryFragment.adapter
        }
    }

    private fun setupFilterButtons() {
        // Фильтр по курсанту
        binding.btnFilterStudent.setOnClickListener {
            showStudentFilterDialog()
        }

        // Фильтр по дате
        binding.btnFilterDate.setOnClickListener {
            showDateFilterDialog()
        }

        // Сброс фильтров
        binding.btnClearFilters.setOnClickListener {
            viewModel.clearFilters()
            updateFilterLabels()
            showToast("Фильтры сброшены")
        }
    }

    private fun showStudentFilterDialog() {
        val students = viewModel.getAvailableStudents()
        val studentNames = students.map { it.fullName }.toTypedArray()
        val studentIds = students.map { it.id }.toIntArray()

        AlertDialog.Builder(requireContext())
            .setTitle("Выберите курсанта")
            .setItems(studentNames) { _, which ->
                val student = students[which]
                viewModel.filterByStudent(student.id)
                updateFilterLabels()
                showToast("Фильтр по курсанту: ${student.fullName}")
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showDateFilterDialog() {
        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        val calendar = Calendar.getInstance()

        // Создаем список дат за последние 14 дней
        val dates = mutableListOf<String>()
        for (i in 0 until 14) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
            // Пропускаем выходные
            if (dayOfWeek != Calendar.SATURDAY && dayOfWeek != Calendar.SUNDAY) {
                dates.add(dateFormat.format(calendar.time))
            }
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Выберите дату")
            .setItems(dates.toTypedArray()) { _, which ->
                val selectedDate = dates[which]
                viewModel.filterByDate(selectedDate)
                updateFilterLabels()
                showToast("Фильтр по дате: $selectedDate")
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun updateFilterLabels() {
        // Можно обновить текст кнопок или добавить индикатор фильтра
        // Пока просто показываем количество записей
    }

    private fun observeData() {
        viewModel.filteredItems.observe(viewLifecycleOwner) { items ->
            adapter.updateData(items)
            updateEmptyState(items.isEmpty())
        }

        viewModel.allItems.observe(viewLifecycleOwner) { allItems ->
            // Обновляем счетчик
            binding.tvTotalCount.text = "Всего: ${allItems.size}"
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            binding.rvHistory.visibility = View.GONE
            binding.tvEmpty.visibility = View.VISIBLE
            binding.tvEmpty.text = "Нет записей\n\nПопробуйте изменить фильтры"
        } else {
            binding.rvHistory.visibility = View.VISIBLE
            binding.tvEmpty.visibility = View.GONE
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}