package com.project.campusissuereporter.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.project.campusissuereporter.domain.model.IssueStatus
import com.project.campusissuereporter.ui.viewmodel.IssueViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun IssueDetailScreen(
    issueId: String,
    viewModel: IssueViewModel,
    navController: NavController
) {
    // 1. Fetch Issue Data
    LaunchedEffect(issueId) {
        viewModel.getIssueById(issueId)
    }

    val issueState by viewModel.selectedIssue.collectAsState()
    val reporterName by viewModel.issueReporterName.collectAsState()

    // 2. Fetch Reporter Name Logic
    LaunchedEffect(issueState) {
        issueState?.let { issue ->
            if (!issue.isAnonymous) {
                viewModel.fetchReporterName(issue.reporterId)
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface // Matches the white background of the card
    ) { paddingValues ->

        if (issueState == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            val issue = issueState!!

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // --- MAIN HEADER ---
                Text(
                    text = "Issue Details",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(24.dp))

                // --- SUB HEADER ---
                Text(
                    text = "Details",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                // ==========================================
                // CARD STYLING APPLIED BELOW
                // ==========================================

                // 1. Category and Status Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Category Badge (Copied logic)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = getCategoryColor(issue.issueCategory)
                    ) {
                        Text(
                            text = issue.issueCategory,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }

                    // Status Badge (Copied logic)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = getStatusColor(issue.issueStatus)
                    ) {
                        Text(
                            text = issue.issueStatus.name, // Using .name in case displayName isn't in your enum yet
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF8B4513), // Brown text as requested
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 2. Location with pin icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "📍",
                        fontSize = 20.sp,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = "Location: ${issue.issueLocation}",
                        style = MaterialTheme.typography.bodyLarge, // Slightly larger for details screen
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 3. Description
                Text(
                    text = issue.issueDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    lineHeight = 22.sp,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 4. Date
                Text(
                    text = formatDate(issue.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 5. Reported By Section (New)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Reported by: ",
                        fontWeight = FontWeight.Normal,
                        fontSize = 15.sp
                    )
                    Text(
                        text = if (issue.isAnonymous) "Anonymous" else reporterName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Spacer(modifier = Modifier.height(48.dp))

                // 6. BIG UPVOTE BUTTON
                Button(
                    onClick = { viewModel.upvoteIssue(issueId) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF003366)) // Strathmore Blue
                ) {
                    Text(
                        text = "UPVOTE 👍 (${issue.upvotes})",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ==========================================
// HELPER FUNCTIONS (Copied from your IssueCard)
// ==========================================

private fun getCategoryColor(category: String): Color {
    return when (category.lowercase()) {
        "wi-fi", "wifi" -> Color(0xFF9575CD) // Purple
        "infrastructure" -> Color(0xFF4FC3F7) // Blue
        "maintenance" -> Color(0xFFFFB74D) // Orange
        "security" -> Color(0xFFE57373) // Red
        else -> Color(0xFF81C784) // Green
    }
}

private fun getStatusColor(status: IssueStatus): Color {
    return when (status) {
        IssueStatus.PENDING -> Color(0xFFFFD54F) // Yellow
        IssueStatus.IN_PROGRESS -> Color(0xFF64B5F6) // Blue
        IssueStatus.RESOLVED -> Color(0xFF81C784) // Green
        else -> Color(0xFFFFB74D) // Reported/Orange
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}