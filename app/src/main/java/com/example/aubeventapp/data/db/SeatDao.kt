package com.example.aubeventapp.data.db

import androidx.room.*
import com.example.aubeventapp.data.model.Seat
import kotlinx.coroutines.flow.Flow

@Dao
interface SeatDao {

    /** Live list of all seats for an event (available + taken). */
    @Query("SELECT * FROM seats WHERE eventId = :eventId ORDER BY row ASC, col ASC")
    fun getSeatsForEvent(eventId: Int): Flow<List<Seat>>

    /** One-shot read — used to check if seats have been seeded. */
    @Query("SELECT COUNT(*) FROM seats WHERE eventId = :eventId")
    suspend fun countSeatsForEvent(eventId: Int): Int

    /** Fetch only free seats for an event. */
    @Query("SELECT * FROM seats WHERE eventId = :eventId AND isTaken = 0 ORDER BY row ASC, col ASC")
    suspend fun getAvailableSeats(eventId: Int): List<Seat>

    /** Mark a specific seat as taken. */
    @Query("UPDATE seats SET isTaken = 1 WHERE id = :seatId")
    suspend fun markTaken(seatId: Int)

    /** Mark a specific seat as free again (cancellation). */
    @Query("UPDATE seats SET isTaken = 0 WHERE id = :seatId")
    suspend fun markFree(seatId: Int)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(seats: List<Seat>)

    @Delete
    suspend fun deleteAll(seats: List<Seat>)

    @Query("DELETE FROM seats WHERE eventId = :eventId")
    suspend fun deleteAllForEvent(eventId: Int)
}
