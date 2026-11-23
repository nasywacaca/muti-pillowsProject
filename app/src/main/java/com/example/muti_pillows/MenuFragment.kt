package com.example.muti_pillows

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.muti_pillows.dataApi.SupabaseApiClient
import com.example.muti_pillows.dataModel.MenuModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class MenuFragment : Fragment() {

    private lateinit var menuAdapter: MenuSupabaseAdapter
    private var fullMenuList: List<MenuModel> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_menu, container, false)

        val etSearchMenu = view.findViewById<TextInputEditText>(R.id.etSearchMenu)
        val rvMenu = view.findViewById<RecyclerView>(R.id.rvMenu)
        val btnAddMenu = view.findViewById<MaterialButton>(R.id.btnAddMenu)
        val btnOpenOrders = view.findViewById<MaterialButton>(R.id.btnOpenOrders)

        menuAdapter = MenuSupabaseAdapter(
            menuList = emptyList(),
            onEditClick = { menu -> showMenuFormDialog(menu) },
            onDeleteClick = { menu -> confirmDeleteMenu(menu) }
        )
        rvMenu.layoutManager = LinearLayoutManager(requireContext())
        rvMenu.adapter = menuAdapter

        btnAddMenu.setOnClickListener {
            showMenuFormDialog(null)
        }

        btnOpenOrders.setOnClickListener {
            startActivity(Intent(requireContext(), OrderCrudActivity::class.java))
        }

        etSearchMenu?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().trim().lowercase()
                val filtered = fullMenuList.filter {
                    it.nama_menu.lowercase().contains(query)
                }
                menuAdapter.updateData(filtered)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        loadMenusFromSupabase()

        return view
    }

    private fun loadMenusFromSupabase() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val data = SupabaseApiClient.apiService.getMenus()
                fullMenuList = data
                menuAdapter.updateData(data)
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal memuat menu: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showMenuFormDialog(existingMenu: MenuModel?) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_form_menu, null)
        val etNama = dialogView.findViewById<TextInputEditText>(R.id.etInputNamaMenu)
        val etHarga = dialogView.findViewById<TextInputEditText>(R.id.etInputHargaMenu)
        val etKategori = dialogView.findViewById<TextInputEditText>(R.id.etInputKategoriMenu)

        if (existingMenu != null) {
            etNama.setText(existingMenu.nama_menu)
            etHarga.setText(existingMenu.harga.toString())
            etKategori.setText(existingMenu.kategori)
        }

        val title = if (existingMenu == null) "Tambah Menu Baru" else "Edit Menu"
        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val nama = etNama.text.toString().trim()
                val hargaStr = etHarga.text.toString().trim()
                val kategori = etKategori.text.toString().trim().ifEmpty { "Mie Ayam" }

                if (nama.isEmpty() || hargaStr.isEmpty()) {
                    Toast.makeText(requireContext(), "Nama dan harga wajib diisi!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val harga = hargaStr.toIntOrNull() ?: 0
                val payload = MenuModel(nama_menu = nama, harga = harga, kategori = kategori)

                if (existingMenu == null) {
                    createMenuToSupabase(payload)
                } else {
                    updateMenuToSupabase(existingMenu.id!!, payload)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun createMenuToSupabase(menu: MenuModel) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val res = SupabaseApiClient.apiService.createMenu(menu)
                if (res.isSuccessful) {
                    Toast.makeText(requireContext(), "Menu ditambahkan!", Toast.LENGTH_SHORT).show()
                    loadMenusFromSupabase()
                } else {
                    Toast.makeText(requireContext(), "Gagal tambah (${res.code()})", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateMenuToSupabase(id: Long, menu: MenuModel) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val res = SupabaseApiClient.apiService.updateMenu("eq.$id", menu)
                if (res.isSuccessful) {
                    Toast.makeText(requireContext(), "Menu diperbarui!", Toast.LENGTH_SHORT).show()
                    loadMenusFromSupabase()
                } else {
                    Toast.makeText(requireContext(), "Gagal update (${res.code()})", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun confirmDeleteMenu(menu: MenuModel) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Menu")
            .setMessage("Yakin ingin menghapus '${menu.nama_menu}' dari database?")
            .setPositiveButton("Hapus") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val res = SupabaseApiClient.apiService.deleteMenu("eq.${menu.id}")
                        if (res.isSuccessful) {
                            Toast.makeText(requireContext(), "Menu dihapus!", Toast.LENGTH_SHORT).show()
                            loadMenusFromSupabase()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}