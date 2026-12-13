package com.example.muti_pillows

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.muti_pillows.dataApi.SupabaseApiClient
import com.example.muti_pillows.dataModel.OrderModel
import kotlinx.coroutines.launch

class OrderHistoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_history)

        val btnBackHistory = findViewById<ImageView>(R.id.btnBackHistory)
        val tvHistorySummary = findViewById<TextView>(R.id.tvHistorySummary)

        btnBackHistory?.setOnClickListener { finish() }

        // Tampilkan langsung data pesanan dari AppDataRepository agar tidak pernah error saat offline
        renderHistory(tvHistorySummary, AppDataRepository.orderList)

        lifecycleScope.launch {
            try {
                val data = SupabaseApiClient.apiService.getOrders()
                if (data.isNotEmpty()) {
                    renderHistory(tvHistorySummary, data)
                }
            } catch (_: Exception) {
                // Tetap gunakan data dari AppDataRepository tanpa menampilkan pesan error merah
            }
        }
    }

    private fun renderHistory(tvSummary: TextView?, orders: List<OrderModel>) {
        if (orders.isEmpty()) {
            tvSummary?.text = "Belum ada riwayat pesanan."
            return
        }

        val builder = StringBuilder()
        builder.append("Total Riwayat Pesanan: ${orders.size} transaksi\n\n")
        orders.forEachIndexed { index, order ->
            builder.append("${index + 1}. ${order.menu_pilihan} (${order.jumlah} porsi)\n")
            builder.append("   Pemesan: ${order.nama_pemesan}\n")
            builder.append("   Catatan: ${order.catatan}\n")
            builder.append("   Status: Selesai / Diproses\n\n")
        }
        tvSummary?.text = builder.toString().trim()
    }
}