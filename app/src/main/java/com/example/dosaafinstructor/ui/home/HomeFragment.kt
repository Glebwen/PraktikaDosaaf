package com.example.dosaafinstructor.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dosaafinstructor.R
import com.example.dosaafinstructor.data.models.SlotStatus
import com.example.dosaafinstructor.databinding.FragmentHomeBinding
import java.text.SimpleDateFormat
import java.util.*

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: HomeViewModel
    private lateinit var adapter: TodaySlotAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[HomeViewModel::class.java]

        setupRecyclerView()
        observeData()
    }

    private fun setupRecyclerView() {
        adapter = TodaySlotAdapter(emptyList())
        binding.rvTodaySlots.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@HomeFragment.adapter
        }
    }

    private fun observeData() {
        // Имя инструктора
        viewModel.instructorName.observe(viewLifecycleOwner) { name ->
            binding.tvInstructorName.text = name
        }

        // Количество курсантов
        viewModel.studentsCount.observe(viewLifecycleOwner) { count ->
            binding.tvStudentsCount.text = count.toString()
        }

        // Количество автомобилей
        viewModel.vehiclesCount.observe(viewLifecycleOwner) { count ->
            binding.tvVehiclesCount.text = count.toString()
        }

        // Ближайшее занятие
        viewModel.nextLesson.observe(viewLifecycleOwner) { slot ->
            if (slot != null) {
                binding.llNextLessonInfo.visibility = View.VISIBLE
                binding.tvNoNextLesson.visibility = View.GONE

                binding.tvNextLessonTime.text = "${slot.startTime} - ${slot.endTime}"
                binding.tvNextLessonStudent.text = slot.studentName ?: "Курсант не назначен"
                binding.tvNextLessonVehicle.text = slot.vehicleName

                val statusText = when (slot.status) {
                    SlotStatus.BOOKED -> "Забронирован"
                    SlotStatus.NO_SHOW_UNRESOLVED -> "Неявка (требует внимания)"
                    else -> slot.status.name
                }
                binding.tvNextLessonStatus.text = "Статус: $statusText"

                val color = when (slot.status) {
                    SlotStatus.BOOKED -> ContextCompat.getColor(requireContext(), R.color.blue)
                    SlotStatus.NO_SHOW_UNRESOLVED -> ContextCompat.getColor(requireContext(), R.color.orange)
                    else -> ContextCompat.getColor(requireContext(), R.color.gray_600)
                }
                binding.tvNextLessonStatus.setTextColor(color)

            } else {
                binding.llNextLessonInfo.visibility = View.GONE
                binding.tvNoNextLesson.visibility = View.VISIBLE
            }
        }

        // Расписание на сегодня
        viewModel.todaySlots.observe(viewLifecycleOwner) { slots ->
            adapter.updateData(slots)
            if (slots.isEmpty()) {
                binding.rvTodaySlots.visibility = View.GONE
                binding.tvEmptyToday.visibility = View.VISIBLE
            } else {
                binding.rvTodaySlots.visibility = View.VISIBLE
                binding.tvEmptyToday.visibility = View.GONE
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Обновляем данные при возвращении на страницу
        viewModel.refreshData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}