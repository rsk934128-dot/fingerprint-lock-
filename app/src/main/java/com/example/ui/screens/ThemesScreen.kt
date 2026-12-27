package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ClockStyle
import com.example.model.LockSettings
import com.example.model.ScannerShape
import com.example.model.ScannerStyle
import com.example.model.WallpaperOption
import com.example.ui.components.FingerprintScannerCanvas
import com.example.ui.components.LockClockDisplay
import com.example.ui.components.ParticleFieldCanvas
import com.example.ui.components.ScannerVisualState
import com.example.ui.components.WallpaperBackdrop
import com.example.ui.theme.ObsidianContainer
import com.example.ui.theme.ObsidianContainerHigh
import com.example.ui.theme.ObsidianVoid
import com.example.util.UiStrings
import com.example.util.rememberBatteryInfo

@Composable
fun ThemesScreen(
    settings: LockSettings,
    strings: UiStrings,
    onSelectScannerStyle: (ScannerStyle) -> Unit,
    onSelectScannerShape: (ScannerShape) -> Unit,
    onSelectClockStyle: (ClockStyle) -> Unit,
    onChangeCustomMessage: (String) -> Unit,
    onToggleAodDim: (Boolean) -> Unit,
    onToggleParticles: (Boolean) -> Unit,
    onToggleOpticalBoost: (Boolean) -> Unit,
    onToggleLockNotifications: (Boolean) -> Unit,
    onToggleLockShortcuts: (Boolean) -> Unit,
    onSelectWallpaper: (WallpaperOption, String?) -> Unit,
    onUpdateScannerSize: (Float) -> Unit,
    onUpdateScannerBottomOffset: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val battery = rememberBatteryInfo().value
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onSelectWallpaper(WallpaperOption.CUSTOM, uri.toString())
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 640.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Text(
                text = strings.themesTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Section 1: Scanner Animations
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Palette, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.scannerStyleSection, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                }
                Text(strings.scannerStyleSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                val styles = ScannerStyle.entries
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ScannerStyleCard(styles[0], settings.scannerShape, settings.scannerStyle == styles[0], strings, { onSelectScannerStyle(styles[0]) }, Modifier.weight(1f))
                        ScannerStyleCard(styles[1], settings.scannerShape, settings.scannerStyle == styles[1], strings, { onSelectScannerStyle(styles[1]) }, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ScannerStyleCard(styles[2], settings.scannerShape, settings.scannerStyle == styles[2], strings, { onSelectScannerStyle(styles[2]) }, Modifier.weight(1f))
                        ScannerStyleCard(styles[3], settings.scannerShape, settings.scannerStyle == styles[3], strings, { onSelectScannerStyle(styles[3]) }, Modifier.weight(1f))
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(strings.upgrades.scannerShapeSection, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ScannerShape.entries) { shape ->
                        val selected = settings.scannerShape == shape
                        androidx.compose.material3.FilterChip(
                            selected = selected,
                            onClick = { onSelectScannerShape(shape) },
                            label = { Text(strings.upgrades.scannerShapeName(shape)) },
                            colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("scanner_shape_${shape.id}")
                        )
                    }
                }
            }
        }

        // Section 2: Clock Styles + Custom Message + AOD/Particles
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = ObsidianContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Schedule, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.clockStyleSection, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val now = System.currentTimeMillis()
                        ClockStyle.entries.forEach { cs ->
                            val selected = settings.clockStyle == cs
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else ObsidianContainerHigh,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                    .clickable { onSelectClockStyle(cs) }
                                    .testTag("clock_style_${cs.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(modifier = Modifier.height(52.dp), contentAlignment = Alignment.Center) {
                                        LockClockDisplay(
                                            clockStyle = cs,
                                            timeMillis = now,
                                            strings = strings,
                                            dimmed = false,
                                            scale = 0.35f
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = strings.clockStyleName(cs),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.EditNote, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.customMessageSection, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                    OutlinedTextField(
                        value = settings.customLockMessage,
                        onValueChange = onChangeCustomMessage,
                        placeholder = { Text(strings.customMessageHint) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_lock_message_input")
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                    // AOD Dim Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleAodDim(!settings.aodDimMode) }
                            .testTag("themes_aod_switch"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.DarkMode, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.aodDimTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(strings.aodDimSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = settings.aodDimMode,
                            onCheckedChange = onToggleAodDim,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianVoid,
                                checkedTrackColor = MaterialTheme.colorScheme.primary,
                                uncheckedTrackColor = ObsidianContainerHigh
                            )
                        )
                    }

                    // Particles & Charging Ring Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleParticles(!settings.particlesEnabled) }
                            .testTag("themes_particles_switch"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.particlesTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(strings.particlesSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = settings.particlesEnabled,
                            onCheckedChange = onToggleParticles,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianVoid,
                                checkedTrackColor = MaterialTheme.colorScheme.primary,
                                uncheckedTrackColor = ObsidianContainerHigh
                            )
                        )
                    }

                    // Optical Light Boost Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleOpticalBoost(!settings.opticalBoostEnabled) }
                            .testTag("themes_optical_boost_switch"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.opticalBoostTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(strings.opticalBoostSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = settings.opticalBoostEnabled,
                            onCheckedChange = onToggleOpticalBoost,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianVoid,
                                checkedTrackColor = MaterialTheme.colorScheme.primary,
                                uncheckedTrackColor = ObsidianContainerHigh
                            )
                        )
                    }

                    // Lock Notification Card Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleLockNotifications(!settings.showLockNotifications) }
                            .testTag("themes_lock_notif_switch"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.EditNote, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.lockNotifToggleTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(strings.lockNotifToggleSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = settings.showLockNotifications,
                            onCheckedChange = onToggleLockNotifications,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianVoid,
                                checkedTrackColor = MaterialTheme.colorScheme.primary,
                                uncheckedTrackColor = ObsidianContainerHigh
                            )
                        )
                    }

                    // Torch & Camera Shortcuts Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleLockShortcuts(!settings.showLockShortcuts) }
                            .testTag("themes_lock_shortcuts_switch"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Tune, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.lockShortcutsToggleTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(strings.lockShortcutsToggleSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = settings.showLockShortcuts,
                            onCheckedChange = onToggleLockShortcuts,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianVoid,
                                checkedTrackColor = MaterialTheme.colorScheme.primary,
                                uncheckedTrackColor = ObsidianContainerHigh
                            )
                        )
                    }
                }
            }
        }

        // Section 3: Wallpapers + Photo Picker
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Wallpaper, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.wallpaperSection, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                }
                Text(strings.wallpaperSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                val bundledWallpapers = listOf(
                    WallpaperOption.AURORA,
                    WallpaperOption.CYBER,
                    WallpaperOption.NEBULA,
                    WallpaperOption.EMERALD
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(bundledWallpapers) { wp ->
                        WallpaperCard(wp, null, strings.wallpaperName(wp), settings.wallpaperOption == wp) {
                            onSelectWallpaper(wp, null)
                        }
                    }

                    if (!settings.customWallpaperUri.isNullOrBlank()) {
                        item {
                            WallpaperCard(
                                WallpaperOption.CUSTOM,
                                settings.customWallpaperUri,
                                strings.wallpaperName(WallpaperOption.CUSTOM),
                                settings.wallpaperOption == WallpaperOption.CUSTOM
                            ) {
                                onSelectWallpaper(WallpaperOption.CUSTOM, settings.customWallpaperUri)
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = ObsidianContainer,
                            modifier = Modifier
                                .width(106.dp)
                                .aspectRatio(9f / 16f)
                                .clip(RoundedCornerShape(22.dp))
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("pick_gallery_wallpaper_button")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AddPhotoAlternate,
                                        contentDescription = strings.customPhoto,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = strings.customPhoto,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 4: Size & Position Studio
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = ObsidianContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Tune, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.positionSection, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(22.dp))
                    ) {
                        WallpaperBackdrop(
                            option = settings.wallpaperOption,
                            customUri = settings.customWallpaperUri,
                            overlayTopAlpha = if (settings.aodDimMode) 0.72f else 0.25f,
                            overlayBottomAlpha = if (settings.aodDimMode) 0.94f else 0.72f,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (settings.particlesEnabled) {
                            ParticleFieldCanvas(
                                primaryColor = MaterialTheme.colorScheme.primary,
                                secondaryColor = MaterialTheme.colorScheme.secondary,
                                isCharging = battery.isCharging,
                                dimmed = settings.aodDimMode
                            )
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            LockClockDisplay(
                                clockStyle = settings.clockStyle,
                                timeMillis = System.currentTimeMillis(),
                                strings = strings,
                                dimmed = settings.aodDimMode,
                                scale = 0.45f
                            )
                            if (settings.customLockMessage.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = settings.customLockMessage,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        val scaledOffset = ((settings.scannerBottomOffsetDp - 28f) / 132f * 60f + 10f).dp
                        val scaledSize = (settings.scannerSizeDp * 0.76f).dp
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = scaledOffset)
                        ) {
                            FingerprintScannerCanvas(
                                style = settings.scannerStyle,
                                visualState = ScannerVisualState.IDLE,
                                progress = 0.6f,
                                shape = settings.scannerShape,
                                isCharging = true,
                                batteryPercent = battery.percentage,
                                dimmed = settings.aodDimMode,
                                size = scaledSize
                            )
                        }
                    }

                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(strings.scannerSizeLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text("${strings.formatDigits(settings.scannerSizeDp.toInt().toString())} dp", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = settings.scannerSizeDp,
                            onValueChange = onUpdateScannerSize,
                            valueRange = 76f..128f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = ObsidianContainerHigh
                            ),
                            modifier = Modifier.testTag("scanner_size_slider")
                        )
                    }

                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(strings.scannerPositionLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text("${strings.formatDigits(settings.scannerBottomOffsetDp.toInt().toString())} dp", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = settings.scannerBottomOffsetDp,
                            onValueChange = onUpdateScannerBottomOffset,
                            valueRange = 28f..160f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = ObsidianContainerHigh
                            ),
                            modifier = Modifier.testTag("scanner_position_slider")
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ScannerStyleCard(
    style: ScannerStyle,
    shape: ScannerShape,
    selected: Boolean,
    strings: UiStrings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = style.palette()
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = ObsidianContainer,
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) palette.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(onClick = onClick)
            .testTag("style_card_${style.id}")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(palette.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Check, null, tint = palette.onPrimary, modifier = Modifier.size(15.dp))
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FingerprintScannerCanvas(
                    style = style,
                    visualState = ScannerVisualState.IDLE,
                    progress = 0.68f,
                    shape = shape,
                    size = 86.dp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(strings.scannerName(style), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(strings.scannerDesc(style), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun WallpaperCard(
    option: WallpaperOption,
    customUri: String?,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(106.dp)
            .aspectRatio(9f / 16f)
            .clip(RoundedCornerShape(22.dp))
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(onClick = onClick)
            .testTag("wallpaper_card_${option.id}")
    ) {
        WallpaperBackdrop(option, customUri, overlayTopAlpha = 0.12f, overlayBottomAlpha = 0.75f, modifier = Modifier.fillMaxSize())
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Check, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(14.dp))
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))))
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
