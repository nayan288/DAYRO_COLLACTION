package com.example.dayro.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "brands")
data class Brand(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val brandName: String,
    val brandLogoPath: String = "",
    val brandDescription: String = "",
    val createdDate: String = ""
)
