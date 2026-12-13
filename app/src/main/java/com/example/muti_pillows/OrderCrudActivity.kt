package com.example.muti_pillows

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.muti_pillows.dataApi.SupabaseApiClient
import com.example.muti_pillows.dataModel.OrderModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class OrderCrudActivity : AppCompatActivity() {

    private lateinit var orderAdapter: OrderAdapter
    private lateinit var tvOrderCount: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_crud)

        val btnBackOrder = findViewById<ImageView>(R.id.btnBackOrder)
        val btnAddOrder = findViewById<MaterialButton>(R.id.btnAddOrder)
        val rvOrders = findViewById<RecyclerView>(R.id.rvOrders)
        tvOrderCount = findViewById(R.id.tvOrderCount)

        btnBackOrder.setOnClickListener { finish() }

        orderAdapter = OrderAdapter(
            orderList = emptyList(),
            onStatusClick = { order -> showStatusDialog(order) },
            onDeleteClick = { order -> confirmDeleteOrder(order) }
        )
        rvOrders.layoutManager = LinearLayoutManager(this)
        rvOrders.adapter = orderAdapter

        btnAddOrder.setOnClickListener { showManualOrderDialog() }

        loadOrders()
    }

    override fun onResume() {
        super.onResume()
        refreshList(AppDataRepository.orderList)
    }

    private fun refreshList(list: List<OrderModel>) {
        orderAdapter.updateData(list.toList())
        tvOrderCount.text = "Daftar Pesanan Masuk (${list.size})"
    }

    private fun loadOrders() {
        refreshList(AppDataRepository.orderList)
        lifecycleScope.launch {
            try {
                val data = SupabaseApiClient.apiService.getOrders()
                if (data.isNotEmpty()) {
                    AppDataRepository.orderList.clear()
                    AppDataRepository.orderList.addAll(data)
                    refreshList(AppDataRepository.orderList)
                }
            } catch (_: Exception) { }
        }
    }

    private fun showStatusDialog(order: OrderModel) {
        val statusOptions = arrayOf(
            "Sedang Dibuat di Dapur",
            "Pesanan Sudah Diantar ke Meja",
            "Pesanan Sudah Dibayar & Selesai"
        )

        AlertDialog.Builder(this)
            .setTitle("Update Status: ${order.nama_pemesan}")
            .setItems(statusOptions) { _, which ->
                val chosenStatus = statusOptions[which]
                val currentNote = order.catatan ?: "-"
                val cleanNote = currentNote.replace(Regex("^\\[.*?]\\s*"), "")
                val updatedOrder = OrderModel(
                    id = order.id,
                    nama_pemesan = order.nama_pemesan,
                    menu_pilihan = order.menu_pilihan,
                    jumlah = order.jumlah,
                    catatan = "[$chosenStatus] $cleanNote"
                )

                val idx = AppDataRepository.orderList.indexOfFirst { it.id == order.id }
                if (idx != -1) AppDataRepository.orderList[idx] = updatedOrder
                refreshList(AppDataRepository.orderList)

                lifecycleScope.launch {
                    try {
                        SupabaseApiClient.apiService.updateOrder("eq.${order.id}", updatedOrder)
                    } catch (_: Exception) { }
                }

                Toast.makeText(
                    this,
                    "Notif Terkirim: $chosenStatus (${order.nama_pemesan})",
                    Toast.LENGTH_LONG
                ).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showManualOrderDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_form_order, null)
        val etCustomer = dialogView.findViewById<TextInputEditText>(R.id.etOrderCustomer)
        val etMenu = dialogView.findViewById<TextInputEditText>(R.id.etOrderMenu)
        val etQty = dialogView.findViewById<TextInputEditText>(R.id.etOrderQty)
        val etNote = dialogView.findViewById<TextInputEditText>(R.id.etOrderNote)

        AlertDialog.Builder(this)
            .setTitle("Tambah Pesanan Manual (Kasir)")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val customer = etCustomer.text.toString().trim()
                val menu = etMenu.text.toString().trim()
                val qtyStr = etQty.text.toString().trim()
                val note = etNote.text.toString().trim().ifEmpty { "-" }

                if (customer.isEmpty() || menu.isEmpty() || qtyStr.isEmpty()) {
                    Toast.makeText(this, "Pemesan, menu, dan jumlah wajib diisi!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val payload = OrderModel(
                    id = System.currentTimeMillis(),
                    nama_pemesan = customer,
                    menu_pilihan = menu,
                    jumlah = qtyStr.toIntOrNull() ?: 1,
                    catatan = "[Sedang Dibuat] $note"
                )

                AppDataRepository.orderList.add(0, payload)
                refreshList(AppDataRepository.orderList)
                lifecycleScope.launch {
                    try { SupabaseApiClient.apiService.createOrder(payload) } catch (_: Exception) { }
                }
                Toast.makeText(this, "Pesanan ditambahkan!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun confirmDeleteOrder(order: OrderModel) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Pesanan")
            .setMessage("Hapus pesanan atas nama '${order.nama_pemesan}'?")
            .setPositiveButton("Hapus") { _, _ ->
                AppDataRepository.orderList.removeAll { it.id == order.id }
                refreshList(AppDataRepository.orderList)
                lifecycleScope.launch {
                    try { SupabaseApiClient.apiService.deleteOrder("eq.${order.id}") } catch (_: Exception) { }
                }
                Toast.makeText(this, "Pesanan dihapus!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}