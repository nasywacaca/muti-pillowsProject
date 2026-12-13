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
    private val onStatusClick: (OrderModel) -> Unit,
    private val onDeleteClick: (OrderModel) -> Unit
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvOrderCustomer: TextView = view.findViewById(R.id.tvOrderCustomer)
        val tvOrderMenuQty: TextView = view.findViewById(R.id.tvOrderMenuQty)
        val tvOrderNote: TextView = view.findViewById(R.id.tvOrderNote)
        val btnEditOrder: MaterialButton = view.findViewById(R.id.btnEditOrder)
        val btnDeleteOrder: MaterialButton = view.findViewById(R.id.btnDeleteOrder)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order_crud, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val item = orderList[position]
        holder.tvOrderCustomer.text = "Pemesan: ${item.nama_pemesan}"
        holder.tvOrderMenuQty.text = "${item.menu_pilihan} (${item.jumlah} porsi)"
        holder.tvOrderNote.text = "Status & Catatan: ${item.catatan}"

        holder.btnEditOrder.text = "STATUS"
        holder.btnEditOrder.setOnClickListener { onStatusClick(item) }
        holder.btnDeleteOrder.setOnClickListener { onDeleteClick(item) }
    }

    override fun getItemCount(): Int = orderList.size

    fun updateData(newList: List<OrderModel>) {
        orderList = newList
        notifyDataSetChanged()
    }
}