package com.example.dosaafinstructor.ui.vehicles

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dosaafinstructor.data.models.VehiclesResponse
import com.example.dosaafinstructor.data.network.ApiClient
import com.example.dosaafinstructor.databinding.FragmentVehiclesBinding
import com.example.dosaafinstructor.utils.TokenManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class VehiclesFragment : Fragment() {

    private var _binding: FragmentVehiclesBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: VehicleAdapter
    private lateinit var tokenManager: TokenManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVehiclesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tokenManager = TokenManager(requireContext())

        setupRecyclerView()
        loadVehicles()
    }

    private fun setupRecyclerView() {
        adapter = VehicleAdapter(emptyList())
        binding.rvVehicles.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@VehiclesFragment.adapter
        }
    }

    private fun loadVehicles() {
        val token = tokenManager.getToken()
        if (token == null) {
            Toast.makeText(requireContext(), "Ошибка авторизации", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE

        ApiClient.apiService.getVehicles("Bearer $token")
            .enqueue(object : Callback<VehiclesResponse> {
                override fun onResponse(
                    call: Call<VehiclesResponse>,
                    response: Response<VehiclesResponse>
                ) {
                    binding.progressBar.visibility = View.GONE

                    if (response.isSuccessful && response.body()?.success == true) {
                        val vehicles = response.body()?.data ?: emptyList()
                        adapter.updateData(vehicles)

                        if (vehicles.isEmpty()) {
                            binding.rvVehicles.visibility = View.GONE
                            binding.tvEmpty.visibility = View.VISIBLE
                            binding.tvEmpty.text = "У вас нет автомобилей"
                        } else {
                            binding.rvVehicles.visibility = View.VISIBLE
                            binding.tvEmpty.visibility = View.GONE
                        }
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Ошибка загрузки: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<VehiclesResponse>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(
                        requireContext(),
                        "Ошибка сети: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun showError(message: String) {
        binding.tvError.text = message
        binding.tvError.visibility = View.VISIBLE
        binding.rvVehicles.visibility = View.GONE
    }
}