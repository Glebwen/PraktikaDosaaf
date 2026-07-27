package com.example.dosaafinstructor.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dosaafinstructor.R
import com.example.dosaafinstructor.data.models.Slot
import com.example.dosaafinstructor.data.models.SlotResponse
import com.example.dosaafinstructor.data.models.SlotsResponse
import com.example.dosaafinstructor.data.models.StudentsResponse
import com.example.dosaafinstructor.data.models.VehiclesResponse
import com.example.dosaafinstructor.data.network.ApiClient
import com.example.dosaafinstructor.databinding.FragmentHomeBinding
import com.example.dosaafinstructor.ui.auth.LoginActivity
import com.example.dosaafinstructor.utils.TokenManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: HomeViewModel
    private lateinit var adapter: TodaySlotAdapter
    private lateinit var tokenManager: TokenManager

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

        tokenManager = TokenManager(requireContext())
        viewModel = ViewModelProvider(this)[HomeViewModel::class.java]

        setupRecyclerView()
        setupLogoutButton()
        setupWelcomeMessage()
        loadAllData()
    }

    private fun setupRecyclerView() {
        adapter = TodaySlotAdapter(emptyList())
        binding.rvTodaySlots.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@HomeFragment.adapter
        }
    }

    private fun setupLogoutButton() {
        binding.btnLogout.setOnClickListener {
            tokenManager.clear()
            Toast.makeText(requireContext(), "Вы вышли из аккаунта", Toast.LENGTH_SHORT).show()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }
    }

    private fun setupWelcomeMessage() {
        val instructorName = tokenManager.getInstructorName()
        if (!instructorName.isNullOrEmpty()) {
            binding.tvWelcome.text = "Добро пожаловать,"
            binding.tvInstructorName.text = instructorName
        }
    }

    private fun loadAllData() {
        val token = tokenManager.getToken()
        if (token == null) {
            showError("Ошибка авторизации")
            return
        }

        showLoading(true)
        hideErrors()

        loadStudentsCount(token)
        loadVehiclesCount(token)
        loadNextLesson(token)
        loadTodaySlots(token)
    }

    private fun loadStudentsCount(token: String) {
        ApiClient.apiService.getStudents("Bearer $token")
            .enqueue(object : Callback<StudentsResponse> {
                override fun onResponse(
                    call: Call<StudentsResponse>,
                    response: Response<StudentsResponse>
                ) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        val count = response.body()?.data?.size ?: 0
                        binding.tvStudentsCount.text = count.toString()
                    } else {
                        binding.tvStudentsCount.text = "?"
                    }
                }

                override fun onFailure(call: Call<StudentsResponse>, t: Throwable) {
                    binding.tvStudentsCount.text = "?"
                }
            })
    }

    private fun loadVehiclesCount(token: String) {
        ApiClient.apiService.getVehicles("Bearer $token")
            .enqueue(object : Callback<VehiclesResponse> {
                override fun onResponse(
                    call: Call<VehiclesResponse>,
                    response: Response<VehiclesResponse>
                ) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        val count = response.body()?.data?.size ?: 0
                        binding.tvVehiclesCount.text = count.toString()
                    } else {
                        binding.tvVehiclesCount.text = "?"
                    }
                }

                override fun onFailure(call: Call<VehiclesResponse>, t: Throwable) {
                    binding.tvVehiclesCount.text = "?"
                }
            })
    }

    private fun loadNextLesson(token: String) {
        ApiClient.apiService.getNextLesson("Bearer $token")
            .enqueue(object : Callback<SlotResponse> {
                override fun onResponse(
                    call: Call<SlotResponse>,
                    response: Response<SlotResponse>
                ) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        val slot = response.body()?.data
                        updateNextLesson(slot)
                    } else {
                        binding.llNextLessonInfo.visibility = View.GONE
                        binding.tvNoNextLesson.visibility = View.VISIBLE
                    }
                }

                override fun onFailure(call: Call<SlotResponse>, t: Throwable) {
                    binding.llNextLessonInfo.visibility = View.GONE
                    binding.tvNoNextLesson.visibility = View.VISIBLE
                }
            })
    }

    private fun updateNextLesson(slot: Slot?) {
        if (slot != null) {
            binding.llNextLessonInfo.visibility = View.VISIBLE
            binding.tvNoNextLesson.visibility = View.GONE

            // Форматируем дату
            val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
            val dateStr = dateFormat.format(
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(slot.slot_date) ?: Date()
            )

            binding.tvNextLessonTime.text = "${dateStr} ${slot.start_time} - ${slot.end_time}"
            binding.tvNextLessonStudent.text = slot.student_name ?: "Курсант не назначен"
            binding.tvNextLessonVehicle.text = "${slot.brand} ${slot.model}"

            val statusText = when (slot.status) {
                "booked" -> "Забронирован"
                "no_show_unresolved" -> "Неявка (требует внимания)"
                else -> slot.status
            }
            binding.tvNextLessonStatus.text = "Статус: $statusText"

            val color = when (slot.status) {
                "booked" -> ContextCompat.getColor(requireContext(), R.color.blue)
                "no_show_unresolved" -> ContextCompat.getColor(requireContext(), R.color.orange)
                else -> ContextCompat.getColor(requireContext(), R.color.gray_600)
            }
            binding.tvNextLessonStatus.setTextColor(color)

        } else {
            binding.llNextLessonInfo.visibility = View.GONE
            binding.tvNoNextLesson.visibility = View.VISIBLE
        }
    }

    private fun loadTodaySlots(token: String) {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val today = dateFormat.format(Date())

        ApiClient.apiService.getSlots("Bearer $token", today)
            .enqueue(object : Callback<SlotsResponse> {
                override fun onResponse(
                    call: Call<SlotsResponse>,
                    response: Response<SlotsResponse>
                ) {
                    showLoading(false)

                    if (response.isSuccessful && response.body()?.success == true) {
                        val slots = response.body()?.data ?: emptyList()
                        adapter.updateData(slots)

                        if (slots.isEmpty()) {
                            binding.rvTodaySlots.visibility = View.GONE
                            binding.tvEmptyToday.visibility = View.VISIBLE
                        } else {
                            binding.rvTodaySlots.visibility = View.VISIBLE
                            binding.tvEmptyToday.visibility = View.GONE
                        }
                    } else {
                        when (response.code()) {
                            401 -> showError("Сессия истекла")
                            else -> showError("Ошибка загрузки расписания")
                        }
                    }
                }

                override fun onFailure(call: Call<SlotsResponse>, t: Throwable) {
                    showLoading(false)
                    showError("Нет подключения к серверу")
                }
            })
    }

    private fun showLoading(show: Boolean) {
        if (show) {
            binding.progressBar.visibility = View.VISIBLE
        } else {
            binding.progressBar.visibility = View.GONE
        }
    }

    private fun showError(message: String) {
        binding.tvError.text = message
        binding.tvError.visibility = View.VISIBLE
        binding.tvEmptyToday.visibility = View.GONE
        binding.rvTodaySlots.visibility = View.GONE
    }

    private fun hideErrors() {
        binding.tvError.visibility = View.GONE
    }

    override fun onResume() {
        super.onResume()
        loadAllData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}