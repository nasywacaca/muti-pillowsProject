package com.example.muti_pillows

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.muti_pillows.dataModel.OrderModel
import com.google.android.material.button.MaterialButton

class OrderAdapter(
    private var orderList: List<OrderModel>,
    private val onEditClick: (OrderModel) -> Unit,
    private val onDeleteClick: (OrderModel) -> Unit
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCustomer: TextView = view.findViewById(R.id.tvOrderCustomer)
        val tvMenu: TextView = view.findViewById(R.id.tvOrderMenu)
        val tvNote: TextView = view.findViewById(R.id.tvOrderNote)
        val btnEdit: MaterialButton = view.findViewById(R.id.btnEditOrder)
        val btnDelete: MaterialButton = view.findViewById(R.id.btnDeleteOrder)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val item = orderList[position]
        holder.tvCustomer.text = "Pemesan: ${item.nama_pemesan}"
        holder.tvMenu.text = "${item.menu_pilihan} (${item.jumlah} porsi)"
        holder.tvNote.text = "Catatan: ${if (item.catatan.isNullOrBlank()) "-" else item.catatan}"

        holder.btnEdit.setOnClickListener { onEditClick(item) }
        holder.btnDelete.setOnClickListener { onDeleteClick(item) }
    }

    override fun getItemCount(): Int = orderList.size

    fun updateData(newList: List<OrderModel>) {
        orderList = newList
        notifyDataSetChanged()
    }
}