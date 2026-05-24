package com.example.aubeventapp.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aubeventapp.ui.theme.*

@Composable
fun AuthFieldLabel(text: String) {
    Text(
        text          = text.uppercase(),
        fontSize      = 11.sp,
        fontWeight    = FontWeight.SemiBold,
        color         = TextSecond,
        letterSpacing = 1.sp,
        modifier      = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    OutlinedTextField(
        value                = value,
        onValueChange        = onValueChange,
        placeholder          = { Text(placeholder, color = TextMuted, fontSize = 15.sp) },
        modifier             = Modifier.fillMaxWidth(),
        shape                = RoundedCornerShape(12.dp),
        singleLine           = true,
        visualTransformation = visualTransformation,
        trailingIcon         = trailingIcon,
        keyboardOptions      = KeyboardOptions(keyboardType = keyboardType),
        colors               = OutlinedTextFieldDefaults.colors(
            focusedBorderColor      = Pink500,
            unfocusedBorderColor    = Pink500.copy(alpha = 0.3f),
            focusedTextColor        = TextPrimary,
            unfocusedTextColor      = TextPrimary,
            cursorColor             = Pink500,
            focusedContainerColor   = BgSurface,
            unfocusedContainerColor = BgSurface
        )
    )
}