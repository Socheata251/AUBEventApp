package com.example.aubeventapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.aubeventapp.data.model.Event
import com.example.aubeventapp.ui.theme.*
import com.example.aubeventapp.viewmodel.EventViewModel

@Composable
fun HomeScreen(
    viewModel: EventViewModel,
    onEventClick: (Event) -> Unit,
    onProfileClick: () -> Unit = {}
) {
    val events     by viewModel.events.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    var selected   by remember { mutableStateOf("All") }
    var searchQ    by remember { mutableStateOf("") }

    val filtered = events.filter { e ->
        val matchCat = selected == "All" || e.category == selected
        val matchQ   = searchQ.isBlank() ||
                e.title.contains(searchQ, true) ||
                e.location.contains(searchQ, true) ||
                e.category.contains(searchQ, true)
        matchCat && matchQ
    }

    // Stats
    val totalSeats  = events.sumOf { it.capacity }
    val totalBooked = events.sumOf { it.registeredCount }
    val fillRate    = if (totalSeats > 0) (totalBooked * 100 / totalSeats) else 0
    val paidEvents  = events.count { it.ticketPrice > 0 }

    LazyColumn(
        modifier            = Modifier.fillMaxSize().background(BgBase),
        contentPadding      = PaddingValues(bottom = 80.dp)
    ) {
        // ── Hero / Search ──
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Pink100, BgBase)))
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Column {
                    Text(
                        "Discover Campus",
                        fontSize   = 30.sp,
                        fontWeight = FontWeight.Black,
                        color      = TextPrimary
                    )
                    Row {
                        Text("Events ", fontSize = 30.sp, fontWeight = FontWeight.Black, color = TextPrimary)
                        Text("& Experiences", fontSize = 30.sp, fontWeight = FontWeight.Black, color = Pink500)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Book seats, explore shows, and never miss what's happening at AUB",
                        fontSize = 14.sp,
                        color    = TextSecond
                    )
                    Spacer(Modifier.height(16.dp))

                    // Search bar
                    OutlinedTextField(
                        value         = searchQ,
                        onValueChange = { searchQ = it },
                        placeholder   = { Text("Search events, venues, organisers…", color = TextMuted, fontSize = 14.sp) },
                        leadingIcon   = { Icon(Icons.Default.Search, null, tint = Pink500) },
                        trailingIcon  = if (searchQ.isNotEmpty()) {{
                            IconButton(onClick = { searchQ = "" }) {
                                Icon(Icons.Default.Close, null, tint = TextMuted)
                            }
                        }} else null,
                        modifier      = Modifier.fillMaxWidth(),
                        shape         = RoundedCornerShape(40.dp),
                        singleLine    = true,
                        colors        = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor      = Pink500,
                            unfocusedBorderColor    = BorderLight,
                            focusedTextColor        = TextPrimary,
                            unfocusedTextColor      = TextPrimary,
                            cursorColor             = Pink500,
                            focusedContainerColor   = BgSurface,
                            unfocusedContainerColor = BgSurface
                        )
                    )
                }
            }
        }

        // ── Stats strip ──
        item {
            Row(
                modifier              = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HomeStatCard("${events.size}", "Events",   Icons.Default.Event,       Pink500,      Modifier.weight(1f))
                HomeStatCard("$totalSeats",    "Seats",    Icons.Default.EventSeat,   AcademicColor, Modifier.weight(1f))
                HomeStatCard("$fillRate%",     "Fill Rate",Icons.Default.TrendingUp,  GreenSuccess,  Modifier.weight(1f))
                HomeStatCard("$paidEvents",    "Paid",     Icons.Default.ConfirmationNumber, CareerColor, Modifier.weight(1f))
            }
        }

        // ── Category chips ──
        item {
            LazyRow(
                contentPadding        = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier              = Modifier.padding(bottom = 16.dp)
            ) {
                item {
                    FilterChip(
                        selected = selected == "All",
                        onClick  = { selected = "All" },
                        label    = { Text("All Events") },
                        colors   = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Pink500,
                            selectedLabelColor     = Color.White,
                            containerColor         = BgSurface,
                            labelColor             = TextSecond
                        ),
                        border   = FilterChipDefaults.filterChipBorder(
                            enabled              = true,
                            selected             = selected == "All",
                            selectedBorderColor  = Pink500,
                            borderColor          = BorderLight
                        )
                    )
                }
                items(categories) { cat ->
                    FilterChip(
                        selected = selected == cat,
                        onClick  = { selected = cat },
                        label    = { Text(cat) },
                        colors   = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Pink500,
                            selectedLabelColor     = Color.White,
                            containerColor         = BgSurface,
                            labelColor             = TextSecond
                        ),
                        border   = FilterChipDefaults.filterChipBorder(
                            enabled              = true,
                            selected             = selected == cat,
                            selectedBorderColor  = Pink500,
                            borderColor          = BorderLight
                        )
                    )
                }
            }
        }

        // ── Section header ──
        item {
            Row(
                modifier              = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text("Upcoming Events", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(
                    "${filtered.size} event${if (filtered.size != 1) "s" else ""}",
                    fontSize = 13.sp,
                    color    = TextSecond
                )
            }
        }

        // ── Event cards ──
        if (filtered.isEmpty()) {
            item {
                Box(
                    modifier            = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                    contentAlignment    = Alignment.Center
                ) {
                    Text("No events found.", color = TextMuted)
                }
            }
        } else {
            items(filtered) { event ->
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    com.example.aubeventapp.ui.components.EventCard(
                        event   = event,
                        onClick = { onEventClick(event) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeStatCard(
    value: String,
    label: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(BgSurface)
            .border(0.5.dp, BorderLight, RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Column {
            Box(
                modifier         = Modifier
                    .size(34.dp)
                    .background(color.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(label, fontSize = 10.sp, color = TextSecond)
        }
    }
}