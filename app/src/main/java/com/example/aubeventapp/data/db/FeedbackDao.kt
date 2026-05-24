package com.example.aubeventapp.data.db

import androidx.room.*
import com.example.aubeventapp.data.model.Feedback
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedbackDao {

    @Query("SELECT * FROM feedback WHERE eventId = :eventId ORDER BY submittedAt DESC")
    fun getFeedbackForEvent(eventId: Int): Flow<List<Feedback>>

    @Query("SELECT * FROM feedback WHERE userId = :userId")
    fun getFeedbackByUser(userId: String): Flow<List<Feedback>>

    @Query("SELECT AVG(rating) FROM feedback WHERE eventId = :eventId")
    suspend fun getAverageRating(eventId: Int): Float?

    @Query("SELECT COUNT(*) FROM feedback WHERE eventId = :eventId")
    suspend fun getFeedbackCount(eventId: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedback(feedback: Feedback): Long

    @Delete
    suspend fun deleteFeedback(feedback: Feedback)

    @Query("DELETE FROM feedback WHERE eventId = :eventId")
    suspend fun deleteFeedbackForEvent(eventId: Int)
}