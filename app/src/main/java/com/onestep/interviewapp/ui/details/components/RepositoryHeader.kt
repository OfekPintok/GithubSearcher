package com.onestep.interviewapp.ui.details.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.onestep.interviewapp.ui.theme.InterviewAppTheme

@Composable
fun RepositoryHeader(
    name: String,
    description: String?,
    isStarred: Boolean,
    onStarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = onStarClick) {
                Icon(
                    imageVector = if (isStarred) Icons.Filled.Star else Icons.Outlined.Star,
                    contentDescription = if (isStarred) "Unstar" else "Star",
                    tint = if (isStarred) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (description != null) {
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Preview(name = "Not Starred", showBackground = true)
@Composable
private fun RepositoryHeaderPreviewNotStarred() {
    MaterialTheme {
        RepositoryHeader(
            name = "android",
            description = "Sample repository for Android development",
            isStarred = false,
            onStarClick = {}
        )
    }
}

@Preview(name = "Starred", showBackground = true)
@Composable
private fun RepositoryHeaderPreviewStarred() {
    MaterialTheme {
        RepositoryHeader(
            name = "kotlin",
            description = "The Kotlin Programming Language",
            isStarred = true,
            onStarClick = {}
        )
    }
}

@Preview(name = "No Description", showBackground = true)
@Composable
private fun RepositoryHeaderPreviewNoDescription() {
    InterviewAppTheme {
        RepositoryHeader(
            name = "compose-samples",
            description = null,
            isStarred = true,
            onStarClick = {}
        )
    }
}
