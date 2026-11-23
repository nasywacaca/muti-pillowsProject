package com.example.muti_pillows.dataModel

data class OrderModel(
    val id: Long? = null,
    val nama_pemesan: String,
    val menu_pilihan: String,
    val jumlah: Int,
    val catatan: String? = ""
)