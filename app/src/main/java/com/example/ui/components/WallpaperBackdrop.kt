package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.model.WallpaperOption
import com.example.ui.theme.ObsidianVoid

fun wallpaperDrawableRes(option: WallpaperOption): Int = when (option) {
    WallpaperOption.AURORA -> R.drawable.img_wall_aurora
    WallpaperOption.CYBER -> R.drawable.img_wall_cyber
    WallpaperOption.NEBULA -> R.drawable.img_wall_nebula
    WallpaperOption.EMERALD -> R.drawable.img_wall_emerald
    WallpaperOption.CUSTOM -> R.drawable.img_wall_aurora
}

@Composable
fun WallpaperBackdrop(
    option: WallpaperOption,
    customUri: String?,
    modifier: Modifier = Modifier,
    overlayTopAlpha: Float = 0.25f,
    overlayBottomAlpha: Float = 0.65f
) {
    val fallbackRes = wallpaperDrawableRes(option)
    val model: Any = if (option == WallpaperOption.CUSTOM && !customUri.isNullOrBlank()) {
        runCatching { Uri.parse(customUri) }.getOrDefault(fallbackRes)
    } else {
        fallbackRes
    }
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(fallbackRes)
    } else {
        null
    }

    Box(modifier = modifier.background(ObsidianVoid)) {
        AsyncImage(
            model = model,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to ObsidianVoid.copy(alpha = overlayTopAlpha),
                        0.45f to Color.Transparent,
                        0.72f to ObsidianVoid.copy(alpha = overlayBottomAlpha * 0.65f),
                        1.0f to ObsidianVoid.copy(alpha = overlayBottomAlpha)
                    )
                )
        )
    }
}
