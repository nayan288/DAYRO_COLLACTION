package com.example.dayro.repository

import com.example.dayro.database.dao.UserDao
import com.example.dayro.database.entity.User
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {
    suspend fun insertUser(user: User): Long = userDao.insertUser(user)
    suspend fun updateUser(user: User) = userDao.updateUser(user)
    suspend fun deleteUser(user: User) = userDao.deleteUser(user)
    suspend fun login(email: String, password: String): User? = userDao.login(email, password)
    suspend fun getUserByEmail(email: String): User? = userDao.getUserByEmail(email)
    suspend fun getUserById(id: Int): User? = userDao.getUserById(id)
    fun getAllNonAdminUsers(): Flow<List<User>> = userDao.getAllNonAdminUsers()
}
