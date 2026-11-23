package com.example.muti_pillows.dataModel

data class MenuModel(
    val id: Long? = null,
    val nama_menu: String,
    val harga: Int,
    val kategori: String = "Mie Ayam"
)