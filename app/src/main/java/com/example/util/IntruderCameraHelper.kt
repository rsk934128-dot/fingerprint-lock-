package com.example.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.io.File
import java.util.UUID

object IntruderCameraHelper {

    fun hasCameraPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun captureSilentFrontPhoto(
        context: Context,
        lifecycleOwner: LifecycleOwner,
        outputDir: File,
        onSaved: (File) -> Unit,
        onError: () -> Unit = {}
    ) {
        if (!hasCameraPermission(context)) {
            onError()
            return
        }
        runCatching {
            val providerFuture = ProcessCameraProvider.getInstance(context)
            providerFuture.addListener({
                runCatching {
                    val provider = providerFuture.get()
                    val imageCapture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build()

                    val selector = if (provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    } else {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    }

                    provider.unbindAll()
                    provider.bindToLifecycle(lifecycleOwner, selector, imageCapture)

                    outputDir.mkdirs()
                    val outFile = File(outputDir, "intruder_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg")
                    val options = ImageCapture.OutputFileOptions.Builder(outFile).build()
                    imageCapture.takePicture(
                        options,
                        ContextCompat.getMainExecutor(context),
                        object : ImageCapture.OnImageSavedCallback {
                            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                runCatching { provider.unbindAll() }
                                onSaved(outFile)
                            }

                            override fun onError(exception: ImageCaptureException) {
                                runCatching { provider.unbindAll() }
                                onError()
                            }
                        }
                    )
                }.onFailure { onError() }
            }, ContextCompat.getMainExecutor(context))
        }.onFailure { onError() }
    }
}
