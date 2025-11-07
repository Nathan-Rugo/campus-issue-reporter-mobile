package com.project.campusissuereporter.components.common

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Standard page title component (24sp as per Figma)
 * Uses JetBrains Mono NL Bold
 */
@Composable
fun PageTitle(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onBackground
) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineSmall, // 24sp Bold
        color = color,
        modifier = modifier
    )
}

/**
 * Standard field label component
 * Uses JetBrains Mono NL Medium
 */
@Composable
fun FieldLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onBackground
) {
    Text(
        text = text,
        fontSize = 16.sp,
        fontWeight = FontWeight.Medium,
        color = color,
        modifier = modifier
    )
}

/**
 * Standard body text component
 * Uses JetBrains Mono NL Regular
 */
@Composable
fun BodyText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
    fontSize: Int = 14
) {
    Text(
        text = text,
        fontSize = fontSize.sp,
        color = color,
        modifier = modifier
    )
}
