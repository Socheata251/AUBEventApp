package com.example.aubeventapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents one physical seat for an event.
 *
 * label    — display label shown in the seat map, e.g. "A1", "B3"
 * row      — row letter/number for grouping (e.g. "A", "B")
 * col      — column number within the row
 * isTaken  — true once a confirmed registration claims this seat
 */
@Entity(tableName = "seats")
data class Seat(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val eventId: Int = 0,
    val label: String = "",       // "A1", "A2", …
    val row: String = "",         // "A", "B", …
    val col: Int = 0,
    val isTaken: Boolean = false
)
