package com.example.dosaafinstructor.ui.schedule

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dosaafinstructor.R
import com.example.dosaafinstructor.data.models.Slot
import com.example.dosaafinstructor.data.models.SlotStatus
import com.example.dosaafinstructor.data.models.Student
import com.example.dosaafinstructor.databinding.FragmentScheduleBinding
import com.example.dosaafinstructor.databinding.DialogSlotManagementBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ScheduleFragment : Fragment() {

    private var _binding: FragmentScheduleBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: ScheduleViewModel
    private lateinit var adapter: SlotAdapter
    private var currentDate = Date()
    private var currentDialog: AlertDialog? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScheduleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[ScheduleViewModel::class.java]

        setupRecyclerView()
        setupCalendar()
        observeData()
    }

    private fun setupRecyclerView() {
        adapter = SlotAdapter(emptyList()) { slot ->
            showSlotManagementDialog(slot)
        }
        binding.rvSlots.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@ScheduleFragment.adapter
        }
    }

    private fun setupCalendar() {
        updateDateDisplay()

        binding.btnPrevDay.setOnClickListener {
            val calendar = Calendar.getInstance()
            calendar.time = currentDate
            calendar.add(Calendar.DAY_OF_YEAR, -1)
            currentDate = calendar.time
            updateDateDisplay()
            viewModel.loadSlotsForDate(currentDate)
        }

        binding.btnNextDay.setOnClickListener {
            val calendar = Calendar.getInstance()
            calendar.time = currentDate
            calendar.add(Calendar.DAY_OF_YEAR, 1)
            currentDate = calendar.time
            updateDateDisplay()
            viewModel.loadSlotsForDate(currentDate)
        }

        binding.btnToday.setOnClickListener {
            currentDate = Date()
            updateDateDisplay()
            viewModel.loadSlotsForDate(currentDate)
        }
    }

    private fun updateDateDisplay() {
        val dateFormat = SimpleDateFormat("d MMMM yyyy, EEEE", Locale.forLanguageTag("ru"))
        binding.tvCurrentDate.text = dateFormat.format(currentDate)
    }

    private fun observeData() {
        viewModel.slots.observe(viewLifecycleOwner) { slots ->
            adapter.updateData(slots)
        }
    }

    private fun showSlotManagementDialog(slot: Slot) {
        val dialogBinding = DialogSlotManagementBinding.inflate(
            LayoutInflater.from(requireContext())
        )

        // Заполняем информацию
        dialogBinding.tvSlotTime.text = "${slot.startTime} - ${slot.endTime}"
        dialogBinding.tvSlotVehicle.text = "${slot.vehicleName} (Категория: ${getVehicleCategory(slot.vehicleId)})"

        val statusText = when (slot.status) {
            SlotStatus.FREE -> "Свободен"
            SlotStatus.BOOKED -> "Забронирован"
            SlotStatus.COMPLETED -> "Проведено"
            SlotStatus.CANCELLED -> "Отменено"
            SlotStatus.NO_SHOW_UNRESOLVED -> "Неявка (не урегулирована)"
            SlotStatus.NO_SHOW_RESOLVED -> "Неявка (урегулирована)"
        }
        dialogBinding.tvSlotStatus.text = "Статус: $statusText"

        if (slot.studentName != null && slot.status != SlotStatus.FREE && slot.status != SlotStatus.CANCELLED) {
            val studentCategory = getStudentCategory(slot.studentId)
            dialogBinding.tvSlotStudent.text = "Курсант: ${slot.studentName} (Категория: $studentCategory)"
            dialogBinding.tvSlotStudent.visibility = View.VISIBLE
        } else {
            dialogBinding.tvSlotStudent.visibility = View.GONE
        }

        // Добавляем кнопки в зависимости от статуса
        val buttonsContainer = dialogBinding.llButtons
        buttonsContainer.removeAllViews()

        when (slot.status) {
            SlotStatus.FREE -> {
                addButton(buttonsContainer, "Назначить курсанта", R.color.purple_500) {
                    showStudentSelectionDialog(slot)
                }
            }
            SlotStatus.BOOKED -> {
                addButton(buttonsContainer, "Проведено", R.color.green) {
                    viewModel.updateSlotStatus(slot, SlotStatus.COMPLETED)
                    showToast("Занятие проведено")
                    currentDialog?.dismiss()
                }
                addButton(buttonsContainer, "Неявка", R.color.orange) {
                    viewModel.updateSlotStatus(slot, SlotStatus.NO_SHOW_UNRESOLVED)
                    showToast("Отмечена неявка")
                    currentDialog?.dismiss()
                }
                addButton(buttonsContainer, "Отменить", R.color.red) {
                    viewModel.updateSlotStatus(slot, SlotStatus.CANCELLED)
                    showToast("Слот отменен")
                    currentDialog?.dismiss()
                }
            }
            SlotStatus.COMPLETED -> {
                addButton(buttonsContainer, "Занятие проведено", R.color.gray_600, false) {}
            }
            SlotStatus.CANCELLED -> {
                addButton(buttonsContainer, "Освободить слот", R.color.green) {
                    viewModel.updateSlotStatus(slot, SlotStatus.FREE)
                    showToast("Слот освобожден")
                    currentDialog?.dismiss()
                }
            }
            SlotStatus.NO_SHOW_UNRESOLVED -> {
                addButton(buttonsContainer, "Урегулировать", R.color.green) {
                    viewModel.updateSlotStatus(slot, SlotStatus.NO_SHOW_RESOLVED)
                    showToast("Неявка урегулирована")
                    currentDialog?.dismiss()
                }
            }
            SlotStatus.NO_SHOW_RESOLVED -> {
                addButton(buttonsContainer, "Освободить слот", R.color.green) {
                    viewModel.updateSlotStatus(slot, SlotStatus.FREE)
                    showToast("Слот освобожден")
                    currentDialog?.dismiss()
                }
            }
        }

        currentDialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .setNegativeButton("Закрыть") { dialog, _ ->
                dialog.dismiss()
                currentDialog = null
            }
            .create()

        currentDialog?.show()
    }

    private fun addButton(
        container: LinearLayout,
        text: String,
        colorRes: Int = R.color.purple_500,
        enabled: Boolean = true,
        onClick: () -> Unit
    ) {
        val button = Button(requireContext()).apply {
            this.text = text
            setTextColor(ContextCompat.getColor(context, R.color.white))
            setBackgroundColor(ContextCompat.getColor(context, colorRes))
            isEnabled = enabled
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 8
            }
            setOnClickListener {
                onClick()
            }
        }
        container.addView(button)
    }

    private fun showStudentSelectionDialog(slot: Slot) {
        // Получаем категорию автомобиля
        val vehicleCategory = getVehicleCategory(slot.vehicleId)

        // Получаем всех курсантов, у которых категория совпадает с категорией автомобиля
        val allStudents = viewModel.getAvailableStudents()
        val availableStudents = allStudents.filter { it.category == vehicleCategory }

        if (availableStudents.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Нет курсантов, подходящих для этой категории ($vehicleCategory)",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        // Формируем список с отображением ФИО и категории
        val studentNames = availableStudents.map {
            "${it.fullName} (Категория: ${it.category})"
        }.toTypedArray()

        AlertDialog.Builder(requireContext())
            .setTitle("Выберите курсанта (Категория: $vehicleCategory)")
            .setItems(studentNames) { _, which ->
                val selectedStudent = availableStudents[which]
                viewModel.assignStudentToSlot(slot, selectedStudent)
                showToast("Курсант ${selectedStudent.fullName} назначен")
                currentDialog?.dismiss()
            }
            .setNegativeButton("Отмена") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun getVehicleCategory(vehicleId: Int): String {
        val vehicle = viewModel.vehicles.value?.find { it.id == vehicleId }
        return vehicle?.category ?: "B"
    }

    private fun getStudentCategory(studentId: Int?): String {
        if (studentId == null) return "—"
        val student = viewModel.students.value?.find { it.id == studentId }
        return student?.category ?: "—"
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        currentDialog?.dismiss()
        currentDialog = null
        _binding = null
    }
}