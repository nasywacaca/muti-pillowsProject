package com.example.muti_pillows.dataModel

data class UserModel(
    val id: Long? = null,
    val nama: String,
    val email: String,
    val password: String,
    val no_hp: String? = null
)