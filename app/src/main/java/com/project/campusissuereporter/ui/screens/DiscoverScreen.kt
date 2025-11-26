package com.project.campusissuereporter.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.project.campusissuereporter.domain.model.Issue
import com.project.campusissuereporter.ui.components.IssueCard


@Composable
fun DiscoverScreen(
    modifier: Modifier = Modifier,
    issues: List<Issue>,
    showMyIssues: Boolean,
    onToggleView: (Boolean) -> Unit,
    username: String = "User",
    onIssueClick: (String) -> Unit,
    limitedView: Boolean = false, // New parameter to control if we show limited view
    onShowMore: () -> Unit = {} // Callback when Show More is clicked
) {
    var searchQuery by remember { mutableStateOf("") }
    var showAll by remember { mutableStateOf(!limitedView) }
    
    // Filter issues based on search query
    val filteredIssues = remember(issues, searchQuery) {
        if (searchQuery.isBlank()) {
            issues
        } else {
            issues.filter {
                it.issueTitle.contains(searchQuery, ignoreCase = true) ||
                it.issueDescription.contains(searchQuery, ignoreCase = true) ||
                it.issueLocation.contains(searchQuery, ignoreCase = true) ||
                it.issueCategory.contains(searchQuery, ignoreCase = true)
            }
        }
    }
    
    // Apply limit if in limited view mode
    val displayedIssues = remember(filteredIssues, showAll, limitedView) {
        if (limitedView && !showAll) {
            filteredIssues.take(5)
        } else {
            filteredIssues
        }
    }
    
    val hasMore = limitedView && !showAll && filteredIssues.size > 5

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 16.dp)
        ) {
            // Greeting Header
            Text(
                text = "Hello, $username!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                placeholder = {
                    Text(
                        text = "Search by category or location",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                shape = RoundedCornerShape(50.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.outline,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = MaterialTheme.colorScheme.primary
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Toggle Buttons: My Issues / All Issues
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // My Issues Button
                Button(
                    onClick = { onToggleView(true) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (showMyIssues) 
                            MaterialTheme.colorScheme.primary 
                        else 
                            MaterialTheme.colorScheme.surface,
                        contentColor = if (showMyIssues) 
                            Color.White 
                        else 
                            MaterialTheme.colorScheme.onSurface
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = if (showMyIssues) 0.dp else 1.dp
                    )
                ) {
                    Text(
                        text = "My Issues",
                        fontWeight = if (showMyIssues) FontWeight.Bold else FontWeight.Normal
                    )
                }

                // All Issues Button
                Button(
                    onClick = { onToggleView(false) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!showMyIssues) 
                            MaterialTheme.colorScheme.primary 
                        else 
                            MaterialTheme.colorScheme.surface,
                        contentColor = if (!showMyIssues) 
                            Color.White 
                        else 
                            MaterialTheme.colorScheme.onSurface
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = if (!showMyIssues) 0.dp else 1.dp
                    )
                ) {
                    Text(
                        text = "All Issues",
                        fontWeight = if (!showMyIssues) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Issues List
            if (displayedIssues.isEmpty()) {
                // Empty State
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isBlank()) "No issues found" else "No matching issues",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(displayedIssues) { issue ->
                        IssueCard(
                            issue = issue,
                            onClick = { onIssueClick(issue.id) }
                        )
                    }
                    
                    // Show More button
                    if (hasMore) {
                        item {
                            Button(
                                onClick = onShowMore,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 16.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Text(
                                    text = "Show More (${filteredIssues.size - 5} more issues)",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

