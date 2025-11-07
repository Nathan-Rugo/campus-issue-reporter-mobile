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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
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

@Immutable
data class Issue(
    val description: String,
    val category: String,
    val status: String,
    val location: String,
    val upvotes: Int,
    val dateTime: String
)

@Composable
fun IssueCard(issue: Issue, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Color(0xFFC2C0C0)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PillTag(
                    text = issue.category,
                    fg = Color(0xFF3F3D56),
                    bg = Color(0xFFD9D6FE)
                )
                PillTag(
                    text = issue.status,
                    fg = Color(0xFF135EBD),
                    bg = Color(0xFFD6E6FF)
                )
            }

            Spacer(Modifier.height(10.dp))

            // Location row
            Row(verticalAlignment = Alignment.CenterVertically) {
//                Icon(
////                    imageVector = Icons.Outlined.LocationOn,
//                    contentDescription = "Location",
//                    tint = Color(0xFFE53935),
//                    modifier = Modifier.size(16.dp)
//                )
                Spacer(Modifier.width(6.dp))
                Text(
                    buildAnnotatedString {
                        append("Location: ")
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                            append(issue.location)
                        }
                    },
                    color = Color(0xFF4B5563),
                    fontSize = 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(10.dp))

            // Description
            Text(
                text = issue.description,
                color = Color(0xFF6B7280),
                fontSize = 14.sp,
                lineHeight = 20.sp ,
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
                    text = issue.dateTime,
                    color = Color(0xFF374151),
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
            .border(1.dp, Color(0xFFE6E6E6), RoundedCornerShape(12.dp))
            .background(Color(0xFFFFFDF7), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("👍", fontSize = 14.sp)
        Spacer(Modifier.width(6.dp))
        Text(count.toString(), fontSize = 12.sp, color = Color(0xFF6B7280), fontWeight = FontWeight.SemiBold)
    }
}



@Preview(showBackground = true)
@Composable
private fun IssueCardPreview() {
    val issue = Issue(
        description = "The elevator in the Science Building has been malfunctioning for over a week. It often gets stuck between the 2nd and 3rd floors, and the door fails to close properly. This has caused major inconvenience for students and staff, especially those carrying lab equipment or with mobility challenges.",
        category = "Facilities",
        status = "Pending",
        location = "Science Block, 3rd Floor",
        upvotes = 9,
        dateTime = "Mar 10, 2025 • 9:30 AM"
    )

    Box(Modifier.background(Color(0xFFF0F2F5)).padding(16.dp)) {
        IssueCard(issue)
    }
}
