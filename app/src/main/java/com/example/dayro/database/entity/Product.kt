package com.example.dayro.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "products",
    foreignKeys = [ForeignKey(
        entity = Brand::class,
        parentColumns = ["id"],
        childColumns = ["brandId"],
        onDelete = ForeignKey.SET_DEFAULT
    )]
)
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val price: Double,
    val category: String,
    val imagePath: String = "",
    val stock: Int,
    val brandId: Int = 0,
    val size: String = "M",
    val color: String = ""
)
