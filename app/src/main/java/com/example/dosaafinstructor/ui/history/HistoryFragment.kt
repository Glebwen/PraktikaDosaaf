package com.example.dosaafinstructor.ui.history

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dosaafinstructor.data.models.HistoryResponse
import com.example.dosaafinstructor.data.models.StudentsResponse
import com.example.dosaafinstructor.data.network.ApiClient
import com.example.dosaafinstructor.databinding.FragmentHistoryBinding
import com.example.dosaafinstructor.utils.TokenManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: HistoryViewModel
    private lateinit var adapter: HistoryAdapter
    private lateinit var tokenManager: TokenManager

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

        tokenManager = TokenManager(requireContext())
        viewModel = ViewModelProvider(this)[HistoryViewModel::class.java]

        setupRecyclerView()
        setupFilterButtons()
        loadData()
    }

    private fun setupRecyclerView() {
        adapter = HistoryAdapter(emptyList())
        binding.rvHistory.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@HistoryFragment.adapter
        }
    }

    private fun setupFilterButtons() {
        binding.btnFilterStudent.setOnClickListener {
            showStudentFilterDialog()
        }

        binding.btnFilterDate.setOnClickListener {
            showDateFilterDialog()
        }

        binding.btnClearFilters.setOnClickListener {
            viewModel.clearFilters()
            updateFilterLabels()
            Toast.makeText(requireContext(), "Фильтры сброшены", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadData() {
        val token = tokenManager.getToken()
        if (token == null) {
            showError("Ошибка авторизации")
            return
        }

        viewModel.setLoading(true)
        viewModel.clearError()
        binding.progressBar.visibility = View.VISIBLE
        binding.tvError.visibility = View.GONE

        // Загружаем студентов
        loadStudents(token)

        // Загружаем историю
        loadHistory(token)
    }

    private fun loadStudents(token: String) {
        ApiClient.apiService.getStudents("Bearer $token")
            .enqueue(object : Callback<StudentsResponse> {
                override fun onResponse(
                    call: Call<StudentsResponse>,
                    response: Response<StudentsResponse>
                ) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        val students = response.body()?.data ?: emptyList()
                        viewModel.setStudents(students)
                    }
                }

                override fun onFailure(call: Call<StudentsResponse>, t: Throwable) {
                    // Не показываем ошибку, просто загружаем историю
                }
            })
    }

    private fun loadHistory(token: String) {
        ApiClient.apiService.getHistory("Bearer $token")
            .enqueue(object : Callback<HistoryResponse> {
                override fun onResponse(
                    call: Call<HistoryResponse>,
                    response: Response<HistoryResponse>
                ) {
                    viewModel.setLoading(false)
                    binding.progressBar.visibility = View.GONE

                    if (response.isSuccessful && response.body()?.success == true) {
                        val items = response.body()?.data ?: emptyList()
                        viewModel.setHistoryItems(items)
                        adapter.updateData(items)
                        binding.tvTotalCount.text = "Всего: ${items.size}"

                        if (items.isEmpty()) {
                            binding.rvHistory.visibility = View.GONE
                            binding.tvEmpty.visibility = View.VISIBLE
                            binding.tvEmpty.text = "Нет записей в истории"
                        } else {
                            binding.rvHistory.visibility = View.VISIBLE
                            binding.tvEmpty.visibility = View.GONE
                        }
                    } else {
                        when (response.code()) {
                            401 -> showError("Сессия истекла. Войдите заново.")
                            else -> showError("Ошибка загрузки: ${response.code()}")
                        }
                    }
                }

                override fun onFailure(call: Call<HistoryResponse>, t: Throwable) {
                    viewModel.setLoading(false)
                    binding.progressBar.visibility = View.GONE
                    showError("Нет подключения к серверу: ${t.message}")
                }
            })
    }

    private fun showError(message: String) {
        binding.tvError.text = message
        binding.tvError.visibility = View.VISIBLE
        binding.rvHistory.visibility = View.GONE
        binding.tvEmpty.visibility = View.GONE
    }

    private fun showStudentFilterDialog() {
        val students = viewModel.getAvailableStudents()
        if (students.isEmpty()) {
            Toast.makeText(requireContext(), "Нет студентов для фильтрации", Toast.LENGTH_SHORT).show()
            return
        }

        val studentNames = students.map { it.full_name }.toTypedArray()
        val studentIds = students.map { it.id }.toIntArray()

        AlertDialog.Builder(requireContext())
            .setTitle("Выберите курсанта")
            .setItems(studentNames) { _, which ->
                val student = students[which]
                viewModel.filterByStudent(student.id)
                updateFilterLabels()
                Toast.makeText(requireContext(), "Фильтр по: ${student.full_name}", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showDateFilterDialog() {
        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        val calendar = Calendar.getInstance()

        // Создаем список дат за последние 30 дней
        val dates = mutableListOf<String>()
        for (i in 0 until 30) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            dates.add(dateFormat.format(calendar.time))
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Выберите дату")
            .setItems(dates.toTypedArray()) { _, which ->
                val selectedDate = dates[which]
                viewModel.filterByDate(selectedDate)
                updateFilterLabels()
                Toast.makeText(requireContext(), "Фильтр по дате: $selectedDate", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun updateFilterLabels() {
        // Наблюдаем за изменениями в адаптере
        viewModel.filteredItems.observe(viewLifecycleOwner) { items ->
            adapter.updateData(items)
            binding.tvTotalCount.text = "Всего: ${items.size}"

            if (items.isEmpty()) {
                binding.rvHistory.visibility = View.GONE
                binding.tvEmpty.visibility = View.VISIBLE
                binding.tvEmpty.text = "Нет записей по выбранным фильтрам"
            } else {
                binding.rvHistory.visibility = View.VISIBLE
                binding.tvEmpty.visibility = View.GONE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}