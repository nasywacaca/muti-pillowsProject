package com.example.muti_pillows

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.ImageView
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_crud)

        val btnBackOrder = findViewById<ImageView>(R.id.btnBackOrder)
        val btnAddOrder = findViewById<MaterialButton>(R.id.btnAddOrder)
        val btnQrStrukOrder = findViewById<MaterialButton>(R.id.btnQrStrukOrder)
        val rvOrders = findViewById<RecyclerView>(R.id.rvOrders)

        btnBackOrder.setOnClickListener {
            finish()
        }

        btnQrStrukOrder.setOnClickListener {
            startActivity(Intent(this, QrOrderActivity::class.java))
        }

        orderAdapter = OrderAdapter(
            orderList = emptyList(),
            onEditClick = { order -> showOrderDialog(order) },
            onDeleteClick = { order -> confirmDeleteOrder(order) }
        )
        rvOrders.layoutManager = LinearLayoutManager(this)
        rvOrders.adapter = orderAdapter

        btnAddOrder.setOnClickListener {
            showOrderDialog(null)
        }

        loadOrders()
    }

    private fun loadOrders() {
        lifecycleScope.launch {
            try {
                val data = SupabaseApiClient.apiService.getOrders()
                orderAdapter.updateData(data)
            } catch (e: Exception) {
                Toast.makeText(this@OrderCrudActivity, "Gagal muat pesanan: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showOrderDialog(existingOrder: OrderModel?) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_form_order, null)
        val etCustomer = dialogView.findViewById<TextInputEditText>(R.id.etOrderCustomer)
        val etMenu = dialogView.findViewById<TextInputEditText>(R.id.etOrderMenu)
        val etQty = dialogView.findViewById<TextInputEditText>(R.id.etOrderQty)
        val etNote = dialogView.findViewById<TextInputEditText>(R.id.etOrderNote)

        if (existingOrder != null) {
            etCustomer.setText(existingOrder.nama_pemesan)
            etMenu.setText(existingOrder.menu_pilihan)
            etQty.setText(existingOrder.jumlah.toString())
            etNote.setText(existingOrder.catatan)
        }

        val title = if (existingOrder == null) "Tambah Pesanan" else "Edit Pesanan"
        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val customer = etCustomer.text.toString().trim()
                val menu = etMenu.text.toString().trim()
                val qtyStr = etQty.text.toString().trim()
                val note = etNote.text.toString().trim()

                if (customer.isEmpty() || menu.isEmpty() || qtyStr.isEmpty()) {
                    Toast.makeText(this, "Pemesan, menu, dan jumlah wajib diisi!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val payload = OrderModel(
                    nama_pemesan = customer,
                    menu_pilihan = menu,
                    jumlah = qtyStr.toIntOrNull() ?: 1,
                    catatan = note
                )

                if (existingOrder == null) {
                    createOrder(payload)
                } else {
                    updateOrder(existingOrder.id!!, payload)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun createOrder(order: OrderModel) {
        lifecycleScope.launch {
            try {
                val res = SupabaseApiClient.apiService.createOrder(order)
                if (res.isSuccessful) {
                    Toast.makeText(this@OrderCrudActivity, "Pesanan ditambahkan!", Toast.LENGTH_SHORT).show()
                    loadOrders()
                }
            } catch (e: Exception) {
                Toast.makeText(this@OrderCrudActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateOrder(id: Long, order: OrderModel) {
        lifecycleScope.launch {
            try {
                val res = SupabaseApiClient.apiService.updateOrder("eq.$id", order)
                if (res.isSuccessful) {
                    Toast.makeText(this@OrderCrudActivity, "Pesanan diperbarui!", Toast.LENGTH_SHORT).show()
                    loadOrders()
                }
            } catch (e: Exception) {
                Toast.makeText(this@OrderCrudActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun confirmDeleteOrder(order: OrderModel) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Pesanan")
            .setMessage("Hapus pesanan atas nama '${order.nama_pemesan}'?")
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val res = SupabaseApiClient.apiService.deleteOrder("eq.${order.id}")
                        if (res.isSuccessful) {
                            Toast.makeText(this@OrderCrudActivity, "Pesanan dihapus!", Toast.LENGTH_SHORT).show()
                            loadOrders()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(this@OrderCrudActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}