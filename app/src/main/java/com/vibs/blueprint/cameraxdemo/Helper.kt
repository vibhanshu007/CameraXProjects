package com.vibs.blueprint.cameraxdemo

import android.content.Context
import android.util.Log
import android.util.Size
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

object Helper {

    fun takePhoto(
        imageCapture: ImageCapture?,
        outputDirectory: File,
        context: Context
    ) {
        val photoFile = File(
            outputDirectory,
            SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
                .format(System.currentTimeMillis()) + ".jpg"
        )

        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture?.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onError(exc: ImageCaptureException) {
                    Log.e("CameraX", "Photo capture failed: ${exc.message}", exc)
                }

                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    Toast.makeText(
                        context,
                        "Photo Saved: ${photoFile.absolutePath}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    fun getOutputDirectory(context: Context): File {
        val mediaDir = context.externalMediaDirs.firstOrNull()?.let {
            File(it, context.resources.getString(R.string.app_name)).apply { mkdirs() }
        }
        return if (mediaDir != null && mediaDir.exists()) mediaDir else context.filesDir
    }

    fun startCameraWithAnalyzer(
        context: Context,
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        onBarcodeScanned: (String) -> Unit
    ) {
        // Get the camera provider asynchronously
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        // Add a listener to the future to execute when the camera provider is ready
        cameraProviderFuture.addListener({
            // Retrieve the camera provider
            val cameraProvider = cameraProviderFuture.get()

            // Create a Preview use case for the camera
            val preview = Preview.Builder()
                .build()
                .also {
                    // Attach the PreviewView to the Preview use case
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

            // Create an ImageAnalysis use case
            val imageAnalysis = ImageAnalysis.Builder()
                .setTargetResolution(Size(1280, 720)) // Resolution can be adjusted
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST) // Process latest frame only
                .build()
                .also {
                    // Set the analyzer that uses MLKit to detect barcodes
                    it.setAnalyzer(
                        ContextCompat.getMainExecutor(context), // Runs on main thread
                        BarcodeAnalyzer(onBarcodeScanned) // Your custom analyzer
                    )
                }

            // Define which camera to use (back camera)
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                // Unbind all previous use cases before rebinding
                cameraProvider.unbindAll()

                // Bind the use cases to the lifecycle
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    imageAnalysis
                )

            } catch (exc: Exception) {
                // Log or handle any exceptions during binding
                Log.e("CameraX", "Use case binding failed", exc)
            }
        }, ContextCompat.getMainExecutor(context))
    }

}