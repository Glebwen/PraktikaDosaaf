package com.example.dosaafinstructor.ui.students

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dosaafinstructor.data.models.StudentsResponse
import com.example.dosaafinstructor.data.network.ApiClient
import com.example.dosaafinstructor.databinding.FragmentStudentsBinding
import com.example.dosaafinstructor.utils.TokenManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class StudentsFragment : Fragment() {

    private var _binding: FragmentStudentsBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: StudentAdapter
    private lateinit var tokenManager: TokenManager
    private lateinit var viewModel: StudentsViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStudentsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tokenManager = TokenManager(requireContext())
        viewModel = ViewModelProvider(this)[StudentsViewModel::class.java]

        setupRecyclerView()
        loadStudentsFromApi()
    }

    private fun setupRecyclerView() {
        adapter = StudentAdapter(emptyList())
        binding.rvStudents.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@StudentsFragment.adapter
        }
    }

    private fun loadStudentsFromApi() {
        val token = tokenManager.getToken()
        if (token == null) {
            showError("Ошибка авторизации")
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.tvStudentsCount.text = "Загрузка..."
        binding.tvError.visibility = View.GONE

        ApiClient.apiService.getStudents("Bearer $token")
            .enqueue(object : Callback<StudentsResponse> {
                override fun onResponse(
                    call: Call<StudentsResponse>,
                    response: Response<StudentsResponse>
                ) {
                    binding.progressBar.visibility = View.GONE

                    if (response.isSuccessful && response.body()?.success == true) {
                        val students = response.body()?.data ?: emptyList()
                        viewModel.setStudents(students)
                        adapter.updateData(students)
                        binding.tvStudentsCount.text = "Всего: ${students.size} курсантов"
                    } else {
                        when (response.code()) {
                            401 -> showError("Сессия истекла. Войдите заново.")
                            else -> showError("Ошибка загрузки: ${response.code()}")
                        }
                    }
                }

                override fun onFailure(call: Call<StudentsResponse>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                    showError("Нет подключения к серверу: ${t.message}")
                }
            })
    }

    private fun showError(message: String) {
        binding.tvError.text = message
        binding.tvError.visibility = View.VISIBLE
        binding.rvStudents.visibility = View.GONE
        binding.tvStudentsCount.text = "Ошибка"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}