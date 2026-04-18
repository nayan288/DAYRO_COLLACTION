package com.example.dayro.repository

import com.example.dayro.database.dao.BrandDao
import com.example.dayro.database.entity.Brand
import kotlinx.coroutines.flow.Flow

class BrandRepository(private val brandDao: BrandDao) {
    fun getAllBrands(): Flow<List<Brand>> = brandDao.getAllBrands()
    suspend fun getBrandById(id: Int): Brand? = brandDao.getBrandById(id)
    suspend fun insertBrand(brand: Brand) = brandDao.insertBrand(brand)
    suspend fun updateBrand(brand: Brand) = brandDao.updateBrand(brand)
    suspend fun deleteBrand(brand: Brand) = brandDao.deleteBrand(brand)
}
