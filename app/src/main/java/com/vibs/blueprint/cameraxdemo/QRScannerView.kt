package com.vibs.blueprint.cameraxdemo

import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.vibs.blueprint.cameraxdemo.Helper.startCameraWithAnalyzer

@Composable
fun QRScannerView() {
    // Get the application context
    val context = LocalContext.current

    // Get the current lifecycle owner to bind CameraX
    val lifecycleOwner = LocalLifecycleOwner.current

    // State to store the scanned barcode/QR result
    var scannedValue by remember { mutableStateOf<String?>(null) }

    // Create the PreviewView used by CameraX to show the camera output
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    // This will trigger once when the Composable is first launched
    LaunchedEffect(Unit) {
        // Start the camera with MLKit analyzer
        startCameraWithAnalyzer(
            context = context,
            lifecycleOwner = lifecycleOwner,
            previewView = previewView,
            onBarcodeScanned = { barcode ->
                scannedValue = barcode
            }
        )
    }

    // Compose UI Layout
    Box(modifier = Modifier.fillMaxSize()) {

        // Render the native Android PreviewView inside Compose
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        // Display the scanned value over the camera preview
        scannedValue?.let { value ->
            Text(
                text = "Scanned: $value",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                    .padding(12.dp),
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}