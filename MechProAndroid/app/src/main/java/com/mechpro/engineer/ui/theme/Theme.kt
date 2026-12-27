package com.mechpro.engineer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val SlateDark = Color(0xFF0B1120)
val SlateSurface = Color(0xFF151F32)
val SlateCard = Color(0xFF1E293B)
val AmberSafety = Color(0xFFF59E0B)
val CyanTech = Color(0xFF38BDF8)
val EmeraldOk = Color(0xFF10B981)
val RoseAlert = Color(0xFFF43F5E)
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)

private val IndustrialColorScheme = darkColorScheme(
    primary = AmberSafety,
    onPrimary = Color(0xFF0F172A),
    primaryContainer = Color(0xFF451A03),
    onPrimaryContainer = Color(0xFFFEF3C7),
    secondary = CyanTech,
    onSecondary = Color(0xFF082F49),
    secondaryContainer = Color(0xFF0C4A6E),
    onSecondaryContainer = Color(0xFFE0F2FE),
    tertiary = EmeraldOk,
    background = SlateDark,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateCard,
    onSurfaceVariant = TextSecondary,
    error = RoseAlert,
    outline = Color(0xFF334155)
)

@Composable
fun MechProTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = IndustrialColorScheme,
        content = content
    )
}
