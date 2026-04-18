package com.example.dayro.database.dao

import androidx.room.*
import com.example.dayro.database.entity.Brand
import kotlinx.coroutines.flow.Flow

@Dao
interface BrandDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBrand(brand: Brand)

    @Update
    suspend fun updateBrand(brand: Brand)

    @Delete
    suspend fun deleteBrand(brand: Brand)

    @Query("SELECT * FROM brands ORDER BY brandName ASC")
    fun getAllBrands(): Flow<List<Brand>>

    @Query("SELECT * FROM brands WHERE id = :id")
    suspend fun getBrandById(id: Int): Brand?
}
