package com.example.aubeventapp.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.aubeventapp.data.model.Event
import com.example.aubeventapp.data.model.Feedback
import com.example.aubeventapp.data.model.Registration
import com.example.aubeventapp.data.model.Seat
import com.example.aubeventapp.data.model.User

@Database(
    entities = [Event::class, Feedback::class, Registration::class, User::class, Seat::class],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
    abstract fun feedbackDao(): FeedbackDao
    abstract fun registrationDao(): RegistrationDao
    abstract fun userDao(): UserDao
    abstract fun seatDao(): SeatDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "aub_events.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}

// Migration 1 → 2: add new columns to events
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE events ADD COLUMN ticketPrice REAL NOT NULL DEFAULT 0.0")
        db.execSQL("ALTER TABLE events ADD COLUMN posterUrl   TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE events ADD COLUMN logoUrl     TEXT NOT NULL DEFAULT ''")
    }
}

// Migration 2 → 3: create users table
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL DEFAULT '',
                email TEXT NOT NULL DEFAULT '',
                phone TEXT NOT NULL DEFAULT '',
                role TEXT NOT NULL DEFAULT ''
            )
        """.trimIndent())
    }
}

// Migration 3 → 4: add seats table + seatId/seatLabel to registrations
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Create seats table
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS seats (
                id      INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                eventId INTEGER NOT NULL DEFAULT 0,
                label   TEXT    NOT NULL DEFAULT '',
                row     TEXT    NOT NULL DEFAULT '',
                col     INTEGER NOT NULL DEFAULT 0,
                isTaken INTEGER NOT NULL DEFAULT 0
            )
        """.trimIndent())

        // Add seat columns to registrations
        db.execSQL("ALTER TABLE registrations ADD COLUMN seatId    INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE registrations ADD COLUMN seatLabel TEXT    NOT NULL DEFAULT ''")
    }
}
