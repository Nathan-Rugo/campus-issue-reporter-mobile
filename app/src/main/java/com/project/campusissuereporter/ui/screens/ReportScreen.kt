package com.project.campusissuereporter.ui.screens

import android.widget.Toast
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
// Google Code Scanner Imports
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.barcode.common.Barcode
// Custom Components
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

    // Dropdown state
    var isCategoryExpanded by remember { mutableStateOf(false) }
    val categories = listOf("Infrastructure", "Sanitation", "Public Safety", "Lighting", "Wi-Fi")
    val context = LocalContext.current

    // --- Initialize the Scanner Client ---
    val scanner = remember {
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE) // Only look for QRs
            .build()
        GmsBarcodeScanning.getClient(context, options)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {

            // --- Header ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Report Issue",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                // --- Scanner Button ---
                IconButton(
                    onClick = {
                        scanner.startScan()
                            .addOnSuccessListener { barcode ->
                                // When scan is successful, get the raw text
                                val scannedValue = barcode.rawValue
                                if (scannedValue != null) {
                                    // Update the ViewModel immediately
                                    viewModel.onLocationChange(scannedValue)
                                    Toast.makeText(context, "Location set: $scannedValue", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = "Scan QR",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- Category Dropdown ---
            Text(
                text = "Category",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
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
                    placeholder = { 
                        Text(
                            "Select Category",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ) 
                    },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isCategoryExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(
                            type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                            enabled = true
                        ),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        disabledContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledTextColor = MaterialTheme.colorScheme.onSurface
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

            // --- Location Input ---
            // This will automatically update when the QR scan finishes because it observes 'location'
            TextInput(
                label = "Location",
                value = location,
                onValueChange = { viewModel.onLocationChange(it) },
                placeholder = "e.g. Student Center Hallway",
                isSingleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // --- Description Input ---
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
                Text(
                    text = "Submit anonymously",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Switch(
                    checked = isAnonymous,
                    onCheckedChange = { viewModel.onAnonymousChange(it) },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                        checkedThumbColor = Color.White,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                        uncheckedThumbColor = MaterialTheme.colorScheme.outline
                    )
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- Submit Button ---
            Button(
                onClick = {
                    val currentUserId = "user_123" // TODO: Use real ID from Auth

                    viewModel.submitReport(currentUserId) { result ->
                        if (result.isSuccess) {
                            Toast.makeText(context, "Issue Reported Successfully!", Toast.LENGTH_SHORT).show()
                            onIssueSubmitted()
                        } else {
                            Toast.makeText(context, "Error: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Text(
                        text = "REPORT ISSUE",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}