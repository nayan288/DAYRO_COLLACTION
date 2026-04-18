package com.example.dayro.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dayro.database.AppDatabase
import com.example.dayro.database.entity.Order
import com.example.dayro.repository.OrderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OrderViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = OrderRepository(AppDatabase.getInstance(application).orderDao())

    val allOrders: StateFlow<List<Order>> = repository.getAllOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getOrdersByUserId(userId: Int): StateFlow<List<Order>> =
        repository.getOrdersByUserId(userId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Changed to suspend to ensure completion before navigation
    suspend fun placeOrder(order: Order) = repository.insertOrder(order)
    
    fun updateOrder(order: Order) = viewModelScope.launch { repository.updateOrder(order) }
    fun deleteOrder(order: Order) = viewModelScope.launch { repository.deleteOrder(order) }
}
