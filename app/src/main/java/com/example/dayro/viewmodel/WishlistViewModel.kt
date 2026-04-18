package com.example.dayro.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dayro.database.AppDatabase
import com.example.dayro.database.entity.Wishlist
import com.example.dayro.repository.WishlistRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WishlistViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = WishlistRepository(AppDatabase.getInstance(application).wishlistDao())

    fun getWishlistByUserId(userId: Int): StateFlow<List<Wishlist>> =
        repository.getWishlistByUserId(userId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun isInWishlist(userId: Int, productId: Int): StateFlow<Boolean> =
        repository.isInWishlist(userId, productId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun toggleWishlist(userId: Int, productId: Int, isWishlisted: Boolean) = viewModelScope.launch {
        if (isWishlisted) {
            repository.removeFromWishlist(userId, productId)
        } else {
            repository.insertWishlist(Wishlist(userId = userId, productId = productId))
        }
    }
}
