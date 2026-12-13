package com.example.muti_pillows

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.muti_pillows.dataApi.SupabaseApiClient
import com.example.muti_pillows.dataModel.OrderModel
import com.example.muti_pillows.databinding.ActivityQrOrderBinding
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.launch

class QrOrderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQrOrderBinding
    private var nomorMeja: String = "Belum di-scan"
    private var isQrGenerated: Boolean = false

    private val scanTableLauncher = registerForActivityResult(ScanContract()) { result ->
        if (result.contents != null) {
            nomorMeja = result.contents
            binding.tvTableStatus.text = "Nomor Meja: $nomorMeja"
            Toast.makeText(this, "Berhasil scan $nomorMeja", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Scan QR meja dibatalkan", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQrOrderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackQr.setOnClickListener { finish() }

        // Otomatis isi Nomor Meja & Detail Pesanan jika baru selesai pesan dari tab Menu
        val lastPref = getSharedPreferences("LastOrderPref", MODE_PRIVATE)
        val extraTable = intent.getStringExtra("EXTRA_TABLE") ?: lastPref.getString("last_table", "")
        val extraDetail = intent.getStringExtra("EXTRA_DETAIL") ?: lastPref.getString("last_detail", "")

        if (!extraTable.isNullOrEmpty()) {
            nomorMeja = extraTable
            binding.tvTableStatus.text = "Nomor Meja: $nomorMeja"
        }
        if (!extraDetail.isNullOrEmpty()) {
            binding.etOrderReceipt.setText(extraDetail)
        } else {
            loadLatestOrderForReceipt()
        }

        binding.btnScanTableQr.setOnClickListener {
            val options = ScanOptions().apply {
                setPrompt("Arahkan kamera ke QR Code Meja Niki Eco 602")
                setBeepEnabled(true)
                setOrientationLocked(false)
            }
            scanTableLauncher.launch(options)
        }

        binding.btnGenerateReceiptQr.setOnClickListener {
            val detailPesanan = binding.etOrderReceipt.text.toString().trim()
            if (detailPesanan.isEmpty()) {
                Toast.makeText(this, "Isi detail pesanan terlebih dahulu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val isiStrukQr = "NIKI ECO 602\nMeja: $nomorMeja\n$detailPesanan"
            try {
                val encoder = BarcodeEncoder()
                val bitmap = encoder.encodeBitmap(isiStrukQr, BarcodeFormat.QR_CODE, 500, 500)
                binding.ivReceiptQr.setImageBitmap(bitmap)
                isQrGenerated = true
                Toast.makeText(this, "QR Struk Pembayaran siap di-scan kasir!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Gagal membuat QR: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnConfirmQrPaid.setOnClickListener {
            if (!isQrGenerated) {
                Toast.makeText(
                    this,
                    "Klik '2. Generate QR Struk Pembayaran' terlebih dahulu!",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            // Perbarui status pesanan terakhir menjadi Sudah Bayar QR
            if (AppDataRepository.orderList.isNotEmpty()) {
                val latest = AppDataRepository.orderList[0]
                val cleanNote = (latest.catatan ?: "-").replace(Regex("^\\[.*?]\\s*"), "")
                AppDataRepository.orderList[0] = OrderModel(
                    id = latest.id,
                    nama_pemesan = latest.nama_pemesan,
                    menu_pilihan = latest.menu_pilihan,
                    jumlah = latest.jumlah,
                    catatan = "[Sudah Bayar QR - Menunggu Diantar] $cleanNote"
                )
            }

            AlertDialog.Builder(this)
                .setTitle("Pembayaran QR Berhasil")
                .setMessage("Terima kasih! Pesanan untuk $nomorMeja sedang dibuat dan akan segera diantar ke meja Anda.")
                .setPositiveButton("Selesai") { _, _ ->
                    finish()
                }
                .setCancelable(false)
                .show()
        }
    }

    private fun loadLatestOrderForReceipt() {
        if (AppDataRepository.orderList.isNotEmpty()) {
            val last = AppDataRepository.orderList.first()
            binding.etOrderReceipt.setText(
                "Pemesan: ${last.nama_pemesan} | ${last.menu_pilihan} (${last.jumlah}x)"
            )
            return
        }

        lifecycleScope.launch {
            try {
                val orders = SupabaseApiClient.apiService.getOrders()
                if (orders.isNotEmpty()) {
                    val last = orders.last()
                    binding.etOrderReceipt.setText(
                        "Pemesan: ${last.nama_pemesan} | ${last.menu_pilihan} (${last.jumlah}x)"
                    )
                }
            } catch (_: Exception) {
            }
        }
    }
}