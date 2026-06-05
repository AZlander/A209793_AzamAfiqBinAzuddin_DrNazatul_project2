package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data.Book
import androidx.compose.material.icons.filled.CameraAlt
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.ui.theme.GroveSerif

@Composable
fun AddBoardScreen(viewModel: GroveViewModel, navController: NavController) {
    var title   by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var goal    by remember { mutableStateOf("") }

    // Book search state, observed from the ViewModel.
    var bookQuery by remember { mutableStateOf("") }
    val bookResults by viewModel.bookResults.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val searchError by viewModel.searchError.collectAsState()   // error message (e.g. 429)

    /** Listen for the scanned text coming back from ScanTitleScreen.
     * Navigation's SavedStateHandle lets the previous screen "receive" a value.
     */

    val backStackEntry = navController.currentBackStackEntry
    LaunchedEffect(backStackEntry) {
        backStackEntry
            ?.savedStateHandle
            ?.getLiveData<String>("scanned_text")
            ?.observeForever { scanned ->
                if (!scanned.isNullOrBlank()) {
                    bookQuery = scanned                       // fill the search box
                    backStackEntry.savedStateHandle.remove<String>("scanned_text") // consume it
                }
            }
    }

    // Clear any leftover search results/errors when the user leaves this screen.
    DisposableEffect(Unit) {
        onDispose { viewModel.clearBookResults() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Back button + Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "New Study Board",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp),
                fontFamily = GroveSerif
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ---------- BOOK SEARCH (Google Books API) ----------
        // Optional helper: search a real book and tap it to autofill the
        // title + subject fields below.
        Text(
            text = "📖 Find a book (optional)",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = bookQuery,
                onValueChange = { bookQuery = it },
                label = { Text("Search book title") },
                placeholder = { Text("e.g. Android Programming") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = { viewModel.searchBooks(bookQuery) }) {
                        Icon(Icons.Filled.Search, contentDescription = "Search books")
                    }
                }
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Scan button — opens the camera screen to OCR a book title.
            IconButton(onClick = { navController.navigate("ScanTitle") }) {
                Icon(
                    Icons.Filled.CameraAlt,
                    contentDescription = "Scan book title with camera",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Show a spinner while the network call is running.
        if (isSearching) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp))
            }
        }

        // Show an error message if the search failed (e.g. rate-limited / no internet).
        searchError?.let { error ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp
            )
        }

        // Show results in a short scrollable list. Tapping a book fills the form.
        if (bookResults.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.heightIn(max = 220.dp)   // cap height so the form stays visible
            ) {
                items(bookResults) { book ->
                    BookResultCard(book = book, onClick = {
                    // Book is optional. Picking one fills SUBJECT with the book title.
                    // Board Title and Goal stay whatever the user typed themselves.
                    subject = book.title
                    viewModel.clearBookResults()
                    bookQuery = ""
                })
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(20.dp))

        // ---------- BOARD FORM ----------
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Board Title") },
            placeholder = { Text("e.g. Final Exam Prep") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = subject,
            onValueChange = { subject = it },
            label = { Text("Subject") },
            placeholder = { Text("e.g. Android Development") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = goal,
            onValueChange = { goal = it },
            label = { Text("Goal") },
            placeholder = { Text("e.g. Finish all labs by Friday") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Submit button
        Button(
            onClick = {
                if (title.isNotBlank() && subject.isNotBlank()) {
                    viewModel.addBoard(title, subject, goal)
                    navController.popBackStack() // go back to Library
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Create Board")
        }
    }
}

/**
 * One book search result. Shows the cover (via Coil), title and author.
 * Tapping it autofill the board form above.
 */
@Composable
fun BookResultCard(book: Book, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Cover image loaded from the URL. AsyncImage handles loading/errors.
            AsyncImage(
                model = book.thumbnailUrl,
                contentDescription = "Book cover",
                modifier = Modifier.size(width = 40.dp, height = 56.dp),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 2,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = book.author,
                    fontSize = 12.sp,
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
    }
}