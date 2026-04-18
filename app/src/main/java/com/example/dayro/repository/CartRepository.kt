package com.example.dayro.repository

import com.example.dayro.database.dao.CartDao
import com.example.dayro.database.entity.Cart
import kotlinx.coroutines.flow.Flow

class CartRepository(private val cartDao: CartDao) {
    fun getCartByUserId(userId: Int): Flow<List<Cart>> = cartDao.getCartByUserId(userId)
    suspend fun insertCart(cart: Cart) = cartDao.insertCart(cart)
    suspend fun updateCart(cart: Cart) = cartDao.updateCart(cart)
    suspend fun deleteCart(cart: Cart) = cartDao.deleteCart(cart)
    suspend fun clearCart(userId: Int) = cartDao.clearCart(userId)
    fun getCartCount(userId: Int): Flow<Int> = cartDao.getCartCount(userId)
}
