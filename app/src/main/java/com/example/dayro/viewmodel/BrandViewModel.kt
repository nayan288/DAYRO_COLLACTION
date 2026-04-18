package com.example.dayro.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dayro.database.AppDatabase
import com.example.dayro.database.entity.Brand
import com.example.dayro.repository.BrandRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BrandViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BrandRepository(AppDatabase.getInstance(application).brandDao())

    val allBrands: StateFlow<List<Brand>> = repository.getAllBrands()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addBrand(brand: Brand) = viewModelScope.launch { repository.insertBrand(brand) }
    fun updateBrand(brand: Brand) = viewModelScope.launch { repository.updateBrand(brand) }
    fun deleteBrand(brand: Brand) = viewModelScope.launch { repository.deleteBrand(brand) }
}
