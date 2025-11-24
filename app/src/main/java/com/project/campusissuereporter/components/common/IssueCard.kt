package com.project.campusissuereporter.components.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.project.campusissuereporter.domain.model.Issue
import com.project.campusissuereporter.domain.model.IssueStatus
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun IssueCard(issue: Issue, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PillTag(
                    text = issue.issueCategory,
                    fg = MaterialTheme.colorScheme.onSecondaryContainer,
                    bg = MaterialTheme.colorScheme.secondaryContainer
                )
                PillTag(
                    text = issue.issueStatus.displayName,
                    fg = MaterialTheme.colorScheme.onPrimaryContainer,
                    bg = MaterialTheme.colorScheme.primaryContainer
                )
            }

            Spacer(Modifier.height(10.dp))

            // Location row
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "📍",
                    fontSize = 16.sp
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    buildAnnotatedString {
                        append("Location: ")
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                            append(issue.issueLocation)
                        }
                    },
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(10.dp))

            // Description
            Text(
                text = issue.issueDescription,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatDate(issue.createdAt),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                UpvoteChip(count = issue.upvotes)
            }
        }
    }
}

@Composable
fun PillTag(
    text: String,
    fg: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(bg, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(text = text, color = fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun UpvoteChip(count: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .border(
                1.dp, 
                MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), 
                RoundedCornerShape(12.dp)
            )
            .background(
                MaterialTheme.colorScheme.surface,
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("👍", fontSize = 14.sp)
        Spacer(Modifier.width(6.dp))
        Text(
            count.toString(), 
            fontSize = 12.sp, 
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * Format timestamp to readable date
 */
private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@Preview(showBackground = true)
@Composable
private fun IssueCardPreview() {
    val issue = Issue(
        id = "1",
        issueTitle = "Elevator Malfunction",
        issueDescription = "The elevator in the Science Building has been malfunctioning for over a week. It often gets stuck between the 2nd and 3rd floors, and the door fails to close properly. This has caused major inconvenience for students and staff, especially those carrying lab equipment or with mobility challenges.",
        issueCategory = "Facilities",
        issueStatus = IssueStatus.PENDING,
        issueLocation = "Science Block, 3rd Floor",
        issueImage = "",
        reporterId = "user123",
        upvotes = 9,
        createdAt = System.currentTimeMillis(),
        updatedAt = System.currentTimeMillis(),
        isAnonymous = true
    )

    MaterialTheme {
        Box(Modifier.background(MaterialTheme.colorScheme.background).padding(16.dp)) {
            IssueCard(issue)
        }
    }
}
