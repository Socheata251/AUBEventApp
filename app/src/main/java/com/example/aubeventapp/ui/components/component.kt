package com.example.aubeventapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aubeventapp.data.model.Event
import com.example.aubeventapp.ui.theme.*

fun categoryColor(category: String): Color = when (category) {
    "Academic" -> AcademicColor
    "Cultural" -> CulturalColor
    "Sports"   -> SportsColor
    "Career"   -> CareerColor
    else       -> Pink400
}

fun categoryIcon(category: String): ImageVector = when (category) {
    "Academic" -> Icons.Default.School
    "Cultural" -> Icons.Default.Palette
    "Sports"   -> Icons.Default.SportsSoccer
    "Career"   -> Icons.Default.Work
    else       -> Icons.Default.Event
}

fun categoryEmoji(category: String): String = when (category) {
    "Academic" -> "🎓"
    "Cultural" -> "🎭"
    "Sports"   -> "⚽"
    "Career"   -> "💼"
    else       -> "📅"
}

val pinkGradient = Brush.horizontalGradient(listOf(Pink500, Pink400))

@Composable
fun CategoryBadge(category: String) {
    val color = categoryColor(category)
    Surface(
        color    = color.copy(alpha = 0.12f),
        shape    = RoundedCornerShape(50),
        modifier = Modifier.border(0.5.dp, color.copy(alpha = 0.4f), RoundedCornerShape(50))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Icon(categoryIcon(category), null, tint = color, modifier = Modifier.size(11.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text          = category.uppercase(),
                fontSize      = 10.sp,
                fontWeight    = FontWeight.Bold,
                color         = color,
                letterSpacing = 0.8.sp
            )
        }
    }
}

@Composable
fun SectionHeader(title: String, subtitle: String? = null) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(18.dp)
                    .background(Pink500, RoundedCornerShape(2.dp))
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text       = title,
                style      = MaterialTheme.typography.headlineSmall,
                color      = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        if (subtitle != null) {
            Spacer(Modifier.height(2.dp))
            Text(
                text     = subtitle,
                style    = MaterialTheme.typography.bodyMedium,
                color    = TextSecond,
                modifier = Modifier.padding(start = 13.dp)
            )
        }
    }
}

@Composable
fun CapacityBar(registered: Int, capacity: Int) {
    val ratio = if (capacity > 0) registered.toFloat() / capacity else 0f
    val color = when {
        ratio >= 0.9f -> RedError
        ratio >= 0.7f -> OrangeWarn
        else          -> GreenSuccess
    }
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("$registered / $capacity seats", fontSize = 12.sp, color = TextSecond)
            Text("${(ratio * 100).toInt()}% full", fontSize = 12.sp, color = color, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(BorderLight)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(
                        Brush.horizontalGradient(listOf(color, color.copy(alpha = 0.7f))),
                        RoundedCornerShape(3.dp)
                    )
            )
        }
    }
}

@Composable
fun StarRatingRow(rating: Float) {
    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
        for (i in 1..5) {
            val icon = when {
                i <= rating        -> Icons.Default.Star
                i - 0.5f <= rating -> Icons.AutoMirrored.Filled.StarHalf
                else               -> Icons.Default.StarOutline
            }
            Icon(icon, null, tint = Pink500, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
fun StatCard(
    label: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape    = RoundedCornerShape(16.dp),
        colors   = CardDefaults.cardColors(containerColor = BgSurface),
        border   = androidx.compose.foundation.BorderStroke(0.5.dp, BorderLight)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(value, style = MaterialTheme.typography.headlineLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(label, fontSize = 12.sp, color = TextSecond)
        }
    }
}

@Composable
fun EventCard(event: Event, onClick: () -> Unit) {
    val catColor  = categoryColor(event.category)
    val fillRatio = if (event.capacity > 0) event.registeredCount.toFloat() / event.capacity else 0f
    val spotsLeft = event.capacity - event.registeredCount

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape    = RoundedCornerShape(20.dp),
        colors   = CardDefaults.cardColors(containerColor = BgSurface),
        border   = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
    ) {
        // Poster area — pink gradient tinted by category
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .background(
                    Brush.linearGradient(listOf(Pink50, catColor.copy(alpha = 0.15f), Pink100))
                )
        ) {
            Text(categoryEmoji(event.category), fontSize = 52.sp, modifier = Modifier.align(Alignment.Center))
            Box(modifier = Modifier.padding(12.dp).align(Alignment.TopStart)) {
                CategoryBadge(event.category)
            }
            Surface(
                modifier = Modifier.padding(12.dp).align(Alignment.TopEnd),
                shape    = RoundedCornerShape(50),
                color    = BgSurface.copy(alpha = 0.92f)
            ) {
                Text(
                    if (spotsLeft <= 0) "● Full" else "$spotsLeft seats left",
                    fontSize   = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color      = if (spotsLeft <= 0) RedError else GreenSuccess,
                    modifier   = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            // Fill bar at bottom of poster
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(BorderLight)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fillRatio.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(listOf(catColor, catColor.copy(alpha = 0.5f)))
                        )
                )
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                event.title,
                style      = MaterialTheme.typography.headlineSmall,
                color      = TextPrimary,
                fontWeight = FontWeight.Bold,
                maxLines   = 2,
                overflow   = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.CalendarToday, null, tint = TextSecond, modifier = Modifier.size(13.dp))
                Text("${event.date}  ·  ${event.time}", fontSize = 12.sp, color = TextSecond)
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.LocationOn, null, tint = TextSecond, modifier = Modifier.size(13.dp))
                Text(event.venue, fontSize = 12.sp, color = TextSecond, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text("by ${event.organizerName}", fontSize = 11.sp, color = TextMuted)
                Surface(
                    shape    = RoundedCornerShape(10.dp),
                    color    = Pink500.copy(alpha = 0.08f),
                    modifier = Modifier.border(0.5.dp, Pink500.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                ) {
                    Text(
                        "View seats →",
                        fontSize   = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color      = Pink500,
                        modifier   = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}