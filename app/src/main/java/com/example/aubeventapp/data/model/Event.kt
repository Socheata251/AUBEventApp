package com.example.aubeventapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class Event(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String = "",
    val description: String = "",
    val date: String = "",           // "YYYY-MM-DD"
    val time: String = "",           // "HH:MM"
    val location: String = "",
    val venue: String = "",
    val category: String = "",
    val capacity: Int = 0,
    val registeredCount: Int = 0,
    val organizer: String = "",
    val organizerName: String = "",
    val isSynced: Boolean = false,
    val isPublished: Boolean = true,

    // ── New fields ──
    val ticketPrice: Double = 0.0,   // 0.0 = free; any positive value = paid event
    val posterUrl: String = "",      // local content-URI string or remote https:// URL
    val logoUrl: String = ""         // local content-URI string or remote https:// URL
)
