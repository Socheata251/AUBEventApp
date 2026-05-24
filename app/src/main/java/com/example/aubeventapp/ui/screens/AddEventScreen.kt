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
fun AddEventScreen(
    viewModel: EventViewModel,
    onBack: () -> Unit
) {
    var title       by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var date        by remember { mutableStateOf("") }
    var time        by remember { mutableStateOf("") }
    var location    by remember { mutableStateOf("") }
    var category    by remember { mutableStateOf("") }
    var capacity    by remember { mutableStateOf("") }
    var ticketPrice by remember { mutableStateOf("") }

    // Image URIs picked from device gallery
    var posterUri by remember { mutableStateOf<Uri?>(null) }
    var logoUri   by remember { mutableStateOf<Uri?>(null) }

    var titleError by remember { mutableStateOf(false) }
    var dateError  by remember { mutableStateOf(false) }

    // Image pickers
    val posterPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> if (uri != null) posterUri = uri }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> if (uri != null) logoUri = uri }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor        = Pink500,
        unfocusedBorderColor      = BorderLight,
        focusedLabelColor         = Pink500,
        unfocusedLabelColor       = TextMuted,
        cursorColor               = Pink500,
        focusedTextColor          = TextPrimary,
        unfocusedTextColor        = TextPrimary,
        focusedPlaceholderColor   = TextMuted,
        unfocusedPlaceholderColor = TextMuted,
        errorBorderColor          = MaterialTheme.colorScheme.error,
        errorLabelColor           = MaterialTheme.colorScheme.error
    )

    Scaffold(
        containerColor = BgBase,
        topBar = {
            TopAppBar(
                title = {
                    Text("Add Event", color = TextPrimary, fontWeight = FontWeight.Bold)
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgSurface),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Pink500)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {

            /* ── Poster banner (tap to pick) ── */
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Brush.linearGradient(listOf(BgSurface2, BgSurface3)))
                    .clickable { posterPicker.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (posterUri != null) {
                    AsyncImage(
                        model              = posterUri,
                        contentDescription = "Event Poster",
                        modifier           = Modifier.fillMaxSize(),
                        contentScale       = ContentScale.Crop
                    )
                    // Dim overlay so text/icon stay readable
                    Box(Modifier.fillMaxSize().background(BgBase.copy(alpha = 0.35f)))
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.AddPhotoAlternate,
                            contentDescription = null,
                            tint               = Pink500.copy(alpha = 0.7f),
                            modifier           = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Tap to add event poster", color = TextMuted, fontSize = 13.sp)
                    }
                }

                /* ── Logo circle (bottom-left, tap to pick) ── */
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
                    if (logoUri != null) {
                        AsyncImage(
                            model              = logoUri,
                            contentDescription = "Event Logo",
                            modifier           = Modifier.fillMaxSize().clip(CircleShape),
                            contentScale       = ContentScale.Crop
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.AddPhotoAlternate,
                                contentDescription = null,
                                tint               = Pink500.copy(alpha = 0.6f),
                                modifier           = Modifier.size(22.dp)
                            )
                            Text(
                                "Logo",
                                color    = TextMuted,
                                fontSize = 9.sp
                            )
                        }
                    }
                }

                /* ── Poster change hint when image already picked ── */
                if (posterUri != null) {
                    Surface(
                        shape    = RoundedCornerShape(8.dp),
                        color    = BgBase.copy(alpha = 0.7f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier          = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.Edit,
                                null,
                                tint     = Pink500,
                                modifier = Modifier.size(12.dp)
                            )
                            Text("Change poster", color = TextPrimary, fontSize = 11.sp)
                        }
                    }
                }
            }

            /* ── Form fields ── */
            Column(
                modifier            = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Spacer(Modifier.height(4.dp))

                SectionLabel("Event Details")

                OutlinedTextField(
                    value          = title,
                    onValueChange  = { title = it; titleError = false },
                    label          = { Text("Title *") },
                    leadingIcon    = { Icon(Icons.Default.Title, null, tint = Pink500) },
                    isError        = titleError,
                    supportingText = if (titleError) {{ Text("Title is required") }} else null,
                    modifier       = Modifier.fillMaxWidth(),
                    shape          = RoundedCornerShape(12.dp),
                    colors         = fieldColors
                )

                OutlinedTextField(
                    value         = description,
                    onValueChange = { description = it },
                    label         = { Text("Description") },
                    leadingIcon   = { Icon(Icons.Default.Notes, null, tint = Pink500) },
                    minLines      = 3,
                    modifier      = Modifier.fillMaxWidth(),
                    shape         = RoundedCornerShape(12.dp),
                    colors        = fieldColors
                )

                OutlinedTextField(
                    value         = category,
                    onValueChange = { category = it },
                    label         = { Text("Category") },
                    leadingIcon   = { Icon(Icons.Default.Category, null, tint = Pink500) },
                    placeholder   = { Text("e.g. Academic, Sports, Cultural") },
                    modifier      = Modifier.fillMaxWidth(),
                    shape         = RoundedCornerShape(12.dp),
                    colors        = fieldColors
                )

                SectionLabel("Date & Time")

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value          = date,
                        onValueChange  = { date = it; dateError = false },
                        label          = { Text("Date *") },
                        leadingIcon    = { Icon(Icons.Default.CalendarToday, null, tint = Pink500) },
                        placeholder    = { Text("YYYY-MM-DD") },
                        isError        = dateError,
                        supportingText = if (dateError) {{ Text("Date is required") }} else null,
                        modifier       = Modifier.weight(1f),
                        shape          = RoundedCornerShape(12.dp),
                        colors         = fieldColors
                    )
                    OutlinedTextField(
                        value         = time,
                        onValueChange = { time = it },
                        label         = { Text("Time") },
                        leadingIcon   = { Icon(Icons.Default.Schedule, null, tint = Pink500) },
                        placeholder   = { Text("HH:MM") },
                        modifier      = Modifier.weight(1f),
                        shape         = RoundedCornerShape(12.dp),
                        colors        = fieldColors
                    )
                }

                SectionLabel("Location & Capacity")

                OutlinedTextField(
                    value         = location,
                    onValueChange = { location = it },
                    label         = { Text("Location") },
                    leadingIcon   = { Icon(Icons.Default.LocationOn, null, tint = Pink500) },
                    modifier      = Modifier.fillMaxWidth(),
                    shape         = RoundedCornerShape(12.dp),
                    colors        = fieldColors
                )

                OutlinedTextField(
                    value           = capacity,
                    onValueChange   = { capacity = it.filter { c -> c.isDigit() } },
                    label           = { Text("Capacity") },
                    leadingIcon     = { Icon(Icons.Default.People, null, tint = Pink500) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier        = Modifier.fillMaxWidth(),
                    shape           = RoundedCornerShape(12.dp),
                    colors          = fieldColors
                )

                SectionLabel("Ticketing")

                OutlinedTextField(
                    value           = ticketPrice,
                    onValueChange   = { ticketPrice = it.filter { c -> c.isDigit() || c == '.' } },
                    label           = { Text("Ticket Price (USD)") },
                    leadingIcon     = { Icon(Icons.Default.AttachMoney, null, tint = Pink500) },
                    placeholder     = { Text("0.00 = Free") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier        = Modifier.fillMaxWidth(),
                    shape           = RoundedCornerShape(12.dp),
                    colors          = fieldColors
                )

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = {
                        titleError = title.isBlank()
                        dateError  = date.isBlank()
                        if (!titleError && !dateError) {
                            viewModel.addEvent(
                                event = Event(
                                    title       = title.trim(),
                                    description = description.trim(),
                                    date        = date.trim(),
                                    time        = time.trim(),
                                    location    = location.trim(),
                                    category    = category.trim(),
                                    capacity    = capacity.toIntOrNull() ?: 0,
                                    ticketPrice = ticketPrice.toDoubleOrNull() ?: 0.0,
                                    posterUrl   = posterUri?.toString() ?: "",
                                    logoUrl     = logoUri?.toString()   ?: ""
                                ),
                                posterUri = posterUri,
                                logoUri   = logoUri
                            )
                            onBack()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape  = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Pink500,
                        contentColor   = White
                    )
                ) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Create Event", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text       = text,
        fontSize   = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color      = Pink500,
        modifier   = Modifier.padding(top = 4.dp)
    )
}