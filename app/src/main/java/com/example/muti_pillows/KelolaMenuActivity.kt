package com.example.muti_pillows

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.muti_pillows.dataApi.SupabaseApiClient
import com.example.muti_pillows.dataModel.MenuModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class KelolaMenuActivity : AppCompatActivity() {

    private lateinit var menuAdapter: MenuSupabaseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kelola_menu)

        findViewById<ImageView>(R.id.btnBackKelolaMenu).setOnClickListener { finish() }

        val rvMenu = findViewById<RecyclerView>(R.id.rvKelolaMenu)
        menuAdapter = MenuSupabaseAdapter(
            menuList = emptyList(),
            onEditClick = { menu -> showMenuFormDialog(menu) },
            onDeleteClick = { menu -> confirmDeleteMenu(menu) }
        )
        rvMenu.layoutManager = LinearLayoutManager(this)
        rvMenu.adapter = menuAdapter

        findViewById<MaterialButton>(R.id.btnAddMenuAdmin).setOnClickListener {
            showMenuFormDialog(null)
        }

        loadMenus()
    }

    private fun loadMenus() {
        menuAdapter.updateData(AppDataRepository.menuList.toList())
        lifecycleScope.launch {
            try {
                val data = SupabaseApiClient.apiService.getMenus()
                if (data.isNotEmpty()) {
                    AppDataRepository.menuList.clear()
                    AppDataRepository.menuList.addAll(data)
                    menuAdapter.updateData(AppDataRepository.menuList.toList())
                }
            } catch (_: Exception) { }
        }
    }

    private fun showMenuFormDialog(existingMenu: MenuModel?) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_form_menu, null)
        val etNama = dialogView.findViewById<TextInputEditText>(R.id.etInputNamaMenu)
        val etHarga = dialogView.findViewById<TextInputEditText>(R.id.etInputHargaMenu)
        val etKategori = dialogView.findViewById<TextInputEditText>(R.id.etInputKategoriMenu)

        if (existingMenu != null) {
            etNama.setText(existingMenu.nama_menu)
            etHarga.setText(existingMenu.harga.toString())
            etKategori.setText(existingMenu.kategori)
        }

        val title = if (existingMenu == null) "Tambah Menu Baru" else "Edit Menu"
        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val nama = etNama.text.toString().trim()
                val hargaStr = etHarga.text.toString().trim()
                val kategori = etKategori.text.toString().trim().ifEmpty { "Mie Ayam" }

                if (nama.isEmpty() || hargaStr.isEmpty()) {
                    Toast.makeText(this, "Nama dan harga wajib diisi!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val payload = MenuModel(
                    id = existingMenu?.id ?: System.currentTimeMillis(),
                    nama_menu = nama,
                    harga = hargaStr.toIntOrNull() ?: 0,
                    kategori = kategori
                )

                if (existingMenu == null) {
                    AppDataRepository.menuList.add(0, payload)
                    menuAdapter.updateData(AppDataRepository.menuList.toList())
                    lifecycleScope.launch {
                        try { SupabaseApiClient.apiService.createMenu(payload) } catch (_: Exception) { }
                    }
                    Toast.makeText(this, "Menu baru ditambahkan!", Toast.LENGTH_SHORT).show()
                } else {
                    val idx = AppDataRepository.menuList.indexOfFirst { it.id == existingMenu.id }
                    if (idx != -1) AppDataRepository.menuList[idx] = payload
                    menuAdapter.updateData(AppDataRepository.menuList.toList())
                    lifecycleScope.launch {
                        try { SupabaseApiClient.apiService.updateMenu("eq.${existingMenu.id}", payload) } catch (_: Exception) { }
                    }
                    Toast.makeText(this, "Menu diperbarui!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun confirmDeleteMenu(menu: MenuModel) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Menu")
            .setMessage("Yakin ingin menghapus '${menu.nama_menu}'?")
            .setPositiveButton("Hapus") { _, _ ->
                AppDataRepository.menuList.removeAll { it.id == menu.id }
                menuAdapter.updateData(AppDataRepository.menuList.toList())
                lifecycleScope.launch {
                    try { SupabaseApiClient.apiService.deleteMenu("eq.${menu.id}") } catch (_: Exception) { }
                }
                Toast.makeText(this, "Menu dihapus!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}