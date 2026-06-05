package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.screen

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview as CameraPreview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.nio.ByteBuffer
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.ui.theme.GroveSerif

/**
 * ScanTitleScreen — captures a photo, runs OCR, lets the user pick a line.
 *
 * Two UI modes:
 *   - Live preview mode: shows the camera feed + Capture button.
 *   - Result mode: shows the CAPTURED PHOTO at the top + list of detected
 *     lines below, plus a Retake button. Photo-on-top means the user always
 *     remembers what they scanned while picking text.
 *
 * Camera + OCR run on-device (offline). Internet is only used later for
 * the book search itself (Open Library API).
 */
@Composable
fun ScanTitleScreen(
    navController: NavController,
    onTextConfirmed: (String) -> Unit
) {
    val context = LocalContext.current

    // ---- Camera permission ----
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    // ---- Capture state ----
    val imageCapture = remember { ImageCapture.Builder().build() }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }     // the photo
    var recognizedLines by remember { mutableStateOf<List<String>>(emptyList()) }
    var isProcessing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showFullPhoto by remember { mutableStateOf(false) }

    // True when we're showing the result (have a photo + lines).
    val inResultMode = capturedBitmap != null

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
                "Scan a Book Title",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp),
                fontFamily = GroveSerif
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!hasCameraPermission) {
            // Permission gate
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Camera permission is needed to scan book titles.",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                        Text("Grant Permission")
                    }
                }
            }
        } else if (!inResultMode) {
            // ----- LIVE PREVIEW MODE -----
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                CameraPreviewOnly(imageCapture = imageCapture)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                "Point at a book title, then tap Capture.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )

            errorMessage?.let {
                Spacer(modifier = Modifier.height(6.dp))
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    errorMessage = null
                    isProcessing = true
                    captureAndRecognize(
                        context = context,
                        imageCapture = imageCapture,
                        onResult = { bitmap, lines ->
                            isProcessing = false
                            if (lines.isEmpty()) {
                                errorMessage = "No text found. Try again with a clearer angle."
                            } else {
                                capturedBitmap = bitmap
                                recognizedLines = lines
                            }
                        },
                        onError = { msg ->
                            isProcessing = false
                            errorMessage = msg
                        }
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isProcessing
            ) {
                Icon(Icons.Filled.CameraAlt, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (isProcessing) "Reading..." else "Capture")
            }
        } else {
            // ----- RESULT MODE -----
            // 1) Captured photo at the TOP. Tap to view full-screen.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { showFullPhoto = true }   // 👈 tap opens fullscreen
            ) {
                capturedBitmap?.let { bmp ->
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Captured photo (tap to enlarge)",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                // Hint chip in the corner so users know it's tappable.
                Text(
                    text = "Tap to enlarge",
                    fontSize = 11.sp,
                    color = androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .background(
                            androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.5f),
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // Fullscreen photo overlay. Tap anywhere to close.
            if (showFullPhoto && capturedBitmap != null) {
                androidx.compose.ui.window.Dialog(
                    onDismissRequest = { showFullPhoto = false },
                    properties = androidx.compose.ui.window.DialogProperties(
                        usePlatformDefaultWidth = false   // let dialog fill the screen
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(androidx.compose.ui.graphics.Color.Black)
                            .clickable { showFullPhoto = false }
                    ) {
                        Image(
                            bitmap = capturedBitmap!!.asImageBitmap(),
                            contentDescription = "Full captured photo",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentScale = ContentScale.Fit   // show whole image, no cropping
                        )
                        // Tiny close hint at the top.
                        Text(
                            text = "Tap anywhere to close",
                            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2) Instruction
            Text(
                "Tap the text you want to use:",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 3) Tappable lines list
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(recognizedLines) { line ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onTextConfirmed(line)
                                navController.popBackStack()
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Text(
                            text = line,
                            modifier = Modifier.padding(16.dp),
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 4) Retake — clears photo + lines, returns to live preview.
            OutlinedButton(
                onClick = {
                    capturedBitmap = null
                    recognizedLines = emptyList()
                    errorMessage = null
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Retake")
            }
        }
    }
}

/**
 * Live camera preview, binding the given ImageCapture so the parent can
 * trigger a single shot. No image analysis here — OCR runs on capture.
 */
@Composable
fun CameraPreviewOnly(imageCapture: ImageCapture) {
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = CameraPreview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val selector = CameraSelector.DEFAULT_BACK_CAMERA
                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner, selector, preview, imageCapture
                    )
                } catch (e: Exception) {
                    android.util.Log.e("GROVE_CAMERA", "Bind failed: ${e.message}", e)
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        }
    )
}

/**
 * Takes ONE photo, converts it into both:
 *   - a Bitmap (for displaying to the user)
 *   - an ML Kit InputImage (for OCR)
 *
 * Returns the bitmap + recognised lines through onResult.
 *
 * Why convert the captured frame into a Bitmap? Because we now want to SHOW
 * the photo on screen — and Compose's Image composable expects a Bitmap.
 */
@androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
private fun captureAndRecognize(
    context: android.content.Context,
    imageCapture: ImageCapture,
    onResult: (Bitmap, List<String>) -> Unit,
    onError: (String) -> Unit
) {
    imageCapture.takePicture(
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageCapturedCallback() {

            override fun onCaptureSuccess(image: ImageProxy) {
                try {
                    // 1) Turn the ImageProxy into a Bitmap (so we can display it).
                    //    ImageCapture uses JPEG by default, so the frame's
                    //    first plane holds JPEG bytes — decode them directly.
                    val buffer: ByteBuffer = image.planes[0].buffer
                    val bytes = ByteArray(buffer.remaining())
                    buffer.get(bytes)
                    var bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)

                    // 2) The camera may store the photo rotated. Apply the
                    //    rotation so the bitmap looks upright to the user.
                    val rotation = image.imageInfo.rotationDegrees
                    if (rotation != 0) {
                        val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
                        bitmap = Bitmap.createBitmap(
                            bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
                        )
                    }

                    // 3) Run OCR on the upright bitmap. rotationDegrees = 0
                    //    because we already rotated it ourselves.
                    val inputImage = InputImage.fromBitmap(bitmap, 0)
                    val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

                    val finalBitmap = bitmap
                    recognizer.process(inputImage)
                        .addOnSuccessListener { visionText ->
                            val lines = visionText.textBlocks
                                .flatMap { it.lines }
                                .map { it.text.trim() }
                                .filter { it.isNotBlank() }
                                .distinct()
                            onResult(finalBitmap, lines)
                        }
                        .addOnFailureListener { e ->
                            onError("OCR failed: ${e.message}")
                        }
                        .addOnCompleteListener {
                            recognizer.close()
                        }
                } catch (e: Exception) {
                    onError("Could not process photo: ${e.message}")
                } finally {
                    image.close()
                }
            }

            override fun onError(exception: ImageCaptureException) {
                onError("Capture failed: ${exception.message}")
            }
        }
    )
}