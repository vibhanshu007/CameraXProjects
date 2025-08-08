package com.vibs.blueprint.cameraxdemo


import android.annotation.SuppressLint
import android.util.Log
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage

/**
 * BarcodeAnalyzer is responsible for analyzing each frame and detecting barcodes using MLKit.
 * It implements the ImageAnalysis.Analyzer interface.
 */
class BarcodeAnalyzer(
    private val onBarcodeScanned: (String) -> Unit // Callback to return scanned barcode text
) : ImageAnalysis.Analyzer {

    // SuppressLint is used here to silence warnings for unchecked image conversion
    @SuppressLint("UnsafeOptInUsageError")
    override fun analyze(imageProxy: ImageProxy) {
        // Get the image from ImageProxy
        val mediaImage = imageProxy.image

        // Check if the image is valid
        if (mediaImage != null) {
            // Convert it into an InputImage for MLKit
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

            // Initialize barcode scanner from MLKit
            val scanner = BarcodeScanning.getClient()

            // Process the image
            scanner.process(image)
                .addOnSuccessListener { barcodes ->
                    // Loop through all detected barcodes
                    for (barcode in barcodes) {
                        // Extract the raw value (text) from each barcode
                        barcode.rawValue?.let { value ->
                            Log.d("BarcodeAnalyzer", "Detected barcode: $value")

                            // Call the callback with the detected value
                            onBarcodeScanned(value)

                            // Break after the first detection (optional: for single scan use-case)
                            break
                        }
                    }
                }
                .addOnFailureListener {
                    // Log failure, if any
                    Log.e("BarcodeAnalyzer", "Barcode scan failed", it)
                }
                .addOnCompleteListener {
                    // Close the image so the next frame can be analyzed
                    imageProxy.close()
                }
        } else {
            // Close the image if mediaImage is null
            imageProxy.close()
        }
    }
}
