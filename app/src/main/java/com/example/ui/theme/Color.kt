package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Vibrant Palette - Core Brand Colors
val PrimaryBlue = Color(0xFF2563EB)      // Vibrant Blue-600
val DarkBlue = Color(0xFF1E40AF)         // Deep royal Blue-800
val LightBlue = Color(0xFF3B82F6)        // Active Blue-500
val BlueAccent = Color(0xFF60A5FA)       // Indigo/Blue-400
val SoftBlueBg = Color(0xFFDBEAFE)       // Touch Target Blue-100

// Backgrounds & Surface Spaces
val AppBackground = Color(0xFFF3F6FB)    // Light slate background (#F3F6FB)
val AppSurface = Color(0xFFFFFFFF)       // Pure white cards & containers
val AppAccentSurface = Color(0xFFF8FAFC) // Cool slate-50/100 accent surfaces

// Neutrals & Typography
val CustomSlate950 = Color(0xFF0F172A)   // Slate-950 (Primary high-contrast text)
val CustomSlate600 = Color(0xFF475569)   // Slate-600 (Secondary readable text)
val CustomSlate400 = Color(0xFF94A3B8)   // Slate-400 (Muted text / subtext)
val CustomBorder = Color(0xFFE2E8F0)     // Slate-200 card border

// Alert & Status Colors
val SuccessGreen = Color(0xFF10B981)     // Green status
val PendingYellow = Color(0xFFFBBF24)    // Accent warning yellow
val ErrorRed = Color(0xFFEF4444)         // Severe error red
val ShimmerGray = Color(0xFFE2E8F0)      // Shimmer accent color

// Backward compatibility mappings
val MidnightNavy = AppBackground         // Maps main bg to light slate-blue
val SlateDark = AppAccentSurface         // Maps nested background space
val SlateCard = AppSurface               // Maps dark cards to clean white surfaces
val SlateLight = CustomSlate600          // Maps old gray subtexts to neat slate-600
val CharcoalBorder = CustomBorder        // Maps card borders to slate-200 lines

val EmeraldMedium = PrimaryBlue          // Turn primary green emerald to dynamic blue-600
val EmeraldDark = DarkBlue               // Turn deep green emerald to deep royal blue-800
val EmeraldLight = LightBlue             // Turn light green emerald to solid light blue
val MintAccent = PrimaryBlue             // Turn neon mint accent to brand primary blue
