package com.example.muti_pillows

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etUsername = findViewById<TextInputEditText>(R.id.etUsername)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin = findViewById<MaterialButton>(R.id.btnLogin)
        val tvRegister = findViewById<TextView>(R.id.tvRegister)

        // Buka halaman registrasi
        tvRegister?.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        btnLogin?.setOnClickListener {
            val username = etUsername?.text.toString().trim()
            val password = etPassword?.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Isi Username dan Password terlebih dahulu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE)
            val regUsername = sharedPref.getString("reg_username", null)
            val regPassword = sharedPref.getString("reg_password", null)

            // Cek apakah sudah pernah daftar akun dan cocok dengan username yang dimasukkan
            if (regUsername.isNullOrEmpty() || username != regUsername) {
                Toast.makeText(
                    this,
                    "Akun belum terdaftar! Silakan daftar akun terlebih dahulu.",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            // Cek kecocokan password
            if (password != regPassword) {
                Toast.makeText(this, "Password salah!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Login valid
            sharedPref.edit()
                .putBoolean("isLogin", true)
                .putString("username", username)
                .apply()

            Toast.makeText(this, "Login Berhasil! Selamat datang, $username", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}