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
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

data class CartItem(
    val menuName: String,
    val unitPrice: Int,
    var qty: Int,
    var note: String
)

class MenuFragment : Fragment() {

    private var menuAdapter: MenuAdapter? = null
    private var fullMenuList: List<MenuItem> = emptyList()
    private val cartItems = mutableListOf<CartItem>()
    private var btnCartCheckout: MaterialButton? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_menu, container, false)

        try {
            val etSearchMenu = view.findViewById<TextInputEditText>(R.id.etSearchMenu)
            val rvMenu = view.findViewById<RecyclerView>(R.id.rvMenu)
            val btnHome = view.findViewById<ImageView>(R.id.btnHomeWeb)
            btnCartCheckout = view.findViewById(R.id.btnCartCheckout)

            btnHome?.setOnClickListener {
                val bottomNav = activity?.findViewById<BottomNavigationView>(R.id.bottomNavigation)
                bottomNav?.selectedItemId = R.id.nav_home
            }

            menuAdapter = MenuAdapter(emptyList()) { selectedMenu ->
                showAddToCartDialog(selectedMenu)
            }
            rvMenu?.layoutManager = LinearLayoutManager(requireContext())
            rvMenu?.adapter = menuAdapter

            btnCartCheckout?.setOnClickListener {
                showCartCheckoutDialog()
            }

            refreshMenuFromRepo()
            updateCartBar()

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
        updateCartBar()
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

    private fun parseHarga(priceText: String): Int {
        return priceText.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 0
    }

    private fun updateCartBar() {
        val button = btnCartCheckout ?: return
        if (cartItems.isEmpty()) {
            button.visibility = View.GONE
        } else {
            val totalPorsi = cartItems.sumOf { it.qty }
            val totalHarga = cartItems.sumOf { it.unitPrice * it.qty }
            button.visibility = View.VISIBLE
            button.text = "Keranjang ($totalPorsi porsi) • Rp $totalHarga — BAYAR QR"
        }
    }

    private fun showAddToCartDialog(menu: MenuItem) {
        val ctx = context ?: return
        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(56, 32, 56, 16)
        }

        val tvHargaInfo = TextView(ctx).apply {
            text = "Harga Satuan: ${menu.price}"
            textSize = 14f
            setPadding(0, 0, 0, 16)
        }

        val etQty = EditText(ctx).apply {
            hint = "Jumlah Porsi (cth: 1)"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText("1")
        }

        val etNote = EditText(ctx).apply {
            hint = "Catatan item (cth: Pedas sedang, es sedikit)"
        }

        container.addView(tvHargaInfo)
        container.addView(etQty)
        container.addView(etNote)

        AlertDialog.Builder(ctx)
            .setTitle("Tambah: ${menu.name}")
            .setView(container)
            .setPositiveButton("+ Tambah ke Keranjang") { _, _ ->
                val qty = etQty.text.toString().trim().toIntOrNull() ?: 1
                val note = etNote.text.toString().trim()
                val unitPrice = parseHarga(menu.price)

                val existing = cartItems.find { it.menuName == menu.name && it.note == note }
                if (existing != null) {
                    existing.qty += qty
                } else {
                    cartItems.add(CartItem(menu.name, unitPrice, qty, note))
                }

                updateCartBar()
                Toast.makeText(
                    ctx,
                    "${menu.name} (${qty}x) masuk keranjang! Bisa tambah menu lain lagi.",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showCartCheckoutDialog() {
        val ctx = context ?: return
        if (cartItems.isEmpty()) return

        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(56, 28, 56, 16)
        }

        val totalHarga = cartItems.sumOf { it.unitPrice * it.qty }
        val ringkasanText = buildString {
            append("Daftar Pesanan Anda:\n")
            cartItems.forEachIndexed { idx, item ->
                val noteInfo = if (item.note.isNotEmpty()) " (${item.note})" else ""
                append("${idx + 1}. ${item.menuName} x${item.qty}$noteInfo = Rp ${item.unitPrice * item.qty}\n")
            }
            append("\nTotal Bayar: Rp $totalHarga")
        }

        val tvSummary = TextView(ctx).apply {
            text = ringkasanText
            textSize = 13f
            setPadding(0, 0, 0, 20)
        }

        val sharedPref = ctx.getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        val activeUser = sharedPref.getString("username", "") ?: ""

        val etCustomer = EditText(ctx).apply {
            hint = "Nama Pemesan"
            setText(activeUser)
        }

        val etTableNumber = EditText(ctx).apply {
            hint = "Nomor Meja (cth: Meja 05)"
        }

        container.addView(tvSummary)
        container.addView(etCustomer)
        container.addView(etTableNumber)

        AlertDialog.Builder(ctx)
            .setTitle("Konfirmasi Keranjang & QR")
            .setView(container)
            .setPositiveButton("Lanjut QR Struk Bayar") { _, _ ->
                val customer = etCustomer.text.toString().trim()
                val tableRaw = etTableNumber.text.toString().trim()

                if (customer.isEmpty() || tableRaw.isEmpty()) {
                    Toast.makeText(ctx, "Nama pemesan dan nomor meja wajib diisi!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val formattedTable = if (tableRaw.lowercase().startsWith("meja")) tableRaw else "Meja $tableRaw"
                val customerWithTable = "$customer ($formattedTable)"

                val combinedMenu = cartItems.joinToString(", ") { "${it.menuName} (${it.qty}x)" }
                val totalQty = cartItems.sumOf { it.qty }
                val combinedNotes = cartItems.filter { it.note.isNotEmpty() }
                    .joinToString("; ") { "${it.menuName}: ${it.note}" }
                    .ifEmpty { "-" }

                val newOrder = OrderModel(
                    id = System.currentTimeMillis(),
                    nama_pemesan = customerWithTable,
                    menu_pilihan = combinedMenu,
                    jumlah = totalQty,
                    catatan = "[Menunggu Diproses] $combinedNotes | Total: Rp $totalHarga"
                )

                AppDataRepository.orderList.add(0, newOrder)

                val detailForQr = "$customerWithTable\nMenu: $combinedMenu\nTotal: Rp $totalHarga"
                ctx.getSharedPreferences("LastOrderPref", Context.MODE_PRIVATE).edit()
                    .putString("last_table", formattedTable)
                    .putString("last_detail", detailForQr)
                    .apply()

                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        SupabaseApiClient.apiService.createOrder(newOrder)
                    } catch (_: Exception) { }
                }

                cartItems.clear()
                updateCartBar()

                val intent = Intent(ctx, QrOrderActivity::class.java).apply {
                    putExtra("EXTRA_TABLE", formattedTable)
                    putExtra("EXTRA_DETAIL", detailForQr)
                }
                startActivity(intent)
            }
            .setNeutralButton("Kosongkan Keranjang") { _, _ ->
                cartItems.clear()
                updateCartBar()
                Toast.makeText(ctx, "Keranjang dikosongkan", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Tambah Menu Lagi", null)
            .show()
    }
}