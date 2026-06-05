package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import kotlin.collections.find
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.ui.theme.GroveSerif

/**
 * BoardDetailScreen demonstrates FULL CRUD plus CLOUD publishing plus FOCUS:
 *   READ    — shows the board details
 *   UPDATE  — "Edit" button opens an inline edit form (viewModel.updateBoard)
 *   DELETE  — "Delete" button removes the board (viewModel.deleteBoard)
 *   PUBLISH — "Publish to Community" pushes to Firestore (cloud)
 *   FOCUS   — "Start Focus Mode" opens the accelerometer-powered timer screen
 */
@Composable
fun BoardDetailScreen(viewModel: GroveViewModel, navController: NavController, boardId: Int) {
    // READ — find the board in the live list from the database
    val boards by viewModel.boards.collectAsState()
    val board = boards.find { it.id == boardId }

    // Local UI state: are we in edit mode?
    var isEditing by remember { mutableStateOf(false) }

    // Local state for the edit form (only used when isEditing == true)
    var editTitle by remember(board) { mutableStateOf(board?.title ?: "") }
    var editSubject by remember(board) { mutableStateOf(board?.subject ?: "") }
    var editGoal by remember(board) { mutableStateOf(board?.goal ?: "") }

    // Local state for the delete confirmation dialog
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Snackbar host + coroutine scope to show a "Published!" confirmation message.
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)   // respect the Scaffold's padding
                .padding(16.dp)
        ) {
            // Header row with back button + title
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    "Board Detail",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp),
                    fontFamily = GroveSerif
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (board == null) {
                Text("Board not found.")
            } else {
                // ----- READ mode (default) -----
                if (!isEditing) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(board.title, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = GroveSerif)
                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                "Subject", fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                            Text(board.subject, fontSize = 16.sp, fontWeight = FontWeight.Medium)

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                "Goal", fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                            Text(
                                board.goal.ifBlank { "No goal set." },
                                fontSize = 16.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // EDIT + DELETE action buttons (demonstrates U and D of CRUD)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // UPDATE trigger — switch into edit mode
                        Button(
                            onClick = { isEditing = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Edit")
                        }

                        // DELETE trigger — open confirmation dialog
                        OutlinedButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Delete")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // PUBLISH — pushes this board to Firestore (the cloud Community feed).
                    // Uses the 'tertiary' colour so it visually stands apart from Edit/Delete.
                    Button(
                        onClick = {
                            viewModel.publishBoard(board)
                            scope.launch {
                                snackbarHostState.showSnackbar("Published to Community! 🌱")
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary
                        )
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Publish to Community")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // FOCUS MODE — opens a screen that uses the accelerometer
                    // to track study time while the phone is face-down.
                    OutlinedButton(
                        onClick = {
                            val encoded = java.net.URLEncoder.encode(board.title, "UTF-8")
                            navController.navigate("FocusMode/${board.id}/$encoded")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Timer, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Start Focus Mode")
                    }
                } else {
                    // ----- EDIT mode -----
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Edit Board", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = editTitle,
                                onValueChange = { editTitle = it },
                                label = { Text("Title") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = editSubject,
                                onValueChange = { editSubject = it },
                                label = { Text("Subject") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = editGoal,
                                onValueChange = { editGoal = it },
                                label = { Text("Goal") },
                                modifier = Modifier.fillMaxWidth(),
                                maxLines = 3
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                // SAVE — performs the actual UPDATE in Room
                                Button(
                                    onClick = {
                                        if (editTitle.isNotBlank() && editSubject.isNotBlank()) {
                                            // .copy() makes a new StudyBoard with the same id
                                            // so Room knows WHICH row to update.
                                            viewModel.updateBoard(
                                                board.copy(
                                                    title = editTitle,
                                                    subject = editSubject,
                                                    goal = editGoal
                                                )
                                            )
                                            isEditing = false
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Save")
                                }

                                // CANCEL — discard edits, go back to read mode
                                OutlinedButton(
                                    onClick = { isEditing = false },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Cancel")
                                }
                            }
                        }
                    }
                }

                // ----- DELETE confirmation dialog -----
                if (showDeleteDialog) {
                    AlertDialog(
                        onDismissRequest = { showDeleteDialog = false },
                        title = { Text("Delete board?") },
                        text = { Text("This will permanently remove \"${board.title}\".") },
                        confirmButton = {
                            TextButton(onClick = {
                                // Call the DELETE method on the ViewModel,
                                // then close the dialog and pop back to Library.
                                viewModel.deleteBoard(board)
                                showDeleteDialog = false
                                navController.popBackStack()
                            }) {
                                Text("Delete", color = MaterialTheme.colorScheme.error)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDeleteDialog = false }) {
                                Text("Cancel")
                            }
                        }
                    )
                }
            }
        }
    }
}