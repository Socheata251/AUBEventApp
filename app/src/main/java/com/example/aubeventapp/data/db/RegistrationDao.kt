package com.example.aubeventapp.data.db

import androidx.room.*
import com.example.aubeventapp.data.model.Registration
import kotlinx.coroutines.flow.Flow

@Dao
interface RegistrationDao {

    @Query("SELECT * FROM registrations ORDER BY eventId ASC, registrationDate DESC")
    fun getAllRegistrations(): Flow<List<Registration>>

    @Query("SELECT * FROM registrations WHERE userId = :userId ORDER BY registrationDate DESC")
    fun getRegistrationsForUser(userId: String): Flow<List<Registration>>

    @Query("SELECT * FROM registrations WHERE eventId = :eventId ORDER BY registrationDate DESC")
    fun getRegistrationsForEvent(eventId: Int): Flow<List<Registration>>

    @Query("SELECT COUNT(*) FROM registrations WHERE eventId = :eventId AND status = 'confirmed'")
    suspend fun getConfirmedCount(eventId: Int): Int

    @Query("SELECT * FROM registrations WHERE eventId = :eventId AND userId = :userId LIMIT 1")
    suspend fun getRegistration(eventId: Int, userId: String): Registration?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegistration(registration: Registration): Long

    @Update
    suspend fun updateRegistration(registration: Registration)

    @Delete
    suspend fun deleteRegistration(registration: Registration)

    @Query("UPDATE registrations SET status = 'cancelled' WHERE id = :id")
    suspend fun cancelRegistration(id: Int)
}