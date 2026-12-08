package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppCustomization
import com.example.model.CuratedStyleTemplate
import com.example.ui.components.RenderedAppIcon
import com.example.viewmodel.StudioDraftState

private enum class WallpaperPreviewMode(val label: String) {
    VIBRANT("Vibrant"),
    LIGHT("Daylight"),
    DARK("Midnight")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IconStudioScreen(
    state: StudioDraftState,
    onClose: () -> Unit,
    onUpdateDraft: ((AppCustomization) -> AppCustomization) -> Unit,
    onApplyTemplate: (CuratedStyleTemplate) -> Unit,
    onPhotoPicked: (android.net.Uri) -> Unit,
    onSaveAndPin: () -> Unit,
    onSaveDrawerOnly: () -> Unit,
    onSaveAsPreset: (String) -> Unit
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    var previewBackdrop by remember { mutableStateOf(WallpaperPreviewMode.VIBRANT) }
    var showSavePresetDialog by remember { mutableStateOf(false) }
    var presetNameInput by remember { mutableStateOf("") }

    // Zero-permission Android Photo Picker (Google Play compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPhotoPicked(uri)
        }
    }

    val launchPhotoPicker: () -> Unit = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Icon Studio",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = state.targetApp.originalLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("studio_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Apps"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            presetNameInput = "${state.draft.customLabel.take(18)} Style"
                            showSavePresetDialog = true
                        },
                        modifier = Modifier.testTag("studio_save_preset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkAdd,
                            contentDescription = "Save style as reusable preset"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 6.dp,
                shadowElevation = 10.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalButton(
                        onClick = onSaveDrawerOnly,
                        enabled = !state.saving,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("studio_save_drawer_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Drawer")
                    }

                    Button(
                        onClick = onSaveAndPin,
                        enabled = !state.saving,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("studio_save_pin_button")
                    ) {
                        if (state.saving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Save & Pin to Home Screen",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isWide = maxWidth >= 680.dp

            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.45f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        LivePreviewStage(
                            state = state,
                            backdrop = previewBackdrop,
                            onSelectBackdrop = { previewBackdrop = it },
                            onLabelChange = { label ->
                                onUpdateDraft { it.copy(customLabel = label.take(40)) }
                            }
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(0.55f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        StudioControlsPanel(
                            draft = state.draft,
                            encodingPhoto = state.encodingPhoto,
                            onUpdateDraft = onUpdateDraft,
                            onApplyTemplate = onApplyTemplate,
                            onLaunchPhotoPicker = launchPhotoPicker
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    LivePreviewStage(
                        state = state,
                        backdrop = previewBackdrop,
                        onSelectBackdrop = { previewBackdrop = it },
                        onLabelChange = { label ->
                            onUpdateDraft { it.copy(customLabel = label.take(40)) }
                        }
                    )
                    StudioControlsPanel(
                        draft = state.draft,
                        encodingPhoto = state.encodingPhoto,
                        onUpdateDraft = onUpdateDraft,
                        onApplyTemplate = onApplyTemplate,
                        onLaunchPhotoPicker = launchPhotoPicker
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }

    if (showSavePresetDialog) {
        AlertDialog(
            onDismissRequest = { showSavePresetDialog = false },
            title = { Text("Save Style Preset") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Save this shape, frame, and gradient palette to your cloud presets so you can reuse it on any app.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = presetNameInput,
                        onValueChange = { presetNameInput = it.take(40) },
                        label = { Text("Preset name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSavePresetDialog = false
                        onSaveAsPreset(presetNameInput)
                    }
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSavePresetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun LivePreviewStage(
    state: StudioDraftState,
    backdrop: WallpaperPreviewMode,
    onSelectBackdrop: (WallpaperPreviewMode) -> Unit,
    onLabelChange: (String) -> Unit
) {
    val stageBrush = when (backdrop) {
        WallpaperPreviewMode.VIBRANT -> Brush.linearGradient(
            listOf(Color(0xFF6C3BFF), Color(0xFFFF3E8A), Color(0xFFFFB800))
        )
        WallpaperPreviewMode.LIGHT -> Brush.linearGradient(
            listOf(Color(0xFFF3F0FF), Color(0xFFE0F7FA))
        )
        WallpaperPreviewMode.DARK -> Brush.linearGradient(
            listOf(Color(0xFF0E0B1A), Color(0xFF211A3A))
        )
    }
    val labelColor = if (backdrop == WallpaperPreviewMode.LIGHT) Color(0xFF16132B) else Color.White

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(stageBrush)
                    .padding(vertical = 22.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        WallpaperPreviewMode.entries.forEach { mode ->
                            FilterChip(
                                selected = backdrop == mode,
                                onClick = { onSelectBackdrop(mode) },
                                label = {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    RenderedAppIcon(
                        customization = state.draft,
                        originalIcon = state.targetApp.originalIcon,
                        contentDescription = "Live custom icon preview",
                        size = 116.dp,
                        renderPx = 256
                    )
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = if (backdrop == WallpaperPreviewMode.LIGHT) 0.08f else 0.28f)
                    ) {
                        Text(
                            text = state.draft.customLabel.ifBlank { state.targetApp.originalLabel },
                            style = MaterialTheme.typography.titleSmall,
                            color = labelColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = state.draft.customLabel,
            onValueChange = onLabelChange,
            label = { Text("Custom App Label (Home Screen & Drawer)") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("studio_label_input")
        )
    }
}
