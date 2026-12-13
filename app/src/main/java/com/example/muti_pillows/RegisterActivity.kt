package com.example.muti_pillows

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.muti_pillows.dataApi.SupabaseApiClient
import com.example.muti_pillows.dataModel.UserModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etName = findViewById<TextInputEditText>(R.id.etName)
        val etPhone = findViewById<TextInputEditText>(R.id.etPhone)
        val etUsername = findViewById<TextInputEditText>(R.id.etUsername)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnSubmitRegister = findViewById<MaterialButton>(R.id.btnSubmitRegister)

        btnSubmitRegister?.setOnClickListener {
            val name = etName?.text.toString().trim()
            val phone = etPhone?.text.toString().trim()
            val username = etUsername?.text.toString().trim()
            val password = etPassword?.text.toString().trim()

            if (name.isEmpty() || phone.isEmpty() || username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Harap isi semua kolom formulir!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnSubmitRegister.isEnabled = false
            btnSubmitRegister.text = "Menyimpan..."

            val newUser = UserModel(
                nama = name,
                email = username,
                password = password,
                no_hp = phone
            )

            lifecycleScope.launch {
                try {
                    val response = SupabaseApiClient.apiService.registerUser(newUser)
                    if (response.isSuccessful) {
                        saveLocalAndProceed(name, phone, username, password, "Registrasi berhasil tersimpan ke Supabase!")
                    } else {
                        btnSubmitRegister.isEnabled = true
                        btnSubmitRegister.text = "Daftar"
                        Toast.makeText(
                            this@RegisterActivity,
                            "Gagal daftar (${response.code()}): Username sudah terdaftar",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } catch (e: Exception) {
                    // Tetap simpan ke SharedPreferences lokal agar aplikasi bisa lanjut saat offline
                    saveLocalAndProceed(name, phone, username, password, "Registrasi berhasil disimpan secara lokal!")
                }
            }
        }
    }

    private fun saveLocalAndProceed(
        name: String,
        phone: String,
        username: String,
        password: String,
        message: String
    ) {
        val sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        sharedPref.edit()
            .putString("reg_name", name)
            .putString("reg_phone", phone)
            .putString("reg_username", username)
            .putString("reg_password", password)
            .apply()

        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

        val intent = Intent(this, OtpVerificationActivity::class.java)
        intent.putExtra("EXTRA_NAME", name)
        intent.putExtra("EXTRA_PHONE", phone)
        intent.putExtra("EXTRA_USERNAME", username)
        intent.putExtra("EXTRA_PASSWORD", password)
        startActivity(intent)
        finish()
    }
}