package com.example.dayro.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val productId: Int,
    val quantity: Int,
    val totalPrice: Double,
    val status: String = "Pending",
    val orderDate: String,
    val size: String = "M",
    // Shipping Details
    val userName: String = "",
    val userEmail: String = "",
    val userPhone: String = "",
    val userAddress: String = ""
)
