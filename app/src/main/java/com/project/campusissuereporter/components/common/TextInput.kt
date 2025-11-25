package com.project.campusissuereporter.components.common
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun TextInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    isSingleLine: Boolean = true
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        // 1. The Label (e.g. "Location")
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // 2. The Input Box
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { 
                Text(
                    text = placeholder,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ) 
            },

            // Logic: If it's not single line (Description), give it a minimum height
            modifier = Modifier
                .fillMaxWidth()
                .then(if (!isSingleLine) Modifier.heightIn(min = 120.dp) else Modifier),

            singleLine = isSingleLine,
            maxLines = if (isSingleLine) 1 else 10,

            // Styling to match theme
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                cursorColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@Preview(showBackground = true, name = "Text Input Component")
@Composable
fun TextInputPreview() {
    // We use a Column just to stack two examples in the preview
    Column(modifier = Modifier.padding(16.dp)) {

        // Example 1: Location style (Single Line)
        TextInput(
            label = "Location",
            value = "",
            onValueChange = {},
            placeholder = "e.g. Library Hallway",
            isSingleLine = true
        )

        // Spacer for visual separation in preview
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.heightIn(20.dp))

        // Example 2: Description style (Multi-line / Big box)
        TextInput(
            label = "Description",
            value = "The projector is broken and the screen is torn.",
            onValueChange = {},
            placeholder = "Describe the issue...",
            isSingleLine = false
        )
    }
}