package com.example.muti_pillows

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.muti_pillows.dataModel.MenuModel
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.Locale

class MenuSupabaseAdapter(
    private var menuList: List<MenuModel>,
    private val onEditClick: (MenuModel) -> Unit,
    private val onDeleteClick: (MenuModel) -> Unit
) : RecyclerView.Adapter<MenuSupabaseAdapter.MenuViewHolder>() {

    class MenuViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivMenuThumb: ImageView = view.findViewById(R.id.ivMenuThumb)
        val tvMenuName: TextView = view.findViewById(R.id.tvMenuName)
        val tvMenuCategory: TextView = view.findViewById(R.id.tvMenuCategory)
        val tvMenuPrice: TextView = view.findViewById(R.id.tvMenuPrice)
        val btnEditMenu: MaterialButton = view.findViewById(R.id.btnEditMenu)
        val btnDeleteMenu: MaterialButton = view.findViewById(R.id.btnDeleteMenu)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_menu_supabase, parent, false)
        return MenuViewHolder(view)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        val item = menuList[position]
        holder.tvMenuName.text = item.nama_menu
        holder.tvMenuCategory.text = "Kategori: ${item.kategori}"

        val formatRp = NumberFormat.getNumberInstance(Locale("in", "ID"))
        holder.tvMenuPrice.text = "Rp ${formatRp.format(item.harga)}"

        val nameLower = item.nama_menu.lowercase()
        val imgRes = when {
            nameLower.contains("polosan") -> R.drawable.polosan
            nameLower.contains("bakso") -> R.drawable.solaria
            nameLower.contains("komplit") -> R.drawable.komplit
            nameLower.contains("teh") -> R.drawable.tehes
            else -> R.drawable.pangsit
        }
        holder.ivMenuThumb.setImageResource(imgRes)

        holder.btnEditMenu.setOnClickListener { onEditClick(item) }
        holder.btnDeleteMenu.setOnClickListener { onDeleteClick(item) }
    }

    override fun getItemCount(): Int = menuList.size

    fun updateData(newList: List<MenuModel>) {
        menuList = newList
        notifyDataSetChanged()
    }
}