package com.example.dosaafinstructor.ui.schedule

import android.app.AlertDialog
import android.content.Intent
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
import com.example.dosaafinstructor.data.models.BaseResponse
import com.example.dosaafinstructor.data.models.Slot
import com.example.dosaafinstructor.data.models.SlotsResponse
import com.example.dosaafinstructor.data.models.Student
import com.example.dosaafinstructor.data.models.UpdateSlotRequest
import com.example.dosaafinstructor.data.network.ApiClient
import com.example.dosaafinstructor.databinding.FragmentScheduleBinding
import com.example.dosaafinstructor.databinding.DialogSlotManagementBinding
import com.example.dosaafinstructor.ui.auth.LoginActivity
import com.example.dosaafinstructor.utils.TokenManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

class ScheduleFragment : Fragment() {

    private var _binding: FragmentScheduleBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: ScheduleViewModel
    private lateinit var adapter: SlotAdapter
    private lateinit var tokenManager: TokenManager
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

        tokenManager = TokenManager(requireContext())

        val factory = ScheduleViewModelFactory(requireContext())
        viewModel = ViewModelProvider(this, factory).get(ScheduleViewModel::class.java)

        setupRecyclerView()
        setupCalendar()
        observeData()

        loadSlotsForDate(currentDate)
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
            loadSlotsForDate(currentDate)
        }

        binding.btnNextDay.setOnClickListener {
            val calendar = Calendar.getInstance()
            calendar.time = currentDate
            calendar.add(Calendar.DAY_OF_YEAR, 1)
            currentDate = calendar.time
            updateDateDisplay()
            loadSlotsForDate(currentDate)
        }

        binding.btnToday.setOnClickListener {
            currentDate = Date()
            updateDateDisplay()
            loadSlotsForDate(currentDate)
        }
    }

    private fun updateDateDisplay() {
        val dateFormat = SimpleDateFormat("d MMMM yyyy, EEEE", Locale.forLanguageTag("ru"))
        binding.tvCurrentDate.text = dateFormat.format(currentDate)
    }

    private fun observeData() {
        viewModel.slots.observe(viewLifecycleOwner) { slots ->
            adapter.updateData(slots)
            if (slots.isEmpty()) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.rvSlots.visibility = View.GONE
            } else {
                binding.tvEmpty.visibility = View.GONE
                binding.rvSlots.visibility = View.VISIBLE
            }
        }
    }

    private fun loadSlotsForDate(date: Date) {
        val token = tokenManager.getToken()
        if (token == null) {
            Toast.makeText(requireContext(), "Ошибка авторизации", Toast.LENGTH_SHORT).show()
            return
        }

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateStr = dateFormat.format(date)

        binding.progressBar.visibility = View.VISIBLE

        ApiClient.apiService.getSlots("Bearer $token", dateStr)
            .enqueue(object : Callback<SlotsResponse> {
                override fun onResponse(
                    call: Call<SlotsResponse>,
                    response: Response<SlotsResponse>
                ) {
                    binding.progressBar.visibility = View.GONE

                    if (response.isSuccessful && response.body()?.success == true) {
                        val slots = response.body()?.data ?: emptyList()
                        viewModel.setSlots(slots)
                    } else if (response.code() == 401) {
                        // Токен устарел
                        Toast.makeText(requireContext(), "Сессия истекла", Toast.LENGTH_SHORT).show()
                        navigateToLogin()
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Ошибка загрузки: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<SlotsResponse>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(
                        requireContext(),
                        "Ошибка сети: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun showSlotManagementDialog(slot: Slot) {
        val dialogBinding = DialogSlotManagementBinding.inflate(
            LayoutInflater.from(requireContext())
        )

        // Заполняем информацию
        dialogBinding.tvSlotTime.text = "${slot.start_time} - ${slot.end_time}"
        dialogBinding.tvSlotVehicle.text = "${slot.brand} ${slot.model} (Категория: ${slot.vehicle_category ?: "B"})"

        val statusText = when (slot.status) {
            "free" -> "Свободен"
            "booked" -> "Забронирован"
            "completed" -> "Проведено"
            "cancelled" -> "Отменено"
            "no_show_unresolved" -> "Неявка (не урегулирована)"
            "no_show_resolved" -> "Неявка (урегулирована)"
            else -> slot.status
        }
        dialogBinding.tvSlotStatus.text = "Статус: $statusText"

        if (slot.student_name != null && slot.status != "free" && slot.status != "cancelled") {
            val studentCategory = getStudentCategory(slot.student_id)
            dialogBinding.tvSlotStudent.text = "Курсант: ${slot.student_name} (Категория: $studentCategory)"
            dialogBinding.tvSlotStudent.visibility = View.VISIBLE
        } else {
            dialogBinding.tvSlotStudent.visibility = View.GONE
        }

        // Добавляем кнопки в зависимости от статуса
        val buttonsContainer = dialogBinding.llButtons
        buttonsContainer.removeAllViews()

        when (slot.status) {
            "free" -> {
                addButton(buttonsContainer, "Назначить курсанта", R.color.purple_500) {
                    showStudentSelectionDialog(slot)
                }
            }
            "booked" -> {
                addButton(buttonsContainer, "Проведено", R.color.green) {
                    updateSlotStatus(slot, "completed")
                }
                addButton(buttonsContainer, "Неявка", R.color.orange) {
                    updateSlotStatus(slot, "no_show_unresolved")
                }
                addButton(buttonsContainer, "Отменить", R.color.red) {
                    updateSlotStatus(slot, "cancelled")
                }
            }
            "completed" -> {
                addButton(buttonsContainer, "Занятие проведено", R.color.gray_600, false) {}
            }
            "cancelled" -> {
                addButton(buttonsContainer, "Освободить слот", R.color.green) {
                    updateSlotStatus(slot, "free")
                }
            }
            "no_show_unresolved" -> {
                addButton(buttonsContainer, "Урегулировать", R.color.green) {
                    updateSlotStatus(slot, "no_show_resolved")
                }
            }
            "no_show_resolved" -> {
                addButton(buttonsContainer, "Освободить слот", R.color.green) {
                    updateSlotStatus(slot, "free")
                }
            }
            else -> {
                addButton(buttonsContainer, "Статус: ${slot.status}", R.color.gray_600, false) {}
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

    private fun updateSlotStatus(slot: Slot, newStatus: String) {
        val token = tokenManager.getToken()
        if (token == null) {
            Toast.makeText(requireContext(), "Ошибка авторизации", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE

        val request = UpdateSlotRequest(
            slot_id = slot.id,
            status = newStatus
        )

        ApiClient.apiService.updateSlotStatus("Bearer $token", request)
            .enqueue(object : Callback<BaseResponse> {
                override fun onResponse(
                    call: Call<BaseResponse>,
                    response: Response<BaseResponse>
                ) {
                    binding.progressBar.visibility = View.GONE

                    if (response.isSuccessful && response.body()?.success == true) {
                        // Обновляем локально
                        viewModel.updateSlotStatus(slot, newStatus)
                        showToast(response.body()?.message ?: "Статус обновлен")
                        currentDialog?.dismiss()
                    } else {
                        val message = response.body()?.message ?: "Ошибка: ${response.code()}"
                        showToast(message)
                    }
                }

                override fun onFailure(call: Call<BaseResponse>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                    showToast("Ошибка сети: ${t.message}")
                }
            })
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
        val vehicleCategory = slot.vehicle_category ?: "B"

        // Получаем ТОЛЬКО курсантов текущего инструктора
        val allStudents = viewModel.getAvailableStudents()

        // Фильтруем по категории и по инструктору
        val availableStudents = allStudents.filter {
            it.category == vehicleCategory && it.instructor_id == viewModel.getCurrentInstructorId()
        }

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
            "${it.full_name} (Категория: ${it.category})"
        }.toTypedArray()

        AlertDialog.Builder(requireContext())
            .setTitle("Выберите курсанта (Категория: $vehicleCategory)")
            .setItems(studentNames) { _, which ->
                val selectedStudent = availableStudents[which]
                assignStudentToSlot(slot, selectedStudent)
            }
            .setNegativeButton("Отмена") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun assignStudentToSlot(slot: Slot, student: Student) {
        val token = tokenManager.getToken()
        if (token == null) {
            Toast.makeText(requireContext(), "Ошибка авторизации", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE

        val request = UpdateSlotRequest(
            slot_id = slot.id,
            status = "booked",
            student_id = student.id
        )

        ApiClient.apiService.updateSlotStatus("Bearer $token", request)
            .enqueue(object : Callback<BaseResponse> {
                override fun onResponse(
                    call: Call<BaseResponse>,
                    response: Response<BaseResponse>
                ) {
                    binding.progressBar.visibility = View.GONE

                    if (response.isSuccessful && response.body()?.success == true) {
                        // Обновляем локально
                        viewModel.assignStudentToSlot(slot, student)
                        showToast("Курсант ${student.full_name} назначен")
                        currentDialog?.dismiss()
                    } else {
                        val message = response.body()?.message ?: "Ошибка: ${response.code()}"
                        showToast(message)
                    }
                }

                override fun onFailure(call: Call<BaseResponse>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                    showToast("Ошибка сети: ${t.message}")
                }
            })
    }

    private fun getStudentCategory(studentId: Int?): String {
        if (studentId == null) return "—"
        val student = viewModel.students.value?.find { it.id == studentId }
        return student?.category ?: "—"
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun navigateToLogin() {
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        currentDialog?.dismiss()
        currentDialog = null
        _binding = null
    }


}