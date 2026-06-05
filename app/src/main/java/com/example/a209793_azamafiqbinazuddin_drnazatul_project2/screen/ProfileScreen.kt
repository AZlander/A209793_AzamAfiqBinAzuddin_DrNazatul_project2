package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data.UserProfile
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.ui.theme.GroveSerif
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.ui.theme.GroveTheme

@Composable
fun ProfileScreen(viewModel: GroveViewModel) {
    // Pull the profile + supporting stats from the ViewModel.
    val userProfile by viewModel.userProfile.collectAsState()
    val boards by viewModel.boards.collectAsState()
    val streak by viewModel.currentStreak.collectAsState()
    // Total sessions = total entries in the focus_sessions table.
    // We expose this through the existing sessions Flow indirectly by
    // computing it from boards + a small helper. Simpler: just count
    // via a derived flow read here.
    val sessionsCount by viewModel.totalSessionsCount.collectAsState()

    ProfileScreenContent(
        userProfile = userProfile,
        boardsCount = boards.size,
        sessionsCount = sessionsCount,
        streak = streak,
        onUpdateProfile = { name, bio -> viewModel.updateProfile(name, bio) }
    )
}

@Composable
fun ProfileScreenContent(
    userProfile: UserProfile,
    boardsCount: Int,
    sessionsCount: Int,
    streak: Int,
    onUpdateProfile: (String, String) -> Unit
) {
    var editName by remember { mutableStateOf(userProfile.username) }
    var editBio by remember { mutableStateOf(userProfile.bio) }

    // Keep the edit fields in sync if the profile changes from elsewhere.
    LaunchedEffect(userProfile) {
        editName = userProfile.username
        editBio = userProfile.bio
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top-right settings icon
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = { /* future implementation */ }) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Avatar — bigger, theme-tinted, with subtle shadow via container colour.
        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = "Profile Avatar",
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Username — serif, matches the journal aesthetic of the headings.
        Text(
            text = userProfile.username,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = GroveSerif,
            color = MaterialTheme.colorScheme.onBackground
        )

        // Bio — sans-serif, slightly muted.
        Text(
            text = userProfile.bio,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Stats row — three little metric cards showing real engagement data.
        // Uses data that already flows through the ViewModel: nothing new added.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatTile(label = "Boards", value = boardsCount.toString(), emoji = "📚",
                modifier = Modifier.weight(1f))
            StatTile(label = "Sessions", value = sessionsCount.toString(), emoji = "🌱",
                modifier = Modifier.weight(1f))
            StatTile(label = "Streak", value = streak.toString(), emoji = "🔥",
                modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Edit card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Edit Profile",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.align(Alignment.Start),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text("Username") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = editBio,
                    onValueChange = { editBio = it },
                    label = { Text("Bio") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onUpdateProfile(editName, editBio) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Save Changes")
                }
            }
        }
    }
}

/**
 * A single stat tile (Boards / Sessions / Streak).
 * Visually mirrors the StatsCard on Home but in a smaller, three-up layout.
 */
@Composable
fun StatTile(label: String, value: String, emoji: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = label,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    GroveTheme {
        ProfileScreenContent(
            userProfile = UserProfile(
                username = "Azam Afiq",
                bio = "Planting new ideas."
            ),
            boardsCount = 5,
            sessionsCount = 12,
            streak = 3,
            onUpdateProfile = { _, _ -> }
        )
    }
}