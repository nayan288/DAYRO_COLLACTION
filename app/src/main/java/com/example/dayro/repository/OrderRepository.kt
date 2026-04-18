package com.example.dayro.repository

import com.example.dayro.database.dao.OrderDao
import com.example.dayro.database.entity.Order
import kotlinx.coroutines.flow.Flow

class OrderRepository(private val orderDao: OrderDao) {
    fun getOrdersByUserId(userId: Int): Flow<List<Order>> = orderDao.getOrdersByUserId(userId)
    fun getAllOrders(): Flow<List<Order>> = orderDao.getAllOrders()
    suspend fun insertOrder(order: Order) = orderDao.insertOrder(order)
    suspend fun updateOrder(order: Order) = orderDao.updateOrder(order)
    suspend fun deleteOrder(order: Order) = orderDao.deleteOrder(order)
}
