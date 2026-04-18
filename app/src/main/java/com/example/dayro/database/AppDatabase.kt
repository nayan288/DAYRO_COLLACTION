package com.example.dayro.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.dayro.database.dao.*
import com.example.dayro.database.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [User::class, Brand::class, Product::class, Cart::class, Order::class, Wishlist::class],
    version = 4, // Incremented version for Order entity change
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun brandDao(): BrandDao
    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao
    abstract fun wishlistDao(): WishlistDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dayro_db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.prePopulateDatabase()
                            }
                        }
                        
                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                val dao = INSTANCE?.userDao()
                                if (dao?.getUserByEmail("admin@dayro.com") == null) {
                                    dao?.insertUser(User(name = "Admin", email = "admin@dayro.com", password = "admin123", isAdmin = true))
                                }
                            }
                        }
                    })
                    .build().also { INSTANCE = it }
            }
    }

    suspend fun prePopulateDatabase() {
        val userDao = userDao()
        val brandDao = brandDao()
        val productDao = productDao()

        if (userDao.getUserByEmail("admin@dayro.com") == null) {
            userDao.insertUser(User(name = "Admin", email = "admin@dayro.com", password = "admin123", isAdmin = true))
        }

        val brands = listOf(
            Brand(brandName = "Raymond", brandDescription = "Since 1925", brandLogoPath = "https://logos-world.net/wp-content/uploads/2023/02/Raymond-Logo.png"),
            Brand(brandName = "Allen Solly", brandDescription = "Friday Dressing", brandLogoPath = "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR6A7n_7QW0Y5-X8-5vO5_Ff9_R9_o9_o9_o9"),
            Brand(brandName = "Peter England", brandDescription = "Honest to Goodness"),
            Brand(brandName = "Fabindia", brandDescription = "Celebrate India"),
            Brand(brandName = "Dayro Own Brand", brandDescription = "Our Premium Collection")
        )
        brands.forEach { brandDao.insertBrand(it) }

        val products = listOf(
            Product(name = "Classic White Shirt", description = "Formal cotton shirt", price = 1299.0, category = "Shirt (Formal / Casual)", stock = 10, brandId = 1, size = "M", color = "White", imagePath = "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?w=500"),
            Product(name = "Blue Slim Fit Jeans", description = "Denim jeans", price = 1999.0, category = "Jeans / Trouser", stock = 10, brandId = 2, size = "32", color = "Blue", imagePath = "https://images.unsplash.com/photo-1542272604-787c3835535d?w=500"),
            Product(name = "Cotton Kurta", description = "Traditional wear", price = 899.0, category = "Kurta / Kurta Pyjama", stock = 10, brandId = 4, size = "L", color = "Maroon", imagePath = "https://images.unsplash.com/photo-1597983073492-bc2405842786?w=500"),
            Product(name = "Casual Polo T-Shirt", description = "Breathable fabric", price = 599.0, category = "T-Shirt", stock = 10, brandId = 3, size = "XL", color = "Black", imagePath = "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=500"),
            Product(name = "Formal Blazer", description = "Professional look", price = 4999.0, category = "Suit / Blazer", stock = 10, brandId = 1, size = "40", color = "Navy Blue", imagePath = "https://images.unsplash.com/photo-1594932224828-b4b059b6fe68?w=500"),
            Product(name = "Hooded Jacket", description = "Winter essential", price = 2499.0, category = "Jacket / Hoodie", stock = 10, brandId = 5, size = "M", color = "Grey", imagePath = "https://images.unsplash.com/photo-1551028719-00167b16eac5?w=500"),
            Product(name = "Checkered Casual Shirt", description = "Perfect for outings", price = 1100.0, category = "Shirt (Formal / Casual)", stock = 10, brandId = 2, size = "L", color = "Red/Blue", imagePath = "https://images.unsplash.com/photo-1589310243389-96a5483213a8?w=500"),
            Product(name = "Chino Trousers", description = "Comfortable fit", price = 1599.0, category = "Jeans / Trouser", stock = 10, brandId = 3, size = "34", color = "Khaki", imagePath = "https://images.unsplash.com/photo-1473966968600-fa801b869a1a?w=500"),
            Product(name = "Embroidered Sherwani", description = "Wedding wear", price = 7999.0, category = "Ethnic Wear", stock = 10, brandId = 4, size = "M", color = "Gold", imagePath = "https://images.unsplash.com/photo-1583311124430-66e85e13b8f6?w=500"),
            Product(name = "Graphic T-Shirt", description = "Trendy design", price = 499.0, category = "T-Shirt", stock = 10, brandId = 5, size = "S", color = "White", imagePath = "https://images.unsplash.com/photo-1527719327859-c6ce80353573?w=500")
        )
        products.forEach { productDao.insertProduct(it) }
    }
}
