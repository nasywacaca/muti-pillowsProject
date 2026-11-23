package com.example.muti_pillows.dataApi

import com.example.muti_pillows.dataModel.MenuModel
import com.example.muti_pillows.dataModel.OrderModel
import com.example.muti_pillows.dataModel.UserModel
import retrofit2.Response
import retrofit2.http.*

interface SupabaseApiService {

    // 1. USERS (REGISTER)
    @Headers("Prefer: return=representation")
    @POST("users")
    suspend fun registerUser(@Body user: UserModel): Response<List<UserModel>>

    @GET("users")
    suspend fun getUsers(@Query("select") select: String = "*"): List<UserModel>

    // 2. MENUS (CRUD TOPIK 1)
    @GET("menus?order=id.asc")
    suspend fun getMenus(): List<MenuModel>

    @Headers("Prefer: return=representation")
    @POST("menus")
    suspend fun createMenu(@Body menu: MenuModel): Response<List<MenuModel>>

    @Headers("Prefer: return=representation")
    @PATCH("menus")
    suspend fun updateMenu(
        @Query("id") idFilter: String,
        @Body menu: MenuModel
    ): Response<List<MenuModel>>

    @DELETE("menus")
    suspend fun deleteMenu(
        @Query("id") idFilter: String
    ): Response<Unit>

    // 3. ORDERS (CRUD TOPIK 2)
    @GET("orders?order=id.desc")
    suspend fun getOrders(): List<OrderModel>

    @Headers("Prefer: return=representation")
    @POST("orders")
    suspend fun createOrder(@Body order: OrderModel): Response<List<OrderModel>>

    @Headers("Prefer: return=representation")
    @PATCH("orders")
    suspend fun updateOrder(
        @Query("id") idFilter: String,
        @Body order: OrderModel
    ): Response<List<OrderModel>>

    @DELETE("orders")
    suspend fun deleteOrder(
        @Query("id") idFilter: String
    ): Response<Unit>
}