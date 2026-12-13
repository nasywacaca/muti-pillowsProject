package com.example.muti_pillows

import com.example.muti_pillows.dataModel.MenuModel
import com.example.muti_pillows.dataModel.OrderModel

object AppDataRepository {
    val menuList = mutableListOf(
        MenuModel(id = 1, nama_menu = "Mie Ayam Original Niki Eco", harga = 13000, kategori = "Mie Ayam"),
        MenuModel(id = 2, nama_menu = "Mie Ayam Komplit Bakso Pangsit", harga = 18000, kategori = "Mie Ayam"),
        MenuModel(id = 3, nama_menu = "Mie Ayam Pangsit Goreng", harga = 16000, kategori = "Mie Ayam"),
        MenuModel(id = 4, nama_menu = "Mie Ayam Bakso Spesial", harga = 20000, kategori = "Mie Ayam"),
        MenuModel(id = 5, nama_menu = "Mie Ayam Ceker Pedas Manis", harga = 17000, kategori = "Mie Ayam"),
        MenuModel(id = 6, nama_menu = "Pangsit Polosan Gurih", harga = 10000, kategori = "Snack")
    )

    val orderList = mutableListOf(
        OrderModel(id = 101, nama_pemesan = "Nasywa (Meja 03)", menu_pilihan = "Mie Ayam Komplit Bakso Pangsit", jumlah = 2, catatan = "Pedas sedang"),
        OrderModel(id = 102, nama_pemesan = "Budi (Meja 05)", menu_pilihan = "Mie Ayam Original Niki Eco", jumlah = 1, catatan = "Tanpa daun bawang")
    )
}