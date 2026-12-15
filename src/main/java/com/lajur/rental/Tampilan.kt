package com.lajur.rental

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*

val Ink = Color(0xFF1E2329)
val Marka = Color(0xFFF5B700)
val Kertas = Color(0xFFF4F4F2)

@Composable
fun LajurTheme(isi: @Composable () -> Unit) = MaterialTheme(
    colorScheme = lightColorScheme(
        primary = Ink, onPrimary = Color.White, secondary = Marka, onSecondary = Ink,
        background = Kertas, surface = Color.White, secondaryContainer = Marka, onSecondaryContainer = Ink
    ),
    content = isi
)

@Composable
fun Plat(teks: String) = Box(
    Modifier.border(2.dp, Ink, RoundedCornerShape(3.dp)).background(Color.White)
        .padding(horizontal = 8.dp, vertical = 2.dp)
) {
    Text(teks, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = Ink)
}

@Composable
fun Judul() {
    Box(Modifier.fillMaxWidth().background(Ink).padding(20.dp)) {
        Text("LAJUR", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)
    }
    Box(Modifier.fillMaxWidth().height(4.dp).background(Marka))
}
