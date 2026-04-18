package com.example.dayro.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dayro.database.AppDatabase
import com.example.dayro.database.entity.User
import com.example.dayro.repository.UserRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = UserRepository(AppDatabase.getInstance(application).userDao())

    private val _loginStatus = MutableSharedFlow<User?>()
    val loginStatus = _loginStatus.asSharedFlow()

    private val _registrationStatus = MutableSharedFlow<Long>()
    val registrationStatus = _registrationStatus.asSharedFlow()

    fun login(email: String, password: String) = viewModelScope.launch {
        _loginStatus.emit(repository.login(email, password))
    }

    fun signUp(user: User) = viewModelScope.launch {
        _registrationStatus.emit(repository.insertUser(user))
    }

    suspend fun getUserByEmail(email: String) = repository.getUserByEmail(email)
    suspend fun getUserById(id: Int) = repository.getUserById(id)
    fun updateUser(user: User) = viewModelScope.launch { repository.updateUser(user) }
}
