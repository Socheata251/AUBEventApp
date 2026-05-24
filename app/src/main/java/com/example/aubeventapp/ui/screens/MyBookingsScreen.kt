package com.example.aubeventapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.aubeventapp.ui.theme.*
import com.example.aubeventapp.viewmodel.EventViewModel

@Composable
fun MyBookingsScreen(viewModel: EventViewModel) {
    val bookings by viewModel.userRegistrations.collectAsStateWithLifecycle()
    val events   by viewModel.events.collectAsStateWithLifecycle()

    var seatEvent by remember { mutableStateOf<com.example.aubeventapp.data.model.Event?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .background(BgBase)
            .padding(16.dp)
    ) {
        Text("My Bookings", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(Modifier.height(4.dp))
        Text(
            "${bookings.size} booking${if (bookings.size != 1) "s" else ""}",
            fontSize = 13.sp, color = TextSecond
        )
        Spacer(Modifier.height(16.dp))

        if (bookings.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.EventSeat, null, tint = TextMuted, modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("No bookings yet.", color = TextSecond, fontSize = 15.sp)
                    Text("Register for an event to see it here.", color = TextMuted, fontSize = 12.sp)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(bookings) { reg ->
                    val matchedEvent = events.find { it.id == reg.eventId }
                    BookingCard(
                        reg         = reg,
                        onCancel    = { viewModel.cancelRegistration(reg.id) },
                        onViewSeats = { matchedEvent?.let { seatEvent = it } }
                    )
                }
            }
        }
    }

    seatEvent?.let { ev ->
        SeatMapDialog(event = ev, onDismiss = { seatEvent = null })
    }
}

@Composable
private fun BookingCard(
    reg: com.example.aubeventapp.data.model.Registration,
    onCancel: () -> Unit,
    onViewSeats: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(16.dp),
        colors   = CardDefaults.cardColors(containerColor = BgSurface),
        border   = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically,
                modifier              = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.weight(1f)) {
                    Text(reg.eventTitle, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 15.sp)
                    Spacer(Modifier.height(2.dp))
                    Text("Registered: ${reg.registrationDate}", fontSize = 12.sp, color = TextSecond)
                    if (reg.seatLabel.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.EventSeat, null, tint = Pink500, modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Seat ${reg.seatLabel}", fontSize = 12.sp, color = Pink500, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (reg.status == "confirmed")
                        Pink500.copy(0.12f) else RedError.copy(0.10f)
                ) {
                    Text(
                        reg.status.replaceFirstChar { it.uppercase() },
                        fontSize   = 11.sp,
                        color      = if (reg.status == "confirmed") Pink500 else RedError,
                        modifier   = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (reg.studentName.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, null, tint = TextSecond, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(reg.studentName, fontSize = 12.sp, color = TextSecond)
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
            Spacer(Modifier.height(12.dp))

            if (reg.status == "confirmed") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick  = onViewSeats,
                        shape    = RoundedCornerShape(10.dp),
                        border   = androidx.compose.foundation.BorderStroke(1.dp, Pink500.copy(0.4f)),
                        modifier = Modifier.weight(1f),
                        colors   = ButtonDefaults.outlinedButtonColors(contentColor = Pink500)
                    ) {
                        Icon(Icons.Default.EventSeat, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("View Seats", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick  = onCancel,
                        shape    = RoundedCornerShape(10.dp),
                        border   = androidx.compose.foundation.BorderStroke(1.dp, RedError.copy(0.4f)),
                        modifier = Modifier.weight(1f),
                        colors   = ButtonDefaults.outlinedButtonColors(contentColor = RedError)
                    ) {
                        Icon(Icons.Default.Cancel, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Cancel", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SeatMapDialog(
    event: com.example.aubeventapp.data.model.Event,
    onDismiss: () -> Unit
) {
    val totalSeats = event.capacity.coerceAtLeast(1)
    val takenSeats = event.registeredCount.coerceIn(0, totalSeats)
    val cols       = 8
    val rows       = (totalSeats + cols - 1) / cols

    val takenSet = remember(event.id, takenSeats) {
        val rng   = java.util.Random(event.id.toLong())
        val seats = (0 until totalSeats).toMutableList()
        seats.shuffle(rng)
        seats.take(takenSeats).toSet()
    }

    var selectedSeat by remember { mutableStateOf<Int?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape    = RoundedCornerShape(20.dp),
            colors   = CardDefaults.cardColors(containerColor = BgSurface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(event.title, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(4.dp))
                Text("$takenSeats / $totalSeats seats taken", fontSize = 12.sp, color = TextSecond)

                Spacer(Modifier.height(20.dp))

                // Stage bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(bottomStart = 50.dp, bottomEnd = 50.dp))
                        .background(
                            Brush.horizontalGradient(listOf(Pink200, Pink500.copy(0.6f), Pink200))
                        )
                )
                Spacer(Modifier.height(4.dp))
                Text("STAGE / SCREEN", fontSize = 9.sp, color = TextMuted, letterSpacing = 2.sp)
                Spacer(Modifier.height(16.dp))

                // Seat grid
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (row in 0 until rows) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier              = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                ('A' + row).toString(),
                                fontSize  = 10.sp,
                                color     = TextMuted,
                                modifier  = Modifier.size(20.dp).wrapContentHeight(Alignment.CenterVertically),
                                textAlign = TextAlign.Center
                            )
                            val half = cols / 2
                            for (col in 0 until cols) {
                                if (col == half) Spacer(Modifier.width(10.dp))
                                val seatIndex = row * cols + col
                                if (seatIndex >= totalSeats) { Spacer(Modifier.size(22.dp)); continue }
                                val isTaken    = seatIndex in takenSet
                                val isSelected = selectedSeat == seatIndex
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                                        .background(
                                            when {
                                                isSelected -> Pink500
                                                isTaken    -> BorderMid.copy(alpha = 0.5f)
                                                else       -> Pink50
                                            }
                                        )
                                        .border(
                                            0.5.dp,
                                            when {
                                                isSelected -> Pink400
                                                isTaken    -> BorderLight
                                                else       -> GreenSuccess.copy(alpha = 0.4f)
                                            },
                                            RoundedCornerShape(4.dp)
                                        )
                                        .then(
                                            if (!isTaken) Modifier.clickable {
                                                selectedSeat = if (selectedSeat == seatIndex) null else seatIndex
                                            } else Modifier
                                        )
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Legend
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    LegendDot(Pink50, GreenSuccess.copy(0.4f), "Available")
                    LegendDot(BorderMid.copy(0.5f), BorderLight, "Taken")
                    LegendDot(Pink500, Pink400, "Selected")
                }

                if (selectedSeat != null) {
                    Spacer(Modifier.height(16.dp))
                    val r = selectedSeat!! / cols
                    val c = selectedSeat!! % cols + 1
                    Surface(
                        shape    = RoundedCornerShape(10.dp),
                        color    = Pink500.copy(0.10f),
                        modifier = Modifier.border(0.5.dp, Pink500.copy(0.3f), RoundedCornerShape(10.dp))
                    ) {
                        Text(
                            "Seat ${('A' + r)}$c selected",
                            color      = Pink500,
                            fontSize   = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier   = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick  = onDismiss,
                    shape    = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors   = ButtonDefaults.buttonColors(containerColor = Pink100, contentColor = Pink500)
                ) { Text("Close") }
            }
        }
    }
}

@Composable
private fun LegendDot(fill: Color, border: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(fill)
                .border(0.5.dp, border, RoundedCornerShape(3.dp))
        )
        Text(label, fontSize = 10.sp, color = TextSecond)
    }
}