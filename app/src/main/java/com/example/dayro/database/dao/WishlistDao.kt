package com.example.dayro.database.dao

import androidx.room.*
import com.example.dayro.database.entity.Wishlist
import kotlinx.coroutines.flow.Flow

@Dao
interface WishlistDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWishlist(wishlist: Wishlist)

    @Delete
    suspend fun deleteWishlist(wishlist: Wishlist)

    @Query("SELECT * FROM wishlist WHERE userId = :userId")
    fun getWishlistByUserId(userId: Int): Flow<List<Wishlist>>

    @Query("SELECT EXISTS(SELECT * FROM wishlist WHERE userId = :userId AND productId = :productId)")
    fun isInWishlist(userId: Int, productId: Int): Flow<Boolean>

    @Query("DELETE FROM wishlist WHERE userId = :userId AND productId = :productId")
    suspend fun removeFromWishlist(userId: Int, productId: Int)
}
