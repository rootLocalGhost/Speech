package com.rootlocalghost.speech.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Signature Lime Light palette
val LightBgCanvas = Color(0xFFF7F9F4)
val LightBgSurface = Color(0xFFFFFFFF)
val LightBgElevated = Color(0xFFEFF4E8)
val LightBorder = Color(0xFFD8E2CA)
val LightTextPrimary = Color(0xFF141F0D)
val LightTextSecondary = Color(0xFF4A5A3E)
val LightLimeAccent = Color(0xFFB8F229)
val LightLimeHover = Color(0xFFA3E018)
val LightLimeText = Color(0xFF3B6300)
val LightLimeSoft = Color(0xFFE9F9C6)
val LightOnLime = Color(0xFF141F0D)
val LightSuccess = Color(0xFF1E7E34)
val LightWarning = Color(0xFFB45309)
val LightDanger = Color(0xFFC62828)

// Signature Lime Dark palette
val DarkBgCanvas = Color(0xFF0D110A)
val DarkBgSurface = Color(0xFF151C10)
val DarkBgElevated = Color(0xFF1F2918)
val DarkBorder = Color(0xFF2C3B22)
val DarkTextPrimary = Color(0xFFF1F6EA)
val DarkTextSecondary = Color(0xFF9DB08E)
val DarkLimeAccent = Color(0xFFC3FF38)
val DarkLimeHover = Color(0xFFD2FF66)
val DarkLimeText = Color(0xFFC3FF38)
val DarkLimeSoft = Color(0xFF253614)
val DarkOnLime = Color(0xFF0D110A)
val DarkSuccess = Color(0xFF5CE07B)
val DarkWarning = Color(0xFFFBBF24)
val DarkDanger = Color(0xFFFF6B6B)

// Signature Lime Black (AMOLED) palette
val BlackBgCanvas = Color(0xFF000000)
val BlackBgSurface = Color(0xFF0A0A0A)
val BlackBgElevated = Color(0xFF141414)
val BlackBorder = Color(0xFF262626)
val BlackTextPrimary = Color(0xFFF5F5F5)
val BlackTextSecondary = Color(0xFFA3A3A3)
val BlackLimeAccent = Color(0xFFC3FF38)
val BlackLimeHover = Color(0xFFD2FF66)
val BlackLimeText = Color(0xFFC3FF38)
val BlackLimeSoft = Color(0xFF1A240E)
val BlackOnLime = Color(0xFF000000)
val BlackSuccess = Color(0xFF5CE07B)
val BlackWarning = Color(0xFFFBBF24)
val BlackDanger = Color(0xFFFF6B6B)

@Immutable
data class SpeechExtendedColors(
    val limeAccent: Color,
    val limeHover: Color,
    val limeText: Color,
    val limeSoft: Color,
    val onLime: Color,
    val success: Color,
    val warning: Color,
    val danger: Color
)

val LightExtendedColors = SpeechExtendedColors(
    limeAccent = LightLimeAccent,
    limeHover = LightLimeHover,
    limeText = LightLimeText,
    limeSoft = LightLimeSoft,
    onLime = LightOnLime,
    success = LightSuccess,
    warning = LightWarning,
    danger = LightDanger
)

val DarkExtendedColors = SpeechExtendedColors(
    limeAccent = DarkLimeAccent,
    limeHover = DarkLimeHover,
    limeText = DarkLimeText,
    limeSoft = DarkLimeSoft,
    onLime = DarkOnLime,
    success = DarkSuccess,
    warning = DarkWarning,
    danger = DarkDanger
)

val BlackExtendedColors = SpeechExtendedColors(
    limeAccent = BlackLimeAccent,
    limeHover = BlackLimeHover,
    limeText = BlackLimeText,
    limeSoft = BlackLimeSoft,
    onLime = BlackOnLime,
    success = BlackSuccess,
    warning = BlackWarning,
    danger = BlackDanger
)
