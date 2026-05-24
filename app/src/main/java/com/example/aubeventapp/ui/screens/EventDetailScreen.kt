package com.example.aubeventapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.aubeventapp.data.model.Event
import com.example.aubeventapp.data.model.Registration
import com.example.aubeventapp.data.model.Seat
import com.example.aubeventapp.ui.components.CategoryBadge
import com.example.aubeventapp.ui.components.CapacityBar
import com.example.aubeventapp.ui.components.categoryColor
import com.example.aubeventapp.ui.components.categoryEmoji
import com.example.aubeventapp.ui.theme.*
import com.example.aubeventapp.viewmodel.EventViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailScreen(
    event: Event,
    viewModel: EventViewModel,
    onBack: () -> Unit,
    onEditClick: () -> Unit = {}
) {
    var showRegDialog     by remember { mutableStateOf(false) }
    var showDelDialog     by remember { mutableStateOf(false) }
    var showPaymentDialog by remember { mutableStateOf(false) }
    var showSeatMapAdmin  by remember { mutableStateOf(false) }
    var feedbackText      by remember { mutableStateOf("") }
    var rating            by remember { mutableIntStateOf(5) }
    val catColor          = categoryColor(event.category)

    val isAdmin   by viewModel.isAdminFlow.collectAsStateWithLifecycle()
    val seatsLeft = event.capacity - event.registeredCount
    val isFull    = seatsLeft <= 0
    val isPaid    = event.ticketPrice > 0.0

    val allSeats          by viewModel.seats.collectAsStateWithLifecycle()
    val eventRegistrations by viewModel.eventRegistrations.collectAsStateWithLifecycle()

    // Seed seats when screen opens
    LaunchedEffect(event.id) {
        viewModel.ensureSeatsSeeded(event)
    }

    Scaffold(
        containerColor = BgBase,
        topBar = {
            TopAppBar(
                title  = { Text(event.title, color = TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgSurface),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Pink500)
                    }
                },
                actions = {
                    if (isAdmin) {
                        IconButton(onClick = { showDelDialog = true }) {
                            Icon(Icons.Default.Delete, "Delete", tint = Pink500)
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {

            /* ── Poster + Logo header ── */
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(Pink50, catColor.copy(alpha = 0.2f), Pink100)
                        )
                    )
            ) {
                if (event.posterUrl.isNotBlank()) {
                    coil.compose.AsyncImage(
                        model              = event.posterUrl,
                        contentDescription = "Event Poster",
                        modifier           = Modifier.fillMaxSize(),
                        contentScale       = androidx.compose.ui.layout.ContentScale.Crop
                    )
                    Box(Modifier.fillMaxSize().background(Pink50.copy(alpha = 0.3f)))
                } else {
                    Text(
                        categoryEmoji(event.category),
                        fontSize = 80.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .align(Alignment.BottomCenter)
                        .background(Brush.verticalGradient(listOf(BgBase.copy(0f), BgBase)))
                )

                Box(Modifier.padding(12.dp).align(Alignment.TopStart)) {
                    CategoryBadge(event.category)
                }

                if (isPaid) {
                    Surface(
                        shape    = RoundedCornerShape(8.dp),
                        color    = GreenSuccess.copy(alpha = 0.9f),
                        modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                    ) {
                        Row(
                            modifier          = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AttachMoney, null, tint = Color.White, modifier = Modifier.size(12.dp))
                            Text(
                                "${"%.0f".format(event.ticketPrice)} USD",
                                fontSize   = 11.sp,
                                color      = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else if (isAdmin) {
                    Surface(
                        shape    = RoundedCornerShape(8.dp),
                        color    = Pink500.copy(alpha = 0.9f),
                        modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                    ) {
                        Row(
                            modifier          = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, null, tint = Color.White, modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Admin", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 16.dp, bottom = 16.dp)
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(BgSurface)
                        .border(2.dp, Pink300.copy(0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (event.logoUrl.isNotBlank()) {
                        coil.compose.AsyncImage(
                            model              = event.logoUrl,
                            contentDescription = "Organizer Logo",
                            modifier           = Modifier.fillMaxSize(),
                            contentScale       = androidx.compose.ui.layout.ContentScale.Crop
                        )
                    } else {
                        Text(
                            event.organizerName.take(1).uppercase(),
                            fontSize   = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color      = Pink500
                        )
                    }
                }
            }

            /* ── Content ── */
            Column(Modifier.padding(16.dp)) {

                Text(event.title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text("Organized by ${event.organizerName}", fontSize = 13.sp, color = TextSecond)

                Spacer(Modifier.height(16.dp))

                Card(
                    shape  = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BgSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        InfoRow(Icons.Default.CalendarToday, "Date",     event.date)
                        InfoRow(Icons.Default.Schedule,      "Time",     event.time)
                        InfoRow(Icons.Default.LocationOn,    "Venue",    event.venue)
                        InfoRow(Icons.Default.Category,      "Category", event.category)
                        if (isPaid) {
                            InfoRow(Icons.Default.AttachMoney, "Ticket Price", "${"%.2f".format(event.ticketPrice)} USD per seat")
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Card(
                    shape  = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BgSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Text("Availability", fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Text(
                                "$seatsLeft seats left",
                                fontSize   = 13.sp,
                                color      = when {
                                    isFull         -> RedError
                                    seatsLeft <= 5 -> OrangeWarn
                                    else           -> GreenSuccess
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        CapacityBar(registered = event.registeredCount, capacity = event.capacity)
                        Text(
                            "${event.registeredCount} / ${event.capacity} registered",
                            fontSize = 12.sp,
                            color    = TextSecond
                        )
                    }
                }

                if (event.description.isNotBlank()) {
                    Spacer(Modifier.height(16.dp))
                    Text("About", fontWeight = FontWeight.SemiBold, color = TextPrimary, fontSize = 16.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(event.description, color = TextSecond, fontSize = 14.sp, lineHeight = 22.sp)
                }

                Spacer(Modifier.height(24.dp))

                // Register / Full button — students only
                if (!isAdmin) {
                    Button(
                        onClick  = {
                            if (!isFull) {
                                if (isPaid) showPaymentDialog = true
                                else showRegDialog = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape    = RoundedCornerShape(12.dp),
                        enabled  = !isFull,
                        colors   = ButtonDefaults.buttonColors(
                            containerColor         = if (isFull) BgSurface2 else if (isPaid) GreenSuccess else Pink500,
                            contentColor           = if (isFull) TextMuted else Color.White,
                            disabledContainerColor = BgSurface2,
                            disabledContentColor   = TextMuted
                        )
                    ) {
                        Icon(
                            if (isFull) Icons.Default.Block
                            else if (isPaid) Icons.Default.Payment
                            else Icons.Default.EventSeat,
                            null, modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            when {
                                isFull -> "Event Full"
                                isPaid -> "Choose Seats & Pay"
                                else   -> "Choose Your Seat"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Edit + Delete row — admin only
                if (isAdmin) {
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick  = onEditClick,
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape    = RoundedCornerShape(12.dp),
                            border   = androidx.compose.foundation.BorderStroke(1.dp, Pink500)
                        ) {
                            Icon(Icons.Default.Edit, null, tint = Pink500, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Edit Event", color = Pink500, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick  = { showDelDialog = true },
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape    = RoundedCornerShape(12.dp),
                            colors   = ButtonDefaults.buttonColors(
                                containerColor = RedError.copy(alpha = 0.10f),
                                contentColor   = RedError
                            )
                        ) {
                            Icon(Icons.Default.Delete, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Delete", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                // ── Admin: Attendees + Seat Map ──────────────────────
                if (isAdmin) {
                    Spacer(Modifier.height(20.dp))

                    // Section header row
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment      = Alignment.CenterVertically,
                            horizontalArrangement  = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                Modifier.size(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(AcademicColor)
                            )
                            Icon(
                                Icons.Default.Group, null,
                                tint     = AcademicColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                "Registered Attendees",
                                fontWeight = FontWeight.SemiBold,
                                color      = TextPrimary,
                                fontSize   = 15.sp
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = AcademicColor.copy(alpha = 0.12f)
                        ) {
                            Text(
                                "${eventRegistrations.count { it.status == "confirmed" }}/${event.capacity}",
                                modifier   = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                fontSize   = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color      = AcademicColor
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    if (eventRegistrations.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(BgSurface)
                                .border(1.dp, BorderLight, RoundedCornerShape(12.dp))
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.EventSeat, null,
                                    tint     = TextMuted,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text("No registrations yet", color = TextMuted, fontSize = 13.sp)
                            }
                        }
                    } else {
                        // Attendee list — show all confirmed registrations
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(BgSurface)
                                .border(1.dp, BorderLight, RoundedCornerShape(14.dp))
                        ) {
                            val confirmed = eventRegistrations.filter { it.status == "confirmed" }
                            confirmed.forEachIndexed { idx, reg ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment     = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Avatar circle
                                    Box(
                                        modifier         = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Pink500.copy(alpha = 0.12f))
                                            .border(1.dp, Pink300.copy(alpha = 0.4f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            (reg.studentName.ifBlank { reg.userName })
                                                .take(1).uppercase(),
                                            fontSize   = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color      = Pink500
                                        )
                                    }
                                    // Name + email
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            reg.studentName.ifBlank { reg.userName },
                                            fontSize   = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color      = TextPrimary
                                        )
                                        Text(
                                            reg.studentEmail.ifBlank { reg.userEmail },
                                            fontSize = 11.sp,
                                            color    = TextMuted
                                        )
                                        if (reg.faculty.isNotBlank()) {
                                            Text(
                                                reg.faculty,
                                                fontSize = 10.sp,
                                                color    = TextSecond
                                            )
                                        }
                                    }
                                    // Seat badge
                                    if (reg.seatLabel.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = GreenSuccess.copy(alpha = 0.10f)
                                        ) {
                                            Row(
                                                modifier          = Modifier
                                                    .border(1.dp, GreenSuccess.copy(alpha = 0.28f), RoundedCornerShape(8.dp))
                                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.EventSeat, null,
                                                    tint     = GreenSuccess,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                                Text(
                                                    reg.seatLabel,
                                                    fontSize   = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color      = GreenSuccess
                                                )
                                            }
                                        }
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = OrangeWarn.copy(alpha = 0.08f)
                                        ) {
                                            Text(
                                                "No seat",
                                                modifier   = Modifier
                                                    .border(1.dp, OrangeWarn.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                                fontSize   = 11.sp,
                                                color      = OrangeWarn
                                            )
                                        }
                                    }
                                }
                                if (idx < confirmed.size - 1) {
                                    HorizontalDivider(
                                        modifier  = Modifier.padding(horizontal = 14.dp),
                                        color     = BorderLight,
                                        thickness = 0.5.dp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // View Seat Map button — admin read-only overview
                    OutlinedButton(
                        onClick  = { showSeatMapAdmin = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape    = RoundedCornerShape(12.dp),
                        border   = androidx.compose.foundation.BorderStroke(1.dp, AcademicColor.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            Icons.Default.GridView, null,
                            tint     = AcademicColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "View Seat Map  (${allSeats.count { it.isTaken }} taken · ${allSeats.count { !it.isTaken }} free)",
                            color      = AcademicColor,
                            fontWeight = FontWeight.SemiBold,
                            fontSize   = 13.sp
                        )
                    }
                }
                Text("Leave Feedback", fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Rating:", color = TextSecond, fontSize = 13.sp)
                    Spacer(Modifier.width(8.dp))
                    (1..5).forEach { star ->
                        IconButton(onClick = { rating = star }, modifier = Modifier.size(32.dp)) {
                            Icon(
                                if (star <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                                null, tint = Pink500
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value         = feedbackText,
                    onValueChange = { feedbackText = it },
                    label         = { Text("Comment") },
                    modifier      = Modifier.fillMaxWidth(),
                    shape         = RoundedCornerShape(12.dp),
                    maxLines      = 3,
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = Pink500,
                        unfocusedBorderColor = BorderLight,
                        focusedLabelColor    = Pink500,
                        unfocusedLabelColor  = TextSecond,
                        cursorColor          = Pink500,
                        focusedTextColor     = TextPrimary,
                        unfocusedTextColor   = TextPrimary
                    )
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        viewModel.submitFeedback(event.id, rating, feedbackText)
                        feedbackText = ""
                        rating = 5
                    },
                    shape  = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Pink100, contentColor = Pink500)
                ) {
                    Icon(Icons.Default.Send, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Submit Feedback")
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    /* ── Free event seat picker ── */
    if (showRegDialog) {
        SeatMapDialog(
            event     = event,
            allSeats  = allSeats,
            isPaid    = false,
            onConfirm = { chosen ->
                viewModel.registerForEvent(event, selectedSeats = chosen)
                showRegDialog = false
            },
            onDismiss = { showRegDialog = false }
        )
    }

    /* ── Paid event seat picker → payment ── */
    if (showPaymentDialog) {
        PaymentDialog(
            event     = event,
            allSeats  = allSeats,
            onConfirm = { chosen, cardNumber, cardName ->
                viewModel.registerForEvent(event, selectedSeats = chosen, paidWith = cardNumber)
                showPaymentDialog = false
            },
            onDismiss = { showPaymentDialog = false }
        )
    }

    /* ── Admin: Read-only seat map overview ── */
    if (showSeatMapAdmin) {
        AdminSeatMapDialog(
            event    = event,
            allSeats = allSeats,
            onDismiss = { showSeatMapAdmin = false }
        )
    }

    if (showDelDialog) {        AlertDialog(
        onDismissRequest = { showDelDialog = false },
        containerColor   = BgSurface,
        title   = { Text("Delete Event", color = TextPrimary) },
        text    = { Text("This cannot be undone.", color = TextSecond) },
        confirmButton = {
            TextButton(onClick = {
                viewModel.deleteEvent(event)
                showDelDialog = false
                onBack()
            }) { Text("Delete", color = RedError) }
        },
        dismissButton = {
            TextButton(onClick = { showDelDialog = false }) { Text("Cancel", color = TextSecond) }
        }
    )
    }
}

/* ════════════════════════════════════════════════════
   SEAT MAP DIALOG  — visual grid of seats
   ════════════════════════════════════════════════════ */
@Composable
private fun SeatMapDialog(
    event: Event,
    allSeats: List<Seat>,
    isPaid: Boolean,
    onConfirm: (List<Seat>) -> Unit,
    onDismiss: () -> Unit
) {
    val selectedSeats = remember { mutableStateListOf<Seat>() }
    val seatsLeft  = event.capacity - event.registeredCount
    val maxAllowed = minOf(seatsLeft, 10)
    val rows       = allSeats.groupBy { it.row }.entries.sortedBy { it.key }
    val takenCount = allSeats.count { it.isTaken }
    val freeCount  = allSeats.count { !it.isTaken }

    Dialog(
        onDismissRequest = onDismiss,
        properties       = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress      = true,
            dismissOnClickOutside   = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter
        ) {
            Card(
                shape    = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                colors   = CardDefaults.cardColors(containerColor = BgSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.92f)
                    .clickable(enabled = false) {}   // absorb clicks so sheet doesn't dismiss
            ) {
                Column(
                    modifier            = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // ── Drag handle ──
                    Box(
                        Modifier
                            .padding(top = 10.dp)
                            .size(width = 40.dp, height = 4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(BorderMid)
                    )

                    // ── Header ──
                    Column(
                        modifier            = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.EventSeat, null, tint = Pink500, modifier = Modifier.size(30.dp))
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Pick Your Seat${if (maxAllowed > 1) "s" else ""}",
                            fontWeight = FontWeight.Bold,
                            color      = TextPrimary,
                            fontSize   = 18.sp
                        )
                        Text(
                            event.title,
                            color     = TextSecond,
                            fontSize  = 12.sp,
                            textAlign = TextAlign.Center,
                            maxLines  = 1,
                            overflow  = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }

                    // ── Stats bar ──
                    Row(
                        modifier              = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(BgSurface2)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(allSeats.size.toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("Total", fontSize = 10.sp, color = TextMuted)
                        }
                        Box(Modifier.width(1.dp).height(28.dp).background(BorderLight))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(freeCount.toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GreenSuccess)
                            Text("Available", fontSize = 10.sp, color = TextMuted)
                        }
                        Box(Modifier.width(1.dp).height(28.dp).background(BorderLight))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(takenCount.toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RedError)
                            Text("Taken", fontSize = 10.sp, color = TextMuted)
                        }
                        Box(Modifier.width(1.dp).height(28.dp).background(BorderLight))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                if (selectedSeats.isEmpty()) "0" else selectedSeats.size.toString(),
                                fontSize   = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color      = Pink500
                            )
                            Text("Selected", fontSize = 10.sp, color = TextMuted)
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // ── Legend ──
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally),
                        modifier              = Modifier.fillMaxWidth()
                    ) {
                        SeatLegend(color = Pink100,    border = Pink300,    label = "Available")
                        SeatLegend(color = Pink500,    border = Pink500,    label = "Selected")
                        SeatLegend(color = BgSurface2, border = BorderLight, label = "Taken", textColor = TextMuted)
                    }

                    Spacer(Modifier.height(10.dp))

                    // ── Stage ──
                    Surface(
                        shape    = RoundedCornerShape(6.dp),
                        color    = Pink200.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .padding(horizontal = 20.dp)
                    ) {
                        Text(
                            "🎭  STAGE",
                            textAlign  = TextAlign.Center,
                            fontSize   = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color      = Pink500,
                            modifier   = Modifier.padding(vertical = 6.dp)
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    // ── Full scrollable seat grid ──
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rows.forEach { (rowLabel, rowSeats) ->
                            Row(
                                modifier              = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                verticalAlignment     = Alignment.CenterVertically
                            ) {
                                // Row label
                                Text(
                                    rowLabel,
                                    fontSize   = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color      = TextSecond,
                                    modifier   = Modifier.width(20.dp),
                                    textAlign  = TextAlign.Center
                                )
                                rowSeats.sortedBy { it.col }.forEach { seat ->
                                    val isSelected  = seat in selectedSeats
                                    val isTaken     = seat.isTaken
                                    val bgColor     = when { isTaken -> BgSurface2; isSelected -> Pink500; else -> Pink100 }
                                    val borderColor = when { isTaken -> BorderLight; isSelected -> Pink400; else -> Pink300 }
                                    val textColor   = when { isTaken -> TextMuted;   isSelected -> Color.White; else -> Pink500 }

                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(bgColor)
                                            .border(1.5.dp, borderColor, RoundedCornerShape(8.dp))
                                            .clickable(enabled = !isTaken) {
                                                if (isSelected) selectedSeats.remove(seat)
                                                else if (selectedSeats.size < maxAllowed) selectedSeats.add(seat)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                rowLabel,
                                                fontSize   = 7.sp,
                                                color      = textColor.copy(alpha = 0.7f),
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                seat.col.toString(),
                                                fontSize   = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color      = textColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    // ── Bottom action area ──
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BgSurface)
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Selection pill
                        if (selectedSeats.isNotEmpty()) {
                            Surface(
                                shape    = RoundedCornerShape(10.dp),
                                color    = Pink500.copy(0.08f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Pink300.copy(0.5f), RoundedCornerShape(10.dp))
                            ) {
                                Row(
                                    Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment     = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Selected: ${selectedSeats.joinToString(", ") { it.label }}",
                                        fontSize   = 13.sp,
                                        color      = Pink500,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier   = Modifier.weight(1f),
                                        maxLines   = 2,
                                        overflow   = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${selectedSeats.size}/$maxAllowed",
                                        fontSize = 12.sp,
                                        color    = TextSecond
                                    )
                                }
                            }
                        }

                        // Confirm button
                        Button(
                            onClick  = { if (selectedSeats.isNotEmpty()) onConfirm(selectedSeats.toList()) },
                            enabled  = selectedSeats.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape    = RoundedCornerShape(14.dp),
                            colors   = ButtonDefaults.buttonColors(
                                containerColor         = Pink500,
                                contentColor           = Color.White,
                                disabledContainerColor = BgSurface2,
                                disabledContentColor   = TextMuted
                            )
                        ) {
                            Icon(Icons.Default.HowToReg, null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (selectedSeats.isEmpty()) "Select a seat to continue"
                                else "Confirm ${selectedSeats.size} Seat${if (selectedSeats.size > 1) "s" else ""}",
                                fontWeight = FontWeight.Bold,
                                fontSize   = 15.sp
                            )
                        }

                        TextButton(
                            onClick  = onDismiss,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cancel", color = TextSecond, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeatLegend(
    color: Color,
    border: Color,
    label: String,
    textColor: Color = TextSecond
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            Modifier
                .size(14.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
                .border(1.dp, border, RoundedCornerShape(3.dp))
        )
        Text(label, fontSize = 10.sp, color = textColor)
    }
}

/* ════════════════════════════════════════════════════
   PAYMENT DIALOG — seat map + card details
   ════════════════════════════════════════════════════ */
@Composable
private fun PaymentDialog(
    event: Event,
    allSeats: List<Seat>,
    onConfirm: (List<Seat>, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedSeats = remember { mutableStateListOf<Seat>() }
    var cardNumber by remember { mutableStateOf("") }
    var cardName   by remember { mutableStateOf("") }
    var cardExpiry by remember { mutableStateOf("") }
    var cardCvv    by remember { mutableStateOf("") }
    var step       by remember { mutableIntStateOf(1) }

    val seatsLeft  = event.capacity - event.registeredCount
    val maxAllowed = minOf(seatsLeft, 10)
    val total      = event.ticketPrice * selectedSeats.size

    val rows = allSeats.groupBy { it.row }.entries.sortedBy { it.key }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor   = Pink500,
        unfocusedBorderColor = BorderLight,
        focusedLabelColor    = Pink500,
        unfocusedLabelColor  = TextSecond,
        cursorColor          = Pink500,
        focusedTextColor     = TextPrimary,
        unfocusedTextColor   = TextPrimary
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape    = RoundedCornerShape(20.dp),
            colors   = CardDefaults.cardColors(containerColor = BgSurface),
            modifier = Modifier.fillMaxWidth().border(1.dp, BorderLight, RoundedCornerShape(20.dp))
        ) {
            Column(Modifier.padding(20.dp)) {

                // Step indicator
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    StepDot(1, step, "Seats")
                    Box(Modifier.width(32.dp).height(1.dp).background(if (step >= 2) Pink500 else BorderLight))
                    StepDot(2, step, "Payment")
                }

                Spacer(Modifier.height(16.dp))

                if (step == 1) {
                    // ── Step 1: seat selection ──
                    Text("Choose Your Seats", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 17.sp)
                    Text("${event.title} · ${"%.2f".format(event.ticketPrice)} USD/seat",
                        color = GreenSuccess, fontSize = 12.sp)

                    Spacer(Modifier.height(8.dp))

                    // Legend
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SeatLegend(color = Pink100, border = Pink300, label = "Available")
                        SeatLegend(color = Pink500, border = Pink500, label = "Selected")
                        SeatLegend(color = BgSurface2, border = BorderLight, label = "Taken", textColor = TextMuted)
                    }

                    Spacer(Modifier.height(4.dp))

                    // Stage
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Pink200.copy(0.5f),
                        modifier = Modifier.fillMaxWidth(0.6f).align(Alignment.CenterHorizontally)
                    ) {
                        Text("🎭  STAGE", textAlign = TextAlign.Center, fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold, color = Pink500,
                            modifier = Modifier.padding(vertical = 4.dp))
                    }
                    Spacer(Modifier.height(6.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        rows.forEach { (rowLabel, rowSeats) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(rowLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                    color = TextSecond, modifier = Modifier.width(16.dp), textAlign = TextAlign.Center)
                                rowSeats.sortedBy { it.col }.forEach { seat ->
                                    val isSelected = seat in selectedSeats
                                    val isTaken    = seat.isTaken
                                    val bgColor    = when { isTaken -> BgSurface2; isSelected -> Pink500; else -> Pink100 }
                                    val bdColor    = when { isTaken -> BorderLight; isSelected -> Pink400; else -> Pink300 }
                                    val txtColor   = when { isTaken -> TextMuted; isSelected -> Color.White; else -> Pink500 }

                                    Box(
                                        modifier = Modifier.size(30.dp).clip(RoundedCornerShape(5.dp))
                                            .background(bgColor).border(1.dp, bdColor, RoundedCornerShape(5.dp))
                                            .clickable(enabled = !isTaken) {
                                                if (isSelected) selectedSeats.remove(seat)
                                                else if (selectedSeats.size < maxAllowed) selectedSeats.add(seat)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(seat.col.toString(), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = txtColor)
                                    }
                                }
                            }
                        }
                    }

                    if (selectedSeats.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GreenSuccess.copy(0.08f),
                            modifier = Modifier.fillMaxWidth().border(1.dp, GreenSuccess.copy(0.3f), RoundedCornerShape(8.dp))
                        ) {
                            Row(
                                Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Seats: ${selectedSeats.joinToString(", ") { it.label }}",
                                    color = TextSecond, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                Text("${"%.2f".format(total)} USD",
                                    color = GreenSuccess, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick  = { if (selectedSeats.isNotEmpty()) step = 2 },
                        enabled  = selectedSeats.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape    = RoundedCornerShape(12.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = Pink500, contentColor = Color.White)
                    ) {
                        Text("Continue to Payment", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Default.ChevronRight, null, modifier = Modifier.size(18.dp))
                    }

                } else {
                    // ── Step 2: payment ──
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Lock, null, tint = GreenSuccess, modifier = Modifier.size(16.dp))
                        Text("Secure Payment", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 17.sp)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${selectedSeats.size} seat${if (selectedSeats.size > 1) "s" else ""} (${selectedSeats.joinToString(", ") { it.label }}) · ${"%.2f".format(total)} USD",
                        color = Pink500, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(14.dp))

                    OutlinedTextField(
                        value         = cardName,
                        onValueChange = { cardName = it },
                        label         = { Text("Cardholder Name") },
                        leadingIcon   = { Icon(Icons.Default.Person, null, tint = Pink500) },
                        modifier      = Modifier.fillMaxWidth(),
                        shape         = RoundedCornerShape(12.dp),
                        colors        = fieldColors
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value         = cardNumber,
                        onValueChange = { if (it.length <= 16) cardNumber = it.filter { c -> c.isDigit() } },
                        label         = { Text("Card Number") },
                        leadingIcon   = { Icon(Icons.Default.CreditCard, null, tint = Pink500) },
                        placeholder   = { Text("1234 5678 9012 3456", color = TextMuted) },
                        modifier      = Modifier.fillMaxWidth(),
                        shape         = RoundedCornerShape(12.dp),
                        colors        = fieldColors,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                        )
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value         = cardExpiry,
                            onValueChange = { input ->
                                val digits = input.filter { it.isDigit() }.take(4)
                                cardExpiry = when {
                                    digits.length >= 3 -> digits.substring(0, 2) + "/" + digits.substring(2)
                                    else               -> digits
                                }
                            },
                            label           = { Text("MM/YY") },
                            placeholder     = { Text("MM/YY") },
                            modifier        = Modifier.weight(1f),
                            shape           = RoundedCornerShape(12.dp),
                            colors          = fieldColors,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                            )
                        )
                        OutlinedTextField(
                            value         = cardCvv,
                            onValueChange = { if (it.length <= 3) cardCvv = it.filter { c -> c.isDigit() } },
                            label         = { Text("CVV") },
                            modifier      = Modifier.weight(1f),
                            shape         = RoundedCornerShape(12.dp),
                            colors        = fieldColors,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword
                            )
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    val canPay = cardName.isNotBlank() && cardNumber.length == 16 &&
                            cardExpiry.length >= 4 && cardCvv.length == 3

                    Button(
                        onClick  = { if (canPay) onConfirm(selectedSeats.toList(), cardNumber, cardName) },
                        enabled  = canPay,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape    = RoundedCornerShape(12.dp),
                        colors   = ButtonDefaults.buttonColors(
                            containerColor         = GreenSuccess,
                            contentColor           = Color.White,
                            disabledContainerColor = BgSurface2,
                            disabledContentColor   = TextMuted
                        )
                    ) {
                        Icon(Icons.Default.Payment, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Pay ${"%.2f".format(total)} USD", fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = { step = 1 }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.ArrowBack, null, tint = TextSecond, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Back", color = TextSecond)
                    }
                }

                if (step == 1) {
                    Spacer(Modifier.height(4.dp))
                    TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                        Text("Cancel", color = TextSecond)
                    }
                }
            }
        }
    }
}

@Composable
private fun StepDot(stepNum: Int, currentStep: Int, label: String) {
    val active = currentStep >= stepNum
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (active) Pink500 else BgSurface2)
                .border(1.dp, if (active) Pink400 else BorderLight, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (currentStep > stepNum) {
                Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
            } else {
                Text(stepNum.toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else TextMuted)
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 9.sp, color = if (active) Pink500 else TextMuted)
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    if (value.isBlank()) return
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(Pink500.copy(alpha = 0.10f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = Pink500, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(label, fontSize = 11.sp, color = TextSecond)
            Text(value, fontSize = 14.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
        }
    }
}

/* ════════════════════════════════════════════════════
   ADMIN SEAT MAP DIALOG  — read-only overview for admin
   ════════════════════════════════════════════════════ */
@Composable
private fun AdminSeatMapDialog(
    event: Event,
    allSeats: List<Seat>,
    onDismiss: () -> Unit
) {
    val takenCount = allSeats.count { it.isTaken }
    val freeCount  = allSeats.count { !it.isTaken }
    val rows       = allSeats.groupBy { it.row }.entries.sortedBy { it.key }

    Dialog(
        onDismissRequest = onDismiss,
        properties       = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress      = true,
            dismissOnClickOutside   = true
        )
    ) {
        Box(
            modifier         = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter
        ) {
            Card(
                shape    = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                colors   = CardDefaults.cardColors(containerColor = BgSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.92f)
                    .clickable(enabled = false) {}
            ) {
                Column(
                    modifier            = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Drag handle
                    Box(
                        Modifier
                            .padding(top = 10.dp)
                            .size(width = 40.dp, height = 4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(BorderMid)
                    )

                    // Header
                    Column(
                        modifier            = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.GridView, null, tint = AcademicColor, modifier = Modifier.size(24.dp))
                            Text("Seat Map Overview", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 18.sp)
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(event.title, color = TextSecond, fontSize = 12.sp, textAlign = TextAlign.Center, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    }

                    // Stats bar
                    Row(
                        modifier              = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(BgSurface2)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(allSeats.size.toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("Total", fontSize = 10.sp, color = TextMuted)
                        }
                        Box(Modifier.width(1.dp).height(28.dp).background(BorderLight))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(takenCount.toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RedError)
                            Text("Taken", fontSize = 10.sp, color = TextMuted)
                        }
                        Box(Modifier.width(1.dp).height(28.dp).background(BorderLight))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(freeCount.toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GreenSuccess)
                            Text("Free", fontSize = 10.sp, color = TextMuted)
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Legend
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally),
                        modifier              = Modifier.fillMaxWidth()
                    ) {
                        SeatLegend(color = GreenSuccess.copy(alpha = 0.15f), border = GreenSuccess.copy(alpha = 0.5f), label = "Free")
                        SeatLegend(color = RedError.copy(alpha = 0.15f),     border = RedError.copy(alpha = 0.5f),     label = "Taken", textColor = RedError)
                    }

                    Spacer(Modifier.height(10.dp))

                    // Stage
                    Surface(
                        shape    = RoundedCornerShape(6.dp),
                        color    = Pink200.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth(0.55f)
                    ) {
                        Text(
                            "🎭  STAGE",
                            textAlign  = TextAlign.Center,
                            fontSize   = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color      = Pink500,
                            modifier   = Modifier.padding(vertical = 6.dp)
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    // Full scrollable read-only seat grid
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rows.forEach { (rowLabel, rowSeats) ->
                            Row(
                                modifier              = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                verticalAlignment     = Alignment.CenterVertically
                            ) {
                                Text(
                                    rowLabel,
                                    fontSize   = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color      = TextSecond,
                                    modifier   = Modifier.width(20.dp),
                                    textAlign  = TextAlign.Center
                                )
                                rowSeats.sortedBy { it.col }.forEach { seat ->
                                    val isTaken     = seat.isTaken
                                    val bgColor     = if (isTaken) RedError.copy(alpha = 0.13f)    else GreenSuccess.copy(alpha = 0.10f)
                                    val borderColor = if (isTaken) RedError.copy(alpha = 0.40f)    else GreenSuccess.copy(alpha = 0.38f)
                                    val iconTint    = if (isTaken) RedError                        else GreenSuccess
                                    val labelColor  = if (isTaken) RedError                        else GreenSuccess

                                    Box(
                                        modifier         = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(bgColor)
                                            .border(1.5.dp, borderColor, RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            if (isTaken) {
                                                Icon(Icons.Default.Person, null, tint = iconTint, modifier = Modifier.size(14.dp))
                                            } else {
                                                Text(rowLabel, fontSize = 7.sp, color = labelColor.copy(alpha = 0.7f), fontWeight = FontWeight.Medium)
                                                Text(seat.col.toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = labelColor)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    // Close button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BgSurface)
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        TextButton(
                            onClick  = onDismiss,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Close", color = TextSecond, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        }
                    }
                }
            }
        }
    }
}