package com.example.dayro.database.dao

import androidx.room.*
import com.example.dayro.database.entity.Cart
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCart(cart: Cart)

    @Update
    suspend fun updateCart(cart: Cart)

    @Delete
    suspend fun deleteCart(cart: Cart)

    @Query("SELECT * FROM cart WHERE userId = :userId")
    fun getCartByUserId(userId: Int): Flow<List<Cart>>

    @Query("DELETE FROM cart WHERE userId = :userId")
    suspend fun clearCart(userId: Int)

    @Query("SELECT COUNT(*) FROM cart WHERE userId = :userId")
    fun getCartCount(userId: Int): Flow<Int>
}
