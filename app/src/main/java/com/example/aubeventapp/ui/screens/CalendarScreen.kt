package com.example.aubeventapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.aubeventapp.data.model.Event
import com.example.aubeventapp.ui.theme.*
import com.example.aubeventapp.viewmodel.EventViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun CalendarScreen(viewModel: EventViewModel, onEventClick: (Event) -> Unit) {
    val events   by viewModel.events.collectAsStateWithLifecycle()
    var current  by remember { mutableStateOf(YearMonth.now()) }
    var selected by remember { mutableStateOf(LocalDate.now()) }

    val eventDates = events
        .mapNotNull { runCatching { LocalDate.parse(it.date.take(10)) to it }.getOrNull() }
        .groupBy({ it.first }, { it.second })

    val selectedEvents = eventDates[selected] ?: emptyList()

    Column(
        Modifier
            .fillMaxSize()
            .background(BgBase)
            .padding(16.dp)
    ) {
        Text("Calendar", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(Modifier.height(12.dp))

        // Month nav
        Card(
            shape  = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BgSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                IconButton(onClick = { current = current.minusMonths(1) }) {
                    Icon(Icons.Default.ChevronLeft, null, tint = Pink500)
                }
                Text(
                    current.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                    color      = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 16.sp
                )
                IconButton(onClick = { current = current.plusMonths(1) }) {
                    Icon(Icons.Default.ChevronRight, null, tint = Pink500)
                }
            }

            // Day headers
            val dayNames = listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                dayNames.forEach {
                    Text(
                        it,
                        modifier  = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        color     = TextMuted,
                        fontSize  = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(Modifier.height(4.dp))

            // Grid
            val firstDay    = current.atDay(1).dayOfWeek.value % 7
            val daysInMonth = current.lengthOfMonth()
            val cells       = firstDay + daysInMonth

            Column(Modifier.padding(horizontal = 8.dp).padding(bottom = 12.dp)) {
                for (week in 0 until (cells + 6) / 7) {
                    Row(Modifier.fillMaxWidth()) {
                        for (col in 0 until 7) {
                            val dayNum = week * 7 + col - firstDay + 1
                            if (dayNum < 1 || dayNum > daysInMonth) {
                                Box(Modifier.weight(1f))
                            } else {
                                val date       = current.atDay(dayNum)
                                val isSelected = date == selected
                                val hasEvent   = eventDates.containsKey(date)
                                val isToday    = date == LocalDate.now()
                                Box(
                                    modifier = Modifier
                                        .weight(1f).aspectRatio(1f)
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isSelected -> Pink500
                                                isToday    -> Pink100
                                                else       -> androidx.compose.ui.graphics.Color.Transparent
                                            }
                                        )
                                        .clickable { selected = date },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            dayNum.toString(),
                                            color      = when {
                                                isSelected -> androidx.compose.ui.graphics.Color.White
                                                isToday    -> Pink500
                                                else       -> TextPrimary
                                            },
                                            fontSize   = 13.sp,
                                            fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                        if (hasEvent) Box(
                                            Modifier.size(4.dp).clip(CircleShape)
                                                .background(if (isSelected) androidx.compose.ui.graphics.Color.White else Pink500)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "${selected.format(DateTimeFormatter.ofPattern("MMMM d, yyyy"))} — ${selectedEvents.size} event(s)",
            color    = TextSecond,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(selectedEvents) { event ->
                com.example.aubeventapp.ui.components.EventCard(event = event, onClick = { onEventClick(event) })
            }
            if (selectedEvents.isEmpty()) item {
                Text("No events on this day.", color = TextMuted, modifier = Modifier.padding(top = 16.dp))
            }
        }
    }
}