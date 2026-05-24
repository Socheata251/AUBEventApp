package com.example.aubeventapp.data.db

import androidx.room.*
import com.example.aubeventapp.data.model.User

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUser(user: User): Long   // returns -1 if email already exists

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): User?

    @Query("SELECT COUNT(*) FROM users WHERE role = 'admin'")
    suspend fun adminCount(): Int
}