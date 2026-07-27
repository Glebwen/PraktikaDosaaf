package com.example.dosaafinstructor.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.dosaafinstructor.data.models.InstructorData
import com.example.dosaafinstructor.data.models.LoginRequest
import com.example.dosaafinstructor.data.models.LoginResponse
import com.example.dosaafinstructor.data.network.ApiClient
import com.example.dosaafinstructor.databinding.ActivityLoginBinding
import com.example.dosaafinstructor.ui.main.MainActivity
import com.example.dosaafinstructor.utils.TokenManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tokenManager = TokenManager(this)

        // Если уже авторизован - сразу переходим в MainActivity
        if (tokenManager.isLoggedIn()) {
            goToMain()
            return
        }

        setupLoginButton()
    }

    private fun setupLoginButton() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etLogin.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            performLogin(email, password)
        }
    }

    private fun performLogin(email: String, password: String) {
        binding.btnLogin.isEnabled = false
        binding.btnLogin.text = "Вход..."

        ApiClient.apiService.login(LoginRequest(email, password))
            .enqueue(object : Callback<LoginResponse> {
                override fun onResponse(
                    call: Call<LoginResponse>,
                    response: Response<LoginResponse>
                ) {
                    binding.btnLogin.isEnabled = true
                    binding.btnLogin.text = "Войти"

                    if (response.isSuccessful && response.body()?.success == true) {
                        val data = response.body()?.data
                        if (data != null) {
                            // Создаем InstructorData из InstructorProfile
                            val instructorData = InstructorData(
                                id = data.instructor.id,
                                full_name = data.instructor.full_name,
                                email = data.instructor.email
                            )

                            // Сохраняем токен
                            tokenManager.saveToken(data.token)
                            tokenManager.saveInstructor(instructorData)

                            Toast.makeText(
                                this@LoginActivity,
                                "Добро пожаловать, ${data.instructor.full_name}!",
                                Toast.LENGTH_LONG
                            ).show()

                            goToMain()
                        }
                    } else {
                        val message = response.body()?.message ?: "Ошибка авторизации"
                        Toast.makeText(this@LoginActivity, message, Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                    binding.btnLogin.isEnabled = true
                    binding.btnLogin.text = "Войти"
                    Toast.makeText(
                        this@LoginActivity,
                        "Ошибка сети: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    private fun goToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}