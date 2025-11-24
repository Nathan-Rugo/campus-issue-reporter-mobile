package com.project.campusissuereporter.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
// IMPORT YOUR NEW COMPONENT HERE:
import com.project.campusissuereporter.components.common.TextInput
import com.project.campusissuereporter.ui.viewmodel.IssueViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    viewModel: IssueViewModel,
    onIssueSubmitted: () -> Unit
) {
    // 1. Observe Data from ViewModel
    val category by viewModel.formCategory.collectAsState()
    val location by viewModel.formLocation.collectAsState()
    val description by viewModel.formDescription.collectAsState()
    val isAnonymous by viewModel.formIsAnonymous.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // Dropdown state remains local UI state
    var isCategoryExpanded by remember { mutableStateOf(false) }
    val categories = listOf("Infrastructure", "Sanitation", "Public Safety", "Lighting", "Wi-Fi")
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {

        // --- Header ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Report Issue", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = { /* TODO: Scanner Logic */ }) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan QR")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- Category Dropdown ---
        // We keep the label here because Dropdown is not using your TextInput component
        Text(
            text = "Category",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        ExposedDropdownMenuBox(
            expanded = isCategoryExpanded,
            onExpandedChange = { isCategoryExpanded = !isCategoryExpanded }
        ) {
            OutlinedTextField(
                value = category,
                onValueChange = {},
                readOnly = true,
                placeholder = { Text("Select Category") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isCategoryExpanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(
                    type = ExposedDropdownMenuAnchorType.PrimaryNotEditable, // Or PrimaryEditable if you can type in it
                    enabled = true
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    unfocusedBorderColor = Color.Gray,
                    focusedBorderColor = Color(0xFF0D47A1)
                )
            )
            ExposedDropdownMenu(
                expanded = isCategoryExpanded,
                onDismissRequest = { isCategoryExpanded = false }
            ) {
                categories.forEach { selectionOption ->
                    DropdownMenuItem(
                        text = { Text(selectionOption) },
                        onClick = {
                            viewModel.onCategoryChange(selectionOption)
                            isCategoryExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- 1. Location Input ---
        // We removed the manual 'Text' label here because TextInput handles it now
        TextInput(
            label = "Location",
            value = location,
            onValueChange = { viewModel.onLocationChange(it) },
            placeholder = "e.g. Student Center Hallway",
            isSingleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- 2. Description Input ---
        TextInput(
            label = "Description",
            value = description,
            onValueChange = { viewModel.onDescriptionChange(it) },
            placeholder = "Describe the issue in detail...",
            isSingleLine = false
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- Anonymous Toggle ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Submit anonymously", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Switch(
                checked = isAnonymous,
                onCheckedChange = { viewModel.onAnonymousChange(it) },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = Color(0xFF0D47A1), // Matches your app blue
                    checkedThumbColor = Color.White
                )
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // --- Submit Button ---
        Button(
            onClick = {
                // TODO: Replace "user_123" with actual logic from FirebaseAuth
                val currentUserId = "user_123"

                viewModel.submitReport(currentUserId) { result ->
                    if (result.isSuccess) {
                        Toast.makeText(context, "Issue Reported Successfully!", Toast.LENGTH_SHORT).show()
                        onIssueSubmitted() // Navigate back
                    } else {
                        Toast.makeText(context, "Error: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D47A1))
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("REPORT ISSUE", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}