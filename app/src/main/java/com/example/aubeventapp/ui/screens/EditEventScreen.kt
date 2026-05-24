package com.example.aubeventapp.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.aubeventapp.data.model.Event
import com.example.aubeventapp.ui.theme.*
import com.example.aubeventapp.viewmodel.EventViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditEventScreen(
    event: Event,
    viewModel: EventViewModel,
    onBack: () -> Unit
) {
    var title        by remember { mutableStateOf(event.title) }
    var description  by remember { mutableStateOf(event.description) }
    var date         by remember { mutableStateOf(event.date) }
    var time         by remember { mutableStateOf(event.time) }
    var venue        by remember { mutableStateOf(event.venue) }
    var category     by remember { mutableStateOf(event.category) }
    var organizer    by remember { mutableStateOf(event.organizerName) }
    var capacity     by remember { mutableStateOf(event.capacity.toString()) }
    var ticketPrice  by remember { mutableStateOf(if (event.ticketPrice > 0) event.ticketPrice.toString() else "") }
    var isPaid       by remember { mutableStateOf(event.ticketPrice > 0) }

    var posterUri    by remember { mutableStateOf<Uri?>(null) }
    var logoUri      by remember { mutableStateOf<Uri?>(null) }

    val posterPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { posterUri = it }
    }
    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { logoUri = it }
    }

    val categories       = listOf("Academic", "Cultural", "Sports", "Career", "Other")
    var categoryExpanded by remember { mutableStateOf(false) }

    val hasPosterChange   = posterUri != null
    val hasExistingPoster = event.posterUrl.isNotBlank()
    val hasLogoChange     = logoUri != null
    val hasExistingLogo   = event.logoUrl.isNotBlank()

    Scaffold(
        containerColor = BgBase,               // ← was Navy900 (same value, now explicit)
        topBar = {
            TopAppBar(
                title  = { Text("Edit Event", color = TextPrimary, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgSurface),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Pink500)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        if (title.isNotBlank() && date.isNotBlank()) {
                            viewModel.updateEvent(
                                event.copy(
                                    title         = title,
                                    description   = description,
                                    date          = date,
                                    time          = time,
                                    venue         = venue,
                                    location      = venue,
                                    category      = category,
                                    organizer     = organizer,
                                    organizerName = organizer,
                                    capacity      = capacity.toIntOrNull() ?: event.capacity,
                                    ticketPrice   = if (isPaid) ticketPrice.toDoubleOrNull() ?: 0.0 else 0.0
                                ),
                                newPosterUri = posterUri,
                                newLogoUri   = logoUri
                            )
                            onBack()
                        }
                    }) {
                        Icon(Icons.Default.Save, "Save", tint = Pink500)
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

            /* ── Poster banner ── */
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Brush.linearGradient(listOf(BgSurface2, BgSurface3)))
                    .clickable { posterPicker.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                when {
                    posterUri != null -> {
                        AsyncImage(
                            model              = posterUri,
                            contentDescription = "New Poster",
                            modifier           = Modifier.fillMaxSize(),
                            contentScale       = ContentScale.Crop
                        )
                        Box(Modifier.fillMaxSize().background(BgBase.copy(alpha = 0.35f)))
                    }
                    hasExistingPoster -> {
                        AsyncImage(
                            model              = event.posterUrl,
                            contentDescription = "Current Poster",
                            modifier           = Modifier.fillMaxSize(),
                            contentScale       = ContentScale.Crop
                        )
                        Box(Modifier.fillMaxSize().background(BgBase.copy(alpha = 0.45f)))
                    }
                    else -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.AddPhotoAlternate,
                                null,
                                tint     = Pink500.copy(alpha = 0.7f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("Tap to add event poster", color = TextMuted, fontSize = 13.sp)
                        }
                    }
                }

                /* ── Logo circle ── */
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(BgSurface)
                        .border(2.dp, Pink500.copy(alpha = 0.6f), CircleShape)
                        .clickable { logoPicker.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        logoUri != null -> {
                            AsyncImage(
                                model              = logoUri,
                                contentDescription = "New Logo",
                                modifier           = Modifier.fillMaxSize(),
                                contentScale       = ContentScale.Crop
                            )
                        }
                        hasExistingLogo -> {
                            AsyncImage(
                                model              = event.logoUrl,
                                contentDescription = "Current Logo",
                                modifier           = Modifier.fillMaxSize(),
                                contentScale       = ContentScale.Crop
                            )
                        }
                        else -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.CameraAlt, null, tint = Pink500, modifier = Modifier.size(20.dp))
                                Text("Logo", fontSize = 9.sp, color = TextMuted)
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                    shape    = RoundedCornerShape(8.dp),
                    color    = BgSurface.copy(alpha = 0.9f)
                ) {
                    Text(
                        if (hasPosterChange) "✓ New poster selected" else "✎ Change poster",
                        fontSize = 11.sp,
                        color    = if (hasPosterChange) GreenSuccess else Pink400,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                if (hasLogoChange || hasExistingLogo) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 86.dp, bottom = 12.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = BgSurface.copy(0.9f)
                    ) {
                        Text(
                            if (hasLogoChange) "✓ New logo" else "✎ Logo",
                            fontSize = 9.sp,
                            color    = if (hasLogoChange) GreenSuccess else Pink400,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            /* ── Form fields ── */
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                EditField("Title *", title, Icons.Default.Title) { title = it }
                EditField("Date (YYYY-MM-DD) *", date, Icons.Default.CalendarToday) { date = it }
                EditField("Time (HH:MM)", time, Icons.Default.Schedule) { time = it }
                EditField("Venue / Location", venue, Icons.Default.LocationOn) { venue = it }
                EditField("Organizer Name", organizer, Icons.Default.Person) { organizer = it }

                /* Category dropdown */
                ExposedDropdownMenuBox(
                    expanded         = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it }
                ) {
                    OutlinedTextField(
                        value         = category.ifBlank { "Select category" },
                        onValueChange = {},
                        readOnly      = true,
                        label         = { Text("Category") },
                        leadingIcon   = { Icon(Icons.Default.Category, null, tint = Pink500) },
                        trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(categoryExpanded) },
                        modifier      = Modifier.fillMaxWidth().menuAnchor(),
                        shape         = RoundedCornerShape(12.dp),
                        colors        = editFieldColors()
                    )
                    ExposedDropdownMenu(
                        expanded         = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false },
                        containerColor   = BgSurface
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text    = { Text(cat, color = TextPrimary) },
                                onClick = { category = cat; categoryExpanded = false }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value           = capacity,
                    onValueChange   = { capacity = it },
                    label           = { Text("Capacity") },
                    leadingIcon     = { Icon(Icons.Default.EventSeat, null, tint = Pink500) },
                    modifier        = Modifier.fillMaxWidth(),
                    shape           = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors          = editFieldColors()
                )

                /* ── Paid event toggle ── */
                Surface(
                    shape    = RoundedCornerShape(12.dp),
                    color    = BgSurface2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            0.5.dp,
                            if (isPaid) GreenSuccess.copy(0.4f) else BorderLight,
                            RoundedCornerShape(12.dp)
                        )
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Default.AttachMoney,
                                null,
                                tint     = if (isPaid) GreenSuccess else TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    "Paid Event",
                                    color      = TextPrimary,
                                    fontSize   = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    if (isPaid) "Set ticket price below" else "Free to attend",
                                    color    = TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Switch(
                            checked         = isPaid,
                            onCheckedChange = { isPaid = it; if (!it) ticketPrice = "" },
                            colors          = SwitchDefaults.colors(
                                checkedThumbColor   = White,
                                checkedTrackColor   = GreenSuccess,
                                uncheckedThumbColor = TextMuted,
                                uncheckedTrackColor = BorderLight
                            )
                        )
                    }
                }

                if (isPaid) {
                    OutlinedTextField(
                        value           = ticketPrice,
                        onValueChange   = { ticketPrice = it },
                        label           = { Text("Ticket Price (USD)") },
                        leadingIcon     = { Icon(Icons.Default.AttachMoney, null, tint = GreenSuccess) },
                        placeholder     = { Text("e.g. 15.00") },
                        modifier        = Modifier.fillMaxWidth(),
                        shape           = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors          = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor        = GreenSuccess,
                            unfocusedBorderColor      = GreenSuccess.copy(0.4f),
                            focusedLabelColor         = GreenSuccess,
                            unfocusedLabelColor       = TextMuted,
                            cursorColor               = GreenSuccess,
                            focusedTextColor          = TextPrimary,   // ← fixed
                            unfocusedTextColor        = TextPrimary,   // ← fixed
                            focusedPlaceholderColor   = TextMuted,
                            unfocusedPlaceholderColor = TextMuted
                        )
                    )
                }

                OutlinedTextField(
                    value         = description,
                    onValueChange = { description = it },
                    label         = { Text("Description") },
                    leadingIcon   = { Icon(Icons.Default.Notes, null, tint = Pink500) },
                    modifier      = Modifier.fillMaxWidth().height(120.dp),
                    shape         = RoundedCornerShape(12.dp),
                    maxLines      = 5,
                    colors        = editFieldColors()
                )

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = {
                        if (title.isNotBlank() && date.isNotBlank()) {
                            viewModel.updateEvent(
                                event.copy(
                                    title         = title,
                                    description   = description,
                                    date          = date,
                                    time          = time,
                                    venue         = venue,
                                    location      = venue,
                                    category      = category,
                                    organizer     = organizer,
                                    organizerName = organizer,
                                    capacity      = capacity.toIntOrNull() ?: event.capacity,
                                    ticketPrice   = if (isPaid) ticketPrice.toDoubleOrNull() ?: 0.0 else 0.0
                                ),
                                newPosterUri = posterUri,
                                newLogoUri   = logoUri
                            )
                            onBack()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape    = RoundedCornerShape(12.dp),
                    colors   = ButtonDefaults.buttonColors(
                        containerColor = Pink500,
                        contentColor   = White
                    )
                ) {
                    Icon(Icons.Default.Save, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Save Changes", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun EditField(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value         = value,
        onValueChange = onChange,
        label         = { Text(label) },
        leadingIcon   = { Icon(icon, null, tint = Pink500) },
        modifier      = Modifier.fillMaxWidth(),
        shape         = RoundedCornerShape(12.dp),
        colors        = editFieldColors()
    )
}

// ── FIX: was White/White → now TextPrimary so input text is always visible
@Composable
private fun editFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor        = Pink500,
    unfocusedBorderColor      = BorderLight,
    focusedLabelColor         = Pink500,
    unfocusedLabelColor       = TextMuted,
    cursorColor               = Pink500,
    focusedTextColor          = TextPrimary,   // ← was White (invisible on light bg)
    unfocusedTextColor        = TextPrimary,   // ← was White
    focusedPlaceholderColor   = TextMuted,
    unfocusedPlaceholderColor = TextMuted
)