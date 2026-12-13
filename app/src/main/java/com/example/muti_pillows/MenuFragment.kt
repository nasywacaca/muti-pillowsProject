package com.example.muti_pillows

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.muti_pillows.dataApi.SupabaseApiClient
import com.example.muti_pillows.dataModel.OrderModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class MenuFragment : Fragment() {

    private var menuAdapter: MenuAdapter? = null
    private var fullMenuList: List<MenuItem> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_menu, container, false)

        try {
            val etSearchMenu = view.findViewById<TextInputEditText>(R.id.etSearchMenu)
            val rvMenu = view.findViewById<RecyclerView>(R.id.rvMenu)
            val btnHome = view.findViewById<ImageView>(R.id.btnHomeWeb)

            btnHome?.setOnClickListener {
                val bottomNav = activity?.findViewById<BottomNavigationView>(R.id.bottomNavigation)
                bottomNav?.selectedItemId = R.id.nav_home
            }

            menuAdapter = MenuAdapter(emptyList()) { selectedMenu ->
                showCustomerOrderDialog(selectedMenu)
            }
            rvMenu?.layoutManager = LinearLayoutManager(requireContext())
            rvMenu?.adapter = menuAdapter

            refreshMenuFromRepo()

            etSearchMenu?.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    val query = s.toString().trim().lowercase()
                    val filtered = fullMenuList.filter {
                        it.name.lowercase().contains(query)
                    }
                    menuAdapter?.filterList(filtered)
                }
                override fun afterTextChanged(s: Editable?) {}
            })
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error Menu: ${e.message}", Toast.LENGTH_LONG).show()
        }

        return view
    }

    override fun onResume() {
        super.onResume()
        refreshMenuFromRepo()
    }

    private fun refreshMenuFromRepo() {
        val gambarList = listOf(R.drawable.polosan, R.drawable.komplit, R.drawable.pangsit, R.drawable.solaria)
        fullMenuList = AppDataRepository.menuList.mapIndexed { index, menu ->
            MenuItem(
                name = menu.nama_menu,
                price = "Rp ${menu.harga}",
                imageResId = gambarList[index % gambarList.size]
            )
        }
        menuAdapter?.filterList(fullMenuList)
    }

    private fun showCustomerOrderDialog(menu: MenuItem) {
        val ctx = context ?: return
        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(56, 32, 56, 16)
        }

        val sharedPref = ctx.getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        val activeUser = sharedPref.getString("username", "") ?: ""

        val tvHargaInfo = TextView(ctx).apply {
            text = "Harga: ${menu.price}"
            textSize = 14f
            setPadding(0, 0, 0, 16)
        }

        val etCustomer = EditText(ctx).apply {
            hint = "Nama Pemesan"
            setText(activeUser)
        }

        val etTableNumber = EditText(ctx).apply {
            hint = "Nomor Meja (cth: Meja 05)"
        }

        val etQty = EditText(ctx).apply {
            hint = "Jumlah Porsi (cth: 1)"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText("1")
        }

        val etNote = EditText(ctx).apply {
            hint = "Catatan (cth: Pedas sedang, tanpa daun bawang)"
        }

        container.addView(tvHargaInfo)
        container.addView(etCustomer)
        container.addView(etTableNumber)
        container.addView(etQty)
        container.addView(etNote)

        AlertDialog.Builder(ctx)
            .setTitle("Pesan ${menu.name}")
            .setView(container)
            .setPositiveButton("Pesan & Lanjut QR Bayar") { _, _ ->
                val customer = etCustomer.text.toString().trim()
                val tableRaw = etTableNumber.text.toString().trim()
                val qty = etQty.text.toString().trim().toIntOrNull() ?: 1
                val note = etNote.text.toString().trim().ifEmpty { "-" }

                if (customer.isEmpty() || tableRaw.isEmpty()) {
                    Toast.makeText(ctx, "Nama pemesan dan nomor meja wajib diisi!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val formattedTable = if (tableRaw.lowercase().startsWith("meja")) tableRaw else "Meja $tableRaw"
                val customerWithTable = "$customer ($formattedTable)"

                val newOrder = OrderModel(
                    id = System.currentTimeMillis(),
                    nama_pemesan = customerWithTable,
                    menu_pilihan = menu.name,
                    jumlah = qty,
                    catatan = "[Menunggu Diproses] $note"
                )

                AppDataRepository.orderList.add(0, newOrder)

                // Simpan data pesanan terakhir agar otomatis muncul di halaman QR Meja & Struk Bayar
                ctx.getSharedPreferences("LastOrderPref", Context.MODE_PRIVATE).edit()
                    .putString("last_table", formattedTable)
                    .putString("last_detail", "$customerWithTable - ${menu.name} ($qty porsi)")
                    .apply()

                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        SupabaseApiClient.apiService.createOrder(newOrder)
                    } catch (_: Exception) { }
                }

                Toast.makeText(ctx, "Pesanan dibuat! Lanjutkan Scan/QR Struk Bayar.", Toast.LENGTH_SHORT).show()

                // Langsung arahkan ke halaman Scan Meja & QR Struk Bayar dalam 1 alur
                val intent = Intent(ctx, QrOrderActivity::class.java).apply {
                    putExtra("EXTRA_TABLE", formattedTable)
                    putExtra("EXTRA_DETAIL", "$customerWithTable - ${menu.name} ($qty porsi)")
                }
                startActivity(intent)
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}