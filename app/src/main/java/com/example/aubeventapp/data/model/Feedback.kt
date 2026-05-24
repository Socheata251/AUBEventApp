package com.example.aubeventapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feedback")
data class Feedback(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val eventId: Int = 0,
    val userId: String = "",
    val userName: String = "",
    val studentName: String = "",
    val rating: Float = 0f,          // Float for half-star support
    val review: String = "",
    val comment: String = "",
    val submittedAt: String = ""
)