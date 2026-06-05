package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data.CommunityBoard
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.ui.theme.GroveSerif

/**
 * CommunityBoardsScreen shows study boards that OTHER users (and you) have
 * published to the cloud (Firebase Firestore).
 *
 * This is the CLOUD half of Grove:
 *   - Library screen  = YOUR boards, stored locally in Room.
 *   - Community screen = EVERYONE'S shared boards, stored in Firestore.
 *
 * LaunchedEffect(Unit) runs once when the screen first appears, triggering a
 * fetch from Firestore. The list then updates via the ViewModel's StateFlow.
 */
@Composable
fun CommunityBoardsScreen(viewModel: GroveViewModel) {
    val communityBoards by viewModel.communityBoards.collectAsState()

    // Fetch boards from the cloud the first time this screen opens.
    LaunchedEffect(Unit) {
        viewModel.loadCommunityBoards()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Header row: title + manual refresh button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Community",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                fontFamily = GroveSerif
            )

            // Re-download the latest boards from Firestore on demand.
            IconButton(onClick = { viewModel.loadCommunityBoards() }) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Refresh",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Text(
            text = "Study boards shared by learners everywhere 🌱",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (communityBoards.isEmpty()) {
            // Empty state — either nothing published yet, or still loading.
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No community boards yet.\nPublish one from a board's detail page!",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(communityBoards) { board ->
                    CommunityBoardCard(board = board)
                }
            }
        }
    }
}

/**
 * A single shared board, showing who published it.
 * Styled to match BoardCard/SearchResultCard so the app feels consistent.
 */
@Composable
fun CommunityBoardCard(board: CommunityBoard) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = board.title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = board.subject,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )

            if (board.goal.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "🎯 ${board.goal}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // "Published by" footer row
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Shared by ${board.publishedBy}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
        }
    }
}