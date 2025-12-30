package com.example.readwise.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val ReadWiseBlue = Color(0xFF2563EB)
val ReadWiseOrange = Color(0xFFEA580C)
val ReadWiseEmerald = Color(0xFF059669)

val LightColorScheme = lightColorScheme(
    primary = ReadWiseBlue,
    secondary = ReadWiseOrange,
    tertiary = ReadWiseEmerald,
    background = Color(0xFFF8FAFC),
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A)
)

val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF60A5FA), // Soft Blue
    secondary = Color(0xFFFB923C), // Soft Orange
    tertiary = Color(0xFF34D399), // Soft Emerald
    background = Color(0xFF0F172A), // Slate 900 (Deep Blue-Grey)
    surface = Color(0xFF1E293B), // Slate 800 (Lighter Blue-Grey)
    onPrimary = Color(0xFF0F172A),
    onSecondary = Color(0xFF0F172A),
    onBackground = Color(0xFFF1F5F9), // Slate 100
    onSurface = Color(0xFFE2E8F0), // Slate 200
    onSurfaceVariant = Color(0xFF94A3B8) // Slate 400
)