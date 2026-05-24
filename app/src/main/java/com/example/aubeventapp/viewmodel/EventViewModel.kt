package com.example.aubeventapp.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aubeventapp.data.db.AppDatabase
import com.example.aubeventapp.data.model.*
import com.example.aubeventapp.data.repository.EventRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

class EventViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = EventRepository(AppDatabase.getInstance(app))

    init {
        viewModelScope.launch { repo.seedAdminIfNeeded() }
    }

    val events: StateFlow<List<Event>> = repo.allEvents
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val categories: StateFlow<List<String>> = repo.allCategories
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allRegistrations: StateFlow<List<Registration>> = repo.allRegistrations
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    /* ── Auth state ── */
    private val _currentUserId    = MutableStateFlow("")
    private val _currentUserName  = MutableStateFlow("")
    private val _currentUserEmail = MutableStateFlow("")
    private val _currentUserRole  = MutableStateFlow("student")

    val currentUserId:    String get() = _currentUserId.value
    val currentUserName:  String get() = _currentUserName.value
    val currentUserEmail: String get() = _currentUserEmail.value
    val currentUserRole:  String get() = _currentUserRole.value

    val isAdmin: Boolean get() = _currentUserRole.value == "admin"

    val isAdminFlow: StateFlow<Boolean> = _currentUserRole
        .map { it == "admin" }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /* ── Auth result events ── */
    sealed class AuthResult {
        object Success : AuthResult()
        data class Error(val message: String) : AuthResult()
    }

    private val _authResult = MutableSharedFlow<AuthResult>()
    val authResult: SharedFlow<AuthResult> = _authResult.asSharedFlow()

    fun login(email: String, password: String) = viewModelScope.launch {
        when {
            email.isBlank()    -> _authResult.emit(AuthResult.Error("Enter your email"))
            password.isBlank() -> _authResult.emit(AuthResult.Error("Enter your password"))
            else -> {
                val user = repo.login(email, password)
                if (user == null) {
                    _authResult.emit(AuthResult.Error("Wrong email or password"))
                } else {
                    _currentUserId.value    = user.id
                    _currentUserName.value  = user.name
                    _currentUserEmail.value = user.email
                    _currentUserRole.value  = user.role
                    _authResult.emit(AuthResult.Success)
                }
            }
        }
    }

    fun register(name: String, email: String, password: String, faculty: String) =
        viewModelScope.launch {
            when {
                name.isBlank()      -> _authResult.emit(AuthResult.Error("Enter your name"))
                email.isBlank()     -> _authResult.emit(AuthResult.Error("Enter your email"))
                password.length < 6 -> _authResult.emit(AuthResult.Error("Password needs 6+ characters"))
                faculty.isBlank()   -> _authResult.emit(AuthResult.Error("Select your faculty"))
                else -> {
                    val user = repo.registerStudent(name, email, password, faculty)
                    if (user == null) {
                        _authResult.emit(AuthResult.Error("Email already in use"))
                    } else {
                        _currentUserId.value    = user.id
                        _currentUserName.value  = user.name
                        _currentUserEmail.value = user.email
                        _currentUserRole.value  = "student"
                        _authResult.emit(AuthResult.Success)
                    }
                }
            }
        }

    fun logout() {
        _currentUserId.value    = ""
        _currentUserName.value  = ""
        _currentUserEmail.value = ""
        _currentUserRole.value  = "student"
    }

    /* ── User registrations ── */
    val userRegistrations: StateFlow<List<Registration>> =
        _currentUserId
            .flatMapLatest { uid ->
                if (uid.isBlank()) flowOf(emptyList())
                else repo.getUserRegistrations(uid)
            }
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _selectedEvent   = MutableStateFlow<Event?>(null)
    val selectedEvent: StateFlow<Event?> = _selectedEvent.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun selectEvent(event: Event)  { _selectedEvent.value = event }
    fun clearSelectedEvent()       { _selectedEvent.value = null }
    fun clearSnackbar()            { _snackbarMessage.value = null }
    private fun snack(msg: String) { _snackbarMessage.value = msg }

    /* ── Seats ── */

    /** Live seats for the currently selected event. */
    val seats: StateFlow<List<Seat>> = _selectedEvent
        .flatMapLatest { ev ->
            if (ev == null) flowOf(emptyList())
            else repo.getSeatsForEvent(ev.id)
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    /** Live registrations for the currently selected event (admin view). */
    val eventRegistrations: StateFlow<List<Registration>> = _selectedEvent
        .flatMapLatest { ev ->
            if (ev == null) flowOf(emptyList())
            else repo.getEventRegistrations(ev.id)
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    /** Call when an event detail screen is opened — seeds seats if not yet done. */
    fun ensureSeatsSeeded(event: Event) = viewModelScope.launch {
        repo.seedSeatsIfNeeded(event)
    }

    /* ── Events CRUD ── */

    fun addEvent(
        event: Event,
        posterUri: Uri? = null,
        logoUri: Uri?   = null
    ) = viewModelScope.launch {
        if (!isAdmin) { snack("Only admins can add events"); return@launch }
        val final = event.copy(
            posterUrl = posterUri?.toString() ?: event.posterUrl,
            logoUrl   = logoUri?.toString()   ?: event.logoUrl
        )
        val newId = repo.addEvent(final)
        // Seed seats for the new event immediately
        repo.seedSeatsIfNeeded(final.copy(id = newId.toInt()))
        snack("Event \"${event.title}\" added!")
    }

    fun updateEvent(
        event: Event,
        newPosterUri: Uri? = null,
        newLogoUri: Uri?   = null
    ) = viewModelScope.launch {
        if (!isAdmin) { snack("Only admins can edit events"); return@launch }
        val final = event.copy(
            posterUrl = newPosterUri?.toString() ?: event.posterUrl,
            logoUrl   = newLogoUri?.toString()   ?: event.logoUrl
        )
        repo.updateEvent(final)
        _selectedEvent.value = final
        snack("Event \"${event.title}\" updated")
    }

    fun deleteEvent(event: Event) = viewModelScope.launch {
        if (!isAdmin) { snack("Only admins can delete events"); return@launch }
        repo.deleteEvent(event)
        snack("Event deleted")
    }

    /* ── Registrations ── */

    /**
     * Book [selectedSeats] for the current user on [event].
     * Each seat becomes one Registration row with seatId + seatLabel stored.
     * [paidWith] — last-4 of card for paid events.
     */
    fun registerForEvent(
        event: Event,
        selectedSeats: List<Seat>,
        paidWith: String? = null
    ) = viewModelScope.launch {
        if (selectedSeats.isEmpty()) { snack("Select at least one seat"); return@launch }
        val seatsLeft = event.capacity - event.registeredCount
        if (selectedSeats.size > seatsLeft) {
            snack("Only $seatsLeft seat${if (seatsLeft > 1) "s" else ""} left")
            return@launch
        }
        if (repo.isAlreadyRegistered(event.id, currentUserId)) {
            snack("You're already registered!"); return@launch
        }

        // Insert one Registration row per seat, storing the specific seat chosen
        selectedSeats.forEach { seat ->
            repo.registerForEvent(
                Registration(
                    eventId          = event.id,
                    eventTitle       = event.title,
                    userId           = currentUserId,
                    userName         = currentUserName,
                    userEmail        = currentUserEmail,
                    studentName      = currentUserName,
                    studentEmail     = currentUserEmail,
                    registeredAt     = LocalDate.now().toString(),
                    registrationDate = LocalDate.now().toString(),
                    seatId           = seat.id,
                    seatLabel        = seat.label
                )
            )
            // Mark the seat taken in the seats table
            repo.reserveSeats(listOf(seat.id))
        }

        // Bump registeredCount on the event
        repo.adjustEventRegisteredCount(event.id, selectedSeats.size)

        val seatNames = selectedSeats.joinToString(", ") { it.label }
        val payLabel  = if (paidWith != null) " · Payment recorded" else ""
        snack("Booked seat${if (selectedSeats.size > 1) "s" else ""} $seatNames for \"${event.title}\"!$payLabel")

        // Notify admin
        val totalPaid = if (paidWith != null) event.ticketPrice * selectedSeats.size else 0.0
        _adminNotification.emit(
            BookingNotification(
                studentName = currentUserName,
                eventTitle  = event.title,
                seatLabels  = selectedSeats.map { it.label },
                isPaid      = paidWith != null,
                totalAmount = totalPaid
            )
        )
    }

    fun cancelRegistration(registrationId: Int) = viewModelScope.launch {
        repo.cancelRegistration(registrationId)
        snack("Registration cancelled")
    }

    /* ── Admin booking notifications ── */
    data class BookingNotification(
        val studentName: String,
        val eventTitle: String,
        val seatLabels: List<String>,
        val isPaid: Boolean,
        val totalAmount: Double = 0.0
    )

    private val _adminNotification = MutableSharedFlow<BookingNotification>()
    val adminNotification: SharedFlow<BookingNotification> = _adminNotification.asSharedFlow()

    /* ── Feedback ── */
    fun submitFeedback(eventId: Int, rating: Int, comment: String) = viewModelScope.launch {
        if (comment.isBlank()) { snack("Please write a comment"); return@launch }
        repo.submitFeedback(
            Feedback(
                eventId     = eventId,
                userId      = currentUserId,
                userName    = currentUserName,
                studentName = currentUserName,
                rating      = rating.toFloat(),
                review      = comment,
                comment     = comment,
                submittedAt = LocalDate.now().toString()
            )
        )
        snack("Feedback submitted!")
    }
}