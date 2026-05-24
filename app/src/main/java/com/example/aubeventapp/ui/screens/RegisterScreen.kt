package com.example.aubeventapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aubeventapp.ui.theme.*
import com.example.aubeventapp.viewmodel.EventViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    viewModel: EventViewModel,
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var name            by remember { mutableStateOf("") }
    var email           by remember { mutableStateOf("") }
    var password        by remember { mutableStateOf("") }
    var showPassword    by remember { mutableStateOf(false) }
    var faculty         by remember { mutableStateOf("") }
    var facultyExpanded by remember { mutableStateOf(false) }
    var errorMsg        by remember { mutableStateOf<String?>(null) }
    var isLoading       by remember { mutableStateOf(false) }

    val faculties = listOf(
        "Arts & Sciences", "Engineering", "Business",
        "Medicine", "Architecture", "Health Sciences"
    )

    LaunchedEffect(Unit) {
        viewModel.authResult.collect { result ->
            isLoading = false
            when (result) {
                is EventViewModel.AuthResult.Success -> onRegisterSuccess()
                is EventViewModel.AuthResult.Error   -> errorMsg = result.message
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Pink200.copy(alpha = 0.6f), BgBase),
                    radius = 1200f
                )
            )
    ) {
        StarfieldBackground()

        Column(
            modifier            = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(BgSurface.copy(alpha = 0.95f))
                    .border(1.dp, Pink300.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                    .padding(32.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    // Logo mark
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.linearGradient(listOf(Pink500, Pink400))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "AUB",
                            fontSize      = 22.sp,
                            fontWeight    = FontWeight.Black,
                            color         = androidx.compose.ui.graphics.Color.White,
                            letterSpacing = (-0.5).sp
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("AUB Events", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

                    // Student role badge
                    Surface(
                        shape    = RoundedCornerShape(20.dp),
                        color    = Pink500.copy(alpha = 0.10f),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.School,
                                contentDescription = null,
                                tint     = Pink500,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Student Account", fontSize = 12.sp, color = Pink500)
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    Text(
                        "Join the community",
                        fontSize   = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color      = Pink500,
                        modifier   = Modifier.align(Alignment.Start)
                    )
                    Text(
                        "Register to access all campus events",
                        fontSize = 14.sp,
                        color    = TextSecond,
                        modifier = Modifier
                            .align(Alignment.Start)
                            .padding(top = 4.dp, bottom = 24.dp)
                    )

                    // Error banner
                    if (errorMsg != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(RedError.copy(alpha = 0.10f))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint     = RedError,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(errorMsg!!, color = RedError, fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(16.dp))
                    }

                    AuthFieldLabel("Full Name")
                    AuthTextField(
                        value         = name,
                        onValueChange = { name = it; errorMsg = null },
                        placeholder   = "Your full name"
                    )

                    Spacer(Modifier.height(16.dp))

                    AuthFieldLabel("Email Address")
                    AuthTextField(
                        value         = email,
                        onValueChange = { email = it; errorMsg = null },
                        placeholder   = "you@aub.edu.lb",
                        keyboardType  = KeyboardType.Email
                    )

                    Spacer(Modifier.height(16.dp))

                    AuthFieldLabel("Faculty / Department")
                    ExposedDropdownMenuBox(
                        expanded         = facultyExpanded,
                        onExpandedChange = { facultyExpanded = it },
                        modifier         = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value         = faculty.ifBlank { "Select your faculty" },
                            onValueChange = {},
                            readOnly      = true,
                            trailingIcon  = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = facultyExpanded)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                            shape  = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor      = Pink500,
                                unfocusedBorderColor    = Pink500.copy(alpha = 0.3f),
                                focusedTextColor        = TextPrimary,
                                unfocusedTextColor      = if (faculty.isBlank()) TextMuted else TextPrimary,
                                focusedContainerColor   = BgSurface,
                                unfocusedContainerColor = BgSurface,
                                focusedTrailingIconColor   = TextMuted,
                                unfocusedTrailingIconColor = TextMuted
                            )
                        )
                        ExposedDropdownMenu(
                            expanded         = facultyExpanded,
                            onDismissRequest = { facultyExpanded = false },
                            containerColor   = BgSurface
                        ) {
                            faculties.forEach { f ->
                                DropdownMenuItem(
                                    text    = { Text(f, color = TextPrimary) },
                                    onClick = {
                                        faculty         = f
                                        facultyExpanded = false
                                        errorMsg        = null
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    AuthFieldLabel("Password")
                    AuthTextField(
                        value                = password,
                        onValueChange        = { password = it; errorMsg = null },
                        placeholder          = "Create a password (min 6 chars)",
                        keyboardType         = KeyboardType.Password,
                        visualTransformation = if (showPassword)
                            VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Default.VisibilityOff
                                    else Icons.Default.Visibility,
                                    null,
                                    tint     = TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    )

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick  = {
                            isLoading = true
                            errorMsg  = null
                            viewModel.register(name, email, password, faculty)
                        },
                        enabled  = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape    = RoundedCornerShape(12.dp),
                        colors   = ButtonDefaults.buttonColors(
                            containerColor = Pink500,
                            contentColor   = androidx.compose.ui.graphics.Color.White
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color       = androidx.compose.ui.graphics.Color.White,
                                modifier    = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Create Student Account", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Text("Already have an account? ", fontSize = 14.sp, color = TextSecond)
                        TextButton(
                            onClick        = onNavigateToLogin,
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                "Sign in →",
                                fontSize   = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color      = Pink500
                            )
                        }
                    }
                }
            }
        }
    }
}