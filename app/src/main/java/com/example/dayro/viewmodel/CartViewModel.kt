package com.example.dayro.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dayro.database.AppDatabase
import com.example.dayro.database.entity.Cart
import com.example.dayro.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CartViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CartRepository(AppDatabase.getInstance(application).cartDao())

    // Use Flow instead of creating StateFlow on the fly to avoid returning empty list immediately
    fun getCartByUserId(userId: Int): Flow<List<Cart>> = repository.getCartByUserId(userId)

    fun getCartCount(userId: Int): StateFlow<Int> =
        repository.getCartCount(userId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun addToCart(cart: Cart) = viewModelScope.launch { repository.insertCart(cart) }
    fun updateCart(cart: Cart) = viewModelScope.launch { repository.updateCart(cart) }
    fun removeFromCart(cart: Cart) = viewModelScope.launch { repository.deleteCart(cart) }
    suspend fun clearCart(userId: Int) = repository.clearCart(userId)
}
