package com.example.aubeventapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.aubeventapp.data.model.Event
import com.example.aubeventapp.data.model.Registration
import com.example.aubeventapp.ui.components.categoryColor
import com.example.aubeventapp.ui.theme.*
import com.example.aubeventapp.viewmodel.EventViewModel

@Composable
fun DashboardScreen(viewModel: EventViewModel) {
    val events           by viewModel.events.collectAsStateWithLifecycle()
    val categories       by viewModel.categories.collectAsStateWithLifecycle()
    val allRegistrations by viewModel.allRegistrations.collectAsStateWithLifecycle()

    // Build a map: eventId → list of confirmed registrations
    val regsByEvent = allRegistrations
        .filter { it.status == "confirmed" }
        .groupBy { it.eventId }

    val totalEvents    = events.size
    val totalCapacity  = events.sumOf { it.capacity }
    val totalRegistered = allRegistrations.count { it.status == "confirmed" }
    val fillRate       = if (totalCapacity > 0)
        (totalRegistered.toFloat() / totalCapacity * 100).toInt() else 0
    val syncedCount    = events.count { it.isSynced }
    val unsyncedCount  = totalEvents - syncedCount
    val freeEvents     = events.count { it.ticketPrice == 0.0 }
    val paidEvents     = events.count { it.ticketPrice > 0.0 }
    val publishedCount = events.count { it.isPublished }
    val draftCount     = totalEvents - publishedCount
    val avgCapacity    = if (totalEvents > 0) totalCapacity / totalEvents else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgBase)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // ── Header ──
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Analytics", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text("Event performance overview", fontSize = 14.sp, color = TextSecond)
        }

        // ── Primary stat grid ──
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashStatCard("Total Events",  totalEvents.toString(),      Icons.Default.Event,     Pink500,       Modifier.weight(1f))
                DashStatCard("Total Seats",   totalCapacity.toString(),    Icons.Default.EventSeat, AcademicColor, Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashStatCard("Registered",    totalRegistered.toString(),  Icons.Default.Group,     GreenSuccess,  Modifier.weight(1f))
                DashStatCard("Fill Rate",     "$fillRate%",                Icons.Default.BarChart,  CulturalColor, Modifier.weight(1f))
            }
        }

        // ── Secondary row ──
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SecondaryStatChip("Published", publishedCount.toString(), GreenSuccess, Modifier.weight(1f))
            SecondaryStatChip("Drafts",    draftCount.toString(),     OrangeWarn,   Modifier.weight(1f))
            SecondaryStatChip("Avg Cap.",  avgCapacity.toString(),    AcademicColor, Modifier.weight(1f))
        }

        // ── Overall Fill Rate ──
        SectionCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    SectionHeader(Icons.Default.Analytics, "Overall Fill Rate", Pink500)
                    Text("$totalRegistered / $totalCapacity seats", color = TextMuted, fontSize = 12.sp)
                }
                AnimatedProgressBar(
                    progress = if (totalCapacity > 0) totalRegistered.toFloat() / totalCapacity else 0f,
                    color    = when {
                        fillRate >= 90 -> RedError
                        fillRate >= 60 -> OrangeWarn
                        else           -> GreenSuccess
                    }
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("0%", color = TextMuted, fontSize = 11.sp)
                    Text(
                        "$fillRate% full",
                        color      = when { fillRate >= 90 -> RedError; fillRate >= 60 -> OrangeWarn; else -> GreenSuccess },
                        fontSize   = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("100%", color = TextMuted, fontSize = 11.sp)
                }
            }
        }

        // ── Sync Status ──
        SectionCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(Icons.Default.CloudSync, "Sync Status", GreenSuccess)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SyncPill("Synced",  syncedCount.toString(),   GreenSuccess, Modifier.weight(1f))
                    SyncPill("Pending", unsyncedCount.toString(), OrangeWarn,   Modifier.weight(1f))
                }
            }
        }

        // ── Category Breakdown ──
        SectionCard {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SectionHeader(Icons.Default.Category, "Events by Category", Pink500)
                if (categories.isEmpty()) {
                    Text("No events yet.", color = TextMuted, fontSize = 13.sp)
                } else {
                    categories.forEach { cat ->
                        val count = events.count { it.category == cat }
                        val ratio = if (totalEvents > 0) count.toFloat() / totalEvents else 0f
                        val color = categoryColor(cat)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(color))
                                    Text(cat, color = TextPrimary, fontSize = 14.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("$count event${if (count != 1) "s" else ""}", color = TextMuted, fontSize = 12.sp)
                                    Text("${(ratio * 100).toInt()}%", color = color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            AnimatedProgressBar(progress = ratio, color = color)
                        }
                    }
                }
            }
        }

        // ── EVENT LIST with expandable registrant details ──
        SectionCard {
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    SectionHeader(Icons.Default.FormatListBulleted, "All Events — Detail", AcademicColor)
                    Surface(shape = RoundedCornerShape(20.dp), color = AcademicColor.copy(alpha = 0.12f)) {
                        Text(
                            "$totalEvents events",
                            modifier   = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            fontSize   = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color      = AcademicColor
                        )
                    }
                }

                if (events.isEmpty()) {
                    Box(Modifier.fillMaxWidth().padding(vertical = 20.dp), contentAlignment = Alignment.Center) {
                        Text("No events yet.", color = TextMuted, fontSize = 13.sp)
                    }
                } else {
                    events.forEachIndexed { idx, event ->
                        val regs = regsByEvent[event.id] ?: emptyList()
                        EventAnalyticsRow(
                            event = event,
                            registrations = regs,
                            isLast = idx == events.size - 1
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

// ────────────────────────────────────────────────────────────
//  Expandable event row
// ────────────────────────────────────────────────────────────
@Composable
private fun EventAnalyticsRow(
    event: Event,
    registrations: List<Registration>,
    isLast: Boolean
) {
    var expanded by remember { mutableStateOf(false) }
    val catColor  = categoryColor(event.category)
    val fillRatio = if (event.capacity > 0) event.registeredCount.toFloat() / event.capacity else 0f
    val barColor  = when {
        fillRatio >= 0.9f -> RedError
        fillRatio >= 0.6f -> OrangeWarn
        else              -> GreenSuccess
    }
    val chevronAngle by animateFloatAsState(
        targetValue   = if (expanded) 180f else 0f,
        animationSpec = tween(250),
        label         = "chevron"
    )

    Column {
        // ── Collapsed header row ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(vertical = 14.dp),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Color dot
            Box(
                Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(catColor)
            )

            // Title + capacity bar
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    event.title,
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color      = TextPrimary,
                    maxLines   = 1,
                    overflow   = TextOverflow.Ellipsis
                )
                // Mini progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(BorderLight)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fillRatio.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(listOf(barColor, barColor.copy(alpha = 0.5f))),
                                RoundedCornerShape(2.dp)
                            )
                    )
                }
                Text(
                    "${event.category}  ·  ${event.date}",
                    fontSize = 11.sp,
                    color    = TextMuted
                )
            }

            // Seat count badge
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${event.registeredCount}/${event.capacity}",
                    fontSize   = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color      = barColor
                )
                Text("seats", fontSize = 10.sp, color = TextMuted)
            }

            // Chevron
            Icon(
                Icons.Default.KeyboardArrowDown, null,
                tint     = TextMuted,
                modifier = Modifier.size(20.dp).rotate(chevronAngle)
            )
        }

        // ── Expanded detail panel ──
        AnimatedVisibility(
            visible = expanded,
            enter   = expandVertically(tween(250)),
            exit    = shrinkVertically(tween(200))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(BgSurface2)
                    .border(1.dp, BorderLight, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Seat summary row
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SeatSummaryChip(
                        label = "Total seats",
                        value = event.capacity.toString(),
                        color = AcademicColor,
                        icon  = Icons.Default.EventSeat,
                        modifier = Modifier.weight(1f)
                    )
                    SeatSummaryChip(
                        label = "Registered",
                        value = event.registeredCount.toString(),
                        color = GreenSuccess,
                        icon  = Icons.Default.HowToReg,
                        modifier = Modifier.weight(1f)
                    )
                    SeatSummaryChip(
                        label = "Available",
                        value = (event.capacity - event.registeredCount).toString(),
                        color = if ((event.capacity - event.registeredCount) == 0) RedError else OrangeWarn,
                        icon  = Icons.Default.Chair,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Location + price
                if (event.location.isNotBlank() || event.venue.isNotBlank()) {
                    Row(
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.LocationOn, null, tint = TextMuted, modifier = Modifier.size(13.dp))
                        Text(
                            listOfNotNull(event.venue.ifBlank { null }, event.location.ifBlank { null }).joinToString(" · "),
                            fontSize = 12.sp,
                            color    = TextSecond
                        )
                    }
                }
                if (event.ticketPrice > 0.0) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.AttachMoney, null, tint = GreenSuccess, modifier = Modifier.size(13.dp))
                        Text("${"%.2f".format(event.ticketPrice)} USD per seat", fontSize = 12.sp, color = TextSecond)
                    }
                }

                // Registrant list
                if (registrations.isEmpty()) {
                    Row(
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(Icons.Default.PersonOff, null, tint = TextMuted, modifier = Modifier.size(16.dp))
                        Text("No registrants yet", fontSize = 12.sp, color = TextMuted)
                    }
                } else {
                    HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
                    Text(
                        "Registrants (${registrations.size})",
                        fontSize   = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color      = TextSecond
                    )
                    registrations.forEach { reg ->
                        RegistrantRow(reg)
                    }
                }
            }
        }

        if (!isLast) {
            HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
        }
    }
}

// ────────────────────────────────────────────────────────────
//  Single registrant row
// ────────────────────────────────────────────────────────────
@Composable
private fun RegistrantRow(reg: Registration) {
    val name = reg.studentName.ifBlank { reg.userName }
    val email = reg.studentEmail.ifBlank { reg.userEmail }

    Row(
        modifier              = Modifier.fillMaxWidth(),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Avatar
        Box(
            modifier         = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Pink500.copy(alpha = 0.10f))
                .border(1.dp, Pink300.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                name.take(1).uppercase(),
                fontSize   = 13.sp,
                fontWeight = FontWeight.Bold,
                color      = Pink500
            )
        }

        // Name + email + faculty
        Column(Modifier.weight(1f)) {
            Text(name, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (email.isNotBlank()) {
                Text(email, fontSize = 10.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (reg.faculty.isNotBlank()) {
                Text(reg.faculty, fontSize = 10.sp, color = TextSecond)
            }
        }

        // Seat badge
        if (reg.seatLabel.isNotBlank()) {
            Surface(shape = RoundedCornerShape(6.dp), color = GreenSuccess.copy(alpha = 0.10f)) {
                Row(
                    modifier          = Modifier
                        .border(1.dp, GreenSuccess.copy(alpha = 0.30f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(Icons.Default.EventSeat, null, tint = GreenSuccess, modifier = Modifier.size(10.dp))
                    Text(reg.seatLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GreenSuccess)
                }
            }
        }
    }
}

// ────────────────────────────────────────────────────────────
//  Small helpers
// ────────────────────────────────────────────────────────────
@Composable
private fun AnimatedProgressBar(progress: Float, color: Color, height: androidx.compose.ui.unit.Dp = 6.dp) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val anim by animateFloatAsState(
        targetValue   = if (started) progress.coerceIn(0f, 1f) else 0f,
        animationSpec = tween(800),
        label         = "bar"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(BorderLight)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(anim)
                .fillMaxHeight()
                .background(Brush.horizontalGradient(listOf(color, color.copy(alpha = 0.55f))), RoundedCornerShape(height / 2))
        )
    }
}

@Composable
private fun SectionCard(content: @Composable ColumnScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(BgSurface)
            .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
            .padding(18.dp)
    ) {
        Column(content = content)
    }
}

@Composable
private fun SectionHeader(icon: ImageVector, title: String, dot: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(8.dp).clip(RoundedCornerShape(4.dp)).background(dot))
        Icon(icon, null, tint = dot, modifier = Modifier.size(16.dp))
        Text(title, fontWeight = FontWeight.SemiBold, color = TextPrimary, fontSize = 15.sp)
    }
}

@Composable
private fun DashStatCard(label: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(BgSurface)
            .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column {
            Box(
                modifier         = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(label, fontSize = 12.sp, color = TextSecond)
        }
    }
}

@Composable
private fun SecondaryStatChip(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.08f))
            .border(1.dp, color.copy(alpha = 0.22f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(label, fontSize = 11.sp, color = TextSecond)
        }
    }
}

@Composable
private fun SyncPill(label: String, count: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.08f))
            .border(1.dp, color.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(8.dp).clip(RoundedCornerShape(4.dp)).background(color))
            Column {
                Text(count, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(label, fontSize = 11.sp, color = TextSecond)
            }
        }
    }
}

@Composable
private fun SeatSummaryChip(label: String, value: String, color: Color, icon: ImageVector, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.09f))
            .border(1.dp, color.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(label, fontSize = 9.sp, color = TextSecond)
        }
    }
}