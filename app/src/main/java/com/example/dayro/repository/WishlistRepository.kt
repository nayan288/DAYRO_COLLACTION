package com.example.dayro.repository

import com.example.dayro.database.dao.WishlistDao
import com.example.dayro.database.entity.Wishlist
import kotlinx.coroutines.flow.Flow

class WishlistRepository(private val wishlistDao: WishlistDao) {
    fun getWishlistByUserId(userId: Int): Flow<List<Wishlist>> = wishlistDao.getWishlistByUserId(userId)
    fun isInWishlist(userId: Int, productId: Int): Flow<Boolean> = wishlistDao.isInWishlist(userId, productId)
    suspend fun insertWishlist(wishlist: Wishlist) = wishlistDao.insertWishlist(wishlist)
    suspend fun removeFromWishlist(userId: Int, productId: Int) = wishlistDao.removeFromWishlist(userId, productId)
}
