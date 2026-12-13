package com.example.muti_pillows

import android.app.AlertDialog
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class FaqBantuanActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_faq_bantuan)

        findViewById<ImageView>(R.id.btnBackFaq).setOnClickListener { finish() }

        findViewById<MaterialButton>(R.id.btnContactAdminFaq).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Layanan Pelanggan Niki Eco 602")
                .setMessage("WhatsApp Admin: 0812-6020-0602\nEmail: cs@nikieco602.id\nJam Layanan: 10.00 - 22.00 WIB")
                .setPositiveButton("Tutup", null)
                .show()
        }
    }
}