package com.example.aubeventapp.data.repository

import com.example.aubeventapp.data.db.AppDatabase
import com.example.aubeventapp.data.model.*
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class EventRepository(private val db: AppDatabase) {

    /* ── Events ── */
    val allEvents: Flow<List<Event>>      = db.eventDao().getAllEvents()
    val allCategories: Flow<List<String>> = db.eventDao().getAllCategories()

    suspend fun addEvent(event: Event): Long = db.eventDao().insertEvent(event)
    suspend fun updateEvent(event: Event)    = db.eventDao().updateEvent(event)
    suspend fun deleteEvent(event: Event)    = db.eventDao().deleteEvent(event)
    suspend fun getEventById(id: Int)        = db.eventDao().getEventById(id)
    suspend fun adjustEventRegisteredCount(eventId: Int, delta: Int) =
        db.eventDao().adjustRegisteredCount(eventId, delta)

    /* ── Seats ── */

    fun getSeatsForEvent(eventId: Int): Flow<List<Seat>> =
        db.seatDao().getSeatsForEvent(eventId)

    suspend fun seedSeatsIfNeeded(event: Event) {
        if (db.seatDao().countSeatsForEvent(event.id) > 0) return
        val seats = mutableListOf<Seat>()
        val rows = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        var remaining = event.capacity
        var rowIdx = 0
        while (remaining > 0 && rowIdx < rows.length) {
            val rowLetter = rows[rowIdx].toString()
            val cols = minOf(remaining, 10)
            for (col in 1..cols) {
                seats.add(
                    Seat(
                        eventId = event.id,
                        label   = "$rowLetter$col",
                        row     = rowLetter,
                        col     = col
                    )
                )
            }
            remaining -= cols
            rowIdx++
        }
        db.seatDao().insertAll(seats)
    }

    suspend fun reserveSeats(seatIds: List<Int>): List<Seat> {
        seatIds.forEach { id -> db.seatDao().markTaken(id) }
        return emptyList()
    }

    suspend fun freeSeat(seatId: Int) = db.seatDao().markFree(seatId)

    /* ── Feedback ── */
    fun getFeedbackForEvent(eventId: Int): Flow<List<Feedback>> =
        db.feedbackDao().getFeedbackForEvent(eventId)
    suspend fun submitFeedback(feedback: Feedback) =
        db.feedbackDao().insertFeedback(feedback)
    suspend fun getAverageRating(eventId: Int): Float =
        db.feedbackDao().getAverageRating(eventId) ?: 0f

    /* ── Registrations ── */
    val allRegistrations: Flow<List<Registration>> =
        db.registrationDao().getAllRegistrations()
    fun getUserRegistrations(userId: String): Flow<List<Registration>> =
        db.registrationDao().getRegistrationsForUser(userId)
    fun getEventRegistrations(eventId: Int): Flow<List<Registration>> =
        db.registrationDao().getRegistrationsForEvent(eventId)
    suspend fun registerForEvent(registration: Registration) =
        db.registrationDao().insertRegistration(registration)
    suspend fun cancelRegistration(id: Int) =
        db.registrationDao().cancelRegistration(id)
    suspend fun isAlreadyRegistered(eventId: Int, userId: String): Boolean =
        db.registrationDao().getRegistration(eventId, userId) != null

    /* ── Users / Auth ── */

    suspend fun seedAdminIfNeeded() {
        if (db.userDao().adminCount() == 0) {
            db.userDao().insertUser(
                User(
                    id           = "admin_seed",
                    name         = "AIB Admin",
                    email        = "admin@aib.edu.kh",
                    passwordHash = hashPassword("Admin@1234"),
                    faculty      = "Administration",
                    role         = "admin"
                )
            )
        }
        seedDefaultEventsIfNeeded()
    }

    /* ── Default Events Seed ── */

    private suspend fun seedDefaultEventsIfNeeded() {
        if (db.eventDao().getEventCount() > 0) return  // only runs on first install

        val defaultEvents = listOf(

            Event(
                title         = "AIB Startup Pitch Competition",
                description   = "Present your business idea to a panel of investors, entrepreneurs, and AIB faculty. Teams of up to 4 students compete for seed funding prizes and mentorship opportunities. Open to all faculties. Registration required in advance.",
                date          = "2025-06-10",
                time          = "09:00",
                location      = "AIB Main Auditorium",
                venue         = "AIB Main Auditorium",
                category      = "Career",
                capacity      = 100,
                organizer     = "AIB Entrepreneurship Club",
                organizerName = "AIB Entrepreneurship Club",
                ticketPrice   = 0.0,
                isPublished   = true
            ),

            Event(
                title         = "Digital Marketing & Social Media Workshop",
                description   = "A hands-on workshop covering modern digital marketing strategies including SEO, content marketing, paid ads, and social media analytics. Led by industry professionals with real campaign case studies. Certificates of participation provided.",
                date          = "2025-06-18",
                time          = "10:00",
                location      = "AIB Seminar Room B",
                venue         = "AIB Seminar Room B",
                category      = "Academic",
                capacity      = 50,
                organizer     = "AIB Faculty of Business",
                organizerName = "AIB Faculty of Business",
                ticketPrice   = 0.0,
                isPublished   = true
            ),

            Event(
                title         = "Khmer Culture & Heritage Night",
                description   = "An evening celebrating Cambodian culture through traditional dance performances, classical music, art exhibitions, and authentic Khmer cuisine. Organized by AIB students to honor and preserve Cambodia's rich cultural identity.",
                date          = "2025-06-25",
                time          = "18:00",
                location      = "AIB Event Hall",
                venue         = "AIB Event Hall",
                category      = "Cultural",
                capacity      = 200,
                organizer     = "AIB Cultural Committee",
                organizerName = "AIB Cultural Committee",
                ticketPrice   = 2.0,
                isPublished   = true
            ),

            Event(
                title         = "FinTech & Banking Innovation Summit",
                description   = "A full-day summit exploring the future of banking, mobile payments, and financial technology in Cambodia. Guest speakers from ACLEDA Bank, National Bank of Cambodia, and leading fintech startups. Networking lunch included.",
                date          = "2025-07-03",
                time          = "08:30",
                location      = "AIB Conference Center",
                venue         = "AIB Conference Center",
                category      = "Tech",
                capacity      = 150,
                organizer     = "AIB Finance Department",
                organizerName = "AIB Finance Department",
                ticketPrice   = 5.0,
                isPublished   = true
            ),

            Event(
                title         = "AIB Inter-Faculty Football Tournament",
                description   = "The annual AIB football championship kicks off with teams representing each faculty. Cheer on your department, enjoy food stalls, and vote for Player of the Tournament. All students and staff are welcome to watch.",
                date          = "2025-07-10",
                time          = "07:30",
                location      = "AIB Sports Ground",
                venue         = "AIB Sports Ground",
                category      = "Sports",
                capacity      = 120,
                organizer     = "AIB Sports Committee",
                organizerName = "AIB Sports Committee",
                ticketPrice   = 1.0,
                isPublished   = true
            ),

            Event(
                title         = "Python for Business Analytics — Bootcamp",
                description   = "A 2-day beginner-friendly bootcamp teaching Python programming for data analysis and business reporting. Topics include pandas, data visualization, and building dashboards. Laptops required. Limited seats — register early.",
                date          = "2025-07-16",
                time          = "09:00",
                location      = "AIB Computer Lab",
                venue         = "AIB Computer Lab",
                category      = "Tech",
                capacity      = 40,
                organizer     = "AIB IT & Data Science Club",
                organizerName = "AIB IT & Data Science Club",
                ticketPrice   = 3.0,
                isPublished   = true
            ),

            Event(
                title         = "Student Wellness & Mental Health Day",
                description   = "A dedicated day for student wellbeing featuring mindfulness sessions, stress management workshops, group yoga, and free consultations with licensed counselors. All activities are free and confidential. Your wellbeing matters.",
                date          = "2025-07-22",
                time          = "09:00",
                location      = "AIB Garden Terrace",
                venue         = "AIB Garden Terrace",
                category      = "Social",
                capacity      = 60,
                organizer     = "AIB Student Affairs Office",
                organizerName = "AIB Student Affairs Office",
                ticketPrice   = 0.0,
                isPublished   = true
            ),

            Event(
                title         = "AIB Alumni Networking Evening",
                description   = "Connect with AIB graduates now working at top firms across Cambodia and the region. Share experiences, explore job opportunities, and build your professional network. Light refreshments served. Business casual dress code.",
                date          = "2025-07-29",
                time          = "17:30",
                location      = "AIB VIP Lounge",
                venue         = "AIB VIP Lounge",
                category      = "Career",
                capacity      = 80,
                organizer     = "AIB Alumni Association",
                organizerName = "AIB Alumni Association",
                ticketPrice   = 0.0,
                isPublished   = true
            ),

            Event(
                title         = "Photography & Visual Storytelling Exhibition",
                description   = "AIB's first student photography exhibition showcasing works that tell stories of Cambodian life, campus moments, and social change. Open voting for the People's Choice Award. All photos will be displayed in the AIB main hallway for one week.",
                date          = "2025-08-05",
                time          = "11:00",
                location      = "AIB Main Hallway Gallery",
                venue         = "AIB Main Hallway Gallery",
                category      = "Cultural",
                capacity      = 80,
                organizer     = "AIB Photography Club",
                organizerName = "AIB Photography Club",
                ticketPrice   = 0.0,
                isPublished   = true
            ),

            Event(
                title         = "Leadership & Communication Masterclass",
                description   = "An interactive masterclass on leadership styles, public speaking, and effective communication in the workplace. Led by a certified leadership coach with 15+ years of experience. Includes group exercises, role-play, and personal feedback sessions.",
                date          = "2025-08-12",
                time          = "10:00",
                location      = "AIB Lecture Hall A",
                venue         = "AIB Lecture Hall A",
                category      = "Academic",
                capacity      = 70,
                organizer     = "AIB Management Department",
                organizerName = "AIB Management Department",
                ticketPrice   = 4.0,
                isPublished   = true
            )
        )

        defaultEvents.forEach { event ->
            val newId = db.eventDao().insertEvent(event)
            seedSeatsIfNeeded(event.copy(id = newId.toInt()))
        }
    }

    suspend fun registerStudent(
        name: String,
        email: String,
        password: String,
        faculty: String
    ): User? {
        val user = User(
            id           = UUID.randomUUID().toString(),
            name         = name,
            email        = email.trim().lowercase(),
            passwordHash = hashPassword(password),
            faculty      = faculty,
            role         = "student"
        )
        val rowId = db.userDao().insertUser(user)
        return if (rowId != -1L) user else null
    }

    suspend fun login(email: String, password: String): User? {
        val user = db.userDao().getUserByEmail(email.trim().lowercase()) ?: return null
        return if (checkPassword(password, user.passwordHash)) user else null
    }

    private fun hashPassword(plain: String): String = plain.hashCode().toString()
    private fun checkPassword(plain: String, hash: String): Boolean =
        plain.hashCode().toString() == hash
}