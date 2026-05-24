package com.example.aubeventapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "registrations")
data class Registration(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val eventId: Int = 0,
    val eventTitle: String = "",
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val studentName: String = "",
    val studentEmail: String = "",
    val faculty: String = "",
    val registeredAt: String = "",
    val registrationDate: String = "",
    val status: String = "confirmed",   // confirmed / cancelled
    // ── Seat assignment ──
    val seatId: Int = 0,                // FK → seats.id  (0 = unassigned)
    val seatLabel: String = ""          // e.g. "B3" — stored for fast display
)
