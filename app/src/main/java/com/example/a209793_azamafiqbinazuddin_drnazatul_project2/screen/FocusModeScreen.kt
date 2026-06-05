package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.sensor.MotionDetector
import kotlinx.coroutines.delay
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.ui.theme.GroveSerif

/**
 * FocusModeScreen uses the ACCELEROMETER sensor to power a focus timer.
 *
 * Idea (mapped to the problem statement — building daily learning habits):
 *   The user places their phone FACE DOWN on the desk to start focusing.
 *   The timer counts study seconds. The moment the phone is picked up
 *   (distraction!), the timer pauses. Putting it down resumes it.
 *
 * Sensor → Flow<Boolean> from MotionDetector.faceDownFlow().
 * Timer  → a coroutine that ticks every second WHILE a session is active
 *          AND the phone is face down.
 */
@Composable
fun FocusModeScreen(
    viewModel: GroveViewModel,
    navController: NavController,
    boardTitle: String,
    boardId: Int
) {
    val context = LocalContext.current

    // Wrap the sensor wrapper in remember so we don't recreate it every recomposition.
    val motionDetector = remember { MotionDetector(context) }

    // Live face-down state, observed from the sensor Flow.
    val isFaceDown by motionDetector.faceDownFlow()
        .collectAsState(initial = false)

    // Whether the user has started a session (tapped Start).
    var isSessionActive by remember { mutableStateOf(false) }

    // Total focused seconds in this session.
    var focusedSeconds by remember { mutableIntStateOf(0) }

    // Coroutine timer: ticks only while a session is active AND phone is face down.
    // The keys mean: "restart this effect whenever either flag changes."
    LaunchedEffect(isSessionActive, isFaceDown) {
        while (isSessionActive && isFaceDown) {
            delay(1000L)
            focusedSeconds++
        }
    }

    // Background colour smoothly shifts to green when focused, grey when paused.
    val statusColor by animateColorAsState(
        targetValue = when {
            !isSessionActive -> MaterialTheme.colorScheme.surfaceVariant
            isFaceDown -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.errorContainer
        },
        label = "statusColor"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                "Focus Mode",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp),
                fontFamily = GroveSerif
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Which board this session is for
        Text(
            text = "Studying: $boardTitle",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Big status disc — colour reflects current focus state.
        Box(
            modifier = Modifier
                .size(220.dp)
                .clip(CircleShape)
                .background(statusColor)
                .align(Alignment.CenterHorizontally),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = formatTime(focusedSeconds),
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontFamily = GroveSerif
                )
                Text(
                    text = statusLabel(isSessionActive, isFaceDown),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Helper hint card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "🌱 How it works",
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Tap Start, then place your phone face down on the desk. " +
                            "The timer pauses the moment you pick it back up. " +
                            "Tap Stop when you're done.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Start / Stop button toggles the session.
        Button(
            onClick = {
                if (isSessionActive) {
                    // STOP: persist the session to Room (the streak counter
                    // on Home will pick it up automatically via Room's Flow).
                    // Sessions under 30 seconds are ignored inside the ViewModel.
                    viewModel.saveFocusSession(
                        boardId = boardId,
                        durationSeconds = focusedSeconds
                    )
                    isSessionActive = false
                    focusedSeconds = 0
                } else {
                    // Start a new session.
                    focusedSeconds = 0
                    isSessionActive = true
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isSessionActive)
                    MaterialTheme.colorScheme.error
                else
                    MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(
                imageVector = if (isSessionActive) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                contentDescription = null
            )
            Spacer(Modifier.width(8.dp))
            Text(if (isSessionActive) "Stop Session" else "Start Focus Session")
        }
    }
}

/** Formats seconds as MM:SS (e.g. 125 → "02:05"). */
private fun formatTime(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

/** Human-readable label under the timer. */
private fun statusLabel(isSessionActive: Boolean, isFaceDown: Boolean): String = when {
    !isSessionActive -> "Ready"
    isFaceDown -> "Focused 🌱"
    else -> "Paused — pick up detected"
}