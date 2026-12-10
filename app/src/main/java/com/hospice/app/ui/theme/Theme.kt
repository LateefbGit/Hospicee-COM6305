package com.hospice.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Calm teal palette: clear contrast on white, readable for clinical staff. */
private val HospiceColors = lightColorScheme(
    primary = Color(0xFF0B6E6E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCDEDED),
    onPrimaryContainer = Color(0xFF003737),
    secondary = Color(0xFF4A6363),
    secondaryContainer = Color(0xFFCCE8E7),
    onSecondaryContainer = Color(0xFF051F1F),
    tertiary = Color(0xFF8A5A00),
    background = Color(0xFFF6FAFA),
    surface = Color(0xFFF6FAFA),
    surfaceVariant = Color(0xFFE3EEEE),
    error = Color(0xFFB3261E)
)

private val HospiceShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun HospiceTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = HospiceColors, shapes = HospiceShapes, content = content)
}
