package com.example.dosaafinstructor.ui.main

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import com.example.dosaafinstructor.R
import com.example.dosaafinstructor.databinding.ActivityMainBinding
import com.example.dosaafinstructor.ui.auth.LoginActivity

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBottomNavigation()

        // Проверяем авторизацию
        if (!isUserLoggedIn()) {
            showLoginScreen()
        }
    }

    private fun setupBottomNavigation() {
        val navController = findNavController(R.id.nav_host_fragment)
        binding.bottomNavigation.setupWithNavController(navController)
    }

    private fun isUserLoggedIn(): Boolean {
        // Проверка токена в SharedPreferences
        val sharedPref = getSharedPreferences("app_prefs", MODE_PRIVATE)
        return sharedPref.getString("auth_token", null) != null
    }

    private fun showLoginScreen() {
        // Показываем экран логина
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}