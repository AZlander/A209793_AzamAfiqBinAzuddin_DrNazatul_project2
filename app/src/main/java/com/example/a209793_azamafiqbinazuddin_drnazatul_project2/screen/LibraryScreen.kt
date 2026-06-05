package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data.StudyBoard
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.ui.theme.GroveSerif

@Composable
fun LibraryScreen(viewModel: GroveViewModel, navController: NavController) {
    val boards by viewModel.boards.collectAsState()  // 👈 real data

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Library", fontSize = 28.sp, fontWeight = FontWeight.Bold, fontFamily = GroveSerif)

            // + button to go to AddBoardScreen
            Button(onClick = { navController.navigate("AddBoard") }) {
                Text("+ New")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (boards.isEmpty()) {
            // Empty state
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "No boards yet.\nTap '+ New' to create one!",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(boards) { board ->
                    BoardCard(board = board, onClick = {
                        navController.navigate("BoardDetail/${board.id}")
                    })
                }
            }
        }
    }
}

@Composable
fun BoardCard(board: StudyBoard, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(board.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(board.subject, fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
            if (board.goal.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("🎯 ${board.goal}", fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

