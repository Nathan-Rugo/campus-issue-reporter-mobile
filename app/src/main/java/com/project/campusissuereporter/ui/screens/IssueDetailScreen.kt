package com.project.campusissuereporter.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.project.campusissuereporter.domain.model.IssueStatus
import com.project.campusissuereporter.ui.viewmodel.IssueViewModel
import java.text.SimpleDateFormat
import java.util.*

// Design colors from AdminIssuesScreen (Figma)
private val PrimaryBlue = Color(0xFF02338D)
private val PendingOrange = Color(0xFFFFA500)
private val InProgressBlue = Color(0xFF2196F3)
private val ResolvedGreen = Color(0xFF4CAF50)
private val WiFiPurple = Color(0xFFB39DDB)
private val WaterBlue = Color(0xFF90CAF9)
private val CleannessPink = Color(0xFFFFB3E6)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IssueDetailScreen(
    navController: NavController,
    issueId: String,
    viewModel: IssueViewModel
) {
    // 1. Logic & Context (Unchanged)
    val issue by viewModel.selectedIssue.collectAsState()
    val reporterName by viewModel.reporterName.collectAsState()
    val currentUser = FirebaseAuth.getInstance().currentUser

    LaunchedEffect(issueId) {
        viewModel.loadIssueDetails(issueId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { }, // Empty title to match clean look, header is in body
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        if (issue == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryBlue)
            }
        } else {
            val item = issue!!
            val isVotedByUser = item.votedBy.contains(currentUser?.uid)

            // Determine Colors based on Admin Logic
            val categoryColor = when (item.issueCategory.lowercase()) {
                "wi-fi", "wifi" -> WiFiPurple
                "water" -> WaterBlue
                "cleanliness" -> CleannessPink
                else -> WiFiPurple // Fallback
            }

            val (statusText, statusColor) = when (item.issueStatus) {
                IssueStatus.PENDING, IssueStatus.REPORTED -> "Pending" to PendingOrange
                IssueStatus.IN_PROGRESS -> "In Progress" to InProgressBlue
                IssueStatus.RESOLVED -> "Resolved" to ResolvedGreen
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Text(
                    text = "Issue Details",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(24.dp))

                // CHIPS ROW (Using Admin Style)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Category Badge
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = categoryColor
                    ) {
                        Text(
                            text = item.issueCategory,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontSize = 14.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Status Badge
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = statusColor
                    ) {
                        Text(
                            text = statusText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontSize = 14.sp,
                            color = Color.White, // White text like Admin screen
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // LOCATION ROW
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "📍",
                        fontSize = 20.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Location: ${item.issueLocation}",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // DESCRIPTION
                Text(
                    text = "Description",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.issueDescription,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // REPORTED BY (Logic Maintained)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Reported by: ",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if(item.isAnonymous) "Anonymous" else reporterName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // TIMESTAMP
                Text(
                    text = formatDate(item.createdAt),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(48.dp))

                // UPVOTE BUTTON (Styled with PrimaryBlue)
                Button(
                    onClick = {
                        currentUser?.let { user ->
                            viewModel.toggleUpvote(item.id, user.uid)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue // Using Admin Blue
                    )
                ) {
                    Text(
                        text = if (isVotedByUser) "VOTED" else "UPVOTE",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Default.ThumbUp, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "(${item.upvotes})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

// Format timestamp to match Admin Screen style
private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}