package com.example.muti_pillows

import android.os.Bundle
import android.widget.ImageView
import android.widget.ListView
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class OutletLocationActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_outlet_location)

        findViewById<ImageView>(R.id.btnBackOutlet).setOnClickListener { finish() }

        val lvOutlets = findViewById<ListView>(R.id.lvOutlets)
        val daftarCabang = listOf(
            mapOf(
                "nama" to "1. Niki Eco 602 Pusat",
                "alamat" to "Jl. Sudirman No. 12, Pekanbaru",
                "jam" to "Buka: 10.00 - 22.00 WIB • Tersedia QR Meja"
            ),
            mapOf(
                "nama" to "2. Niki Eco 602 Panam",
                "alamat" to "Jl. HR Soebrantas Km. 11, Panam",
                "jam" to "Buka: 11.00 - 23.00 WIB • Dine-In & Take Away"
            ),
            mapOf(
                "nama" to "3. Niki Eco 602 Marpoyan",
                "alamat" to "Jl. Kaharuddin Nasution No. 88",
                "jam" to "Buka: 10.00 - 22.00 WIB • Tersedia QR Meja"
            ),
            mapOf(
                "nama" to "4. Niki Eco 602 Gobah",
                "alamat" to "Jl. Pattimura No. 45, Gobah",
                "jam" to "Buka: 11.00 - 22.00 WIB • Dine-In & Take Away"
            ),
            mapOf(
                "nama" to "5. Niki Eco 602 Rumbai",
                "alamat" to "Jl. Umban Sari No. 602, Rumbai",
                "jam" to "Buka: 10.30 - 21.30 WIB • Dekat Kampus PCR"
            )
        )

        val adapter = SimpleAdapter(
            this,
            daftarCabang,
            R.layout.item_outlet_branch,
            arrayOf("nama", "alamat", "jam"),
            intArrayOf(R.id.tvBranchName, R.id.tvBranchAddress, R.id.tvBranchHours)
        )
        lvOutlets.adapter = adapter

        lvOutlets.setOnItemClickListener { _, _, position, _ ->
            val cabang = daftarCabang[position]
            Toast.makeText(this, "Cabang dipilih: ${cabang["nama"]}", Toast.LENGTH_SHORT).show()
        }
    }
}