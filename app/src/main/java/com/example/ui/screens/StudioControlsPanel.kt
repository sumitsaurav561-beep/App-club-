package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.FilterFrames
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppCustomization
import com.example.model.CuratedStyleTemplate
import com.example.model.IconFrame
import com.example.model.IconPack
import com.example.model.IconShape
import com.example.model.IconSourceType
import com.example.model.StyleCatalog
import com.example.ui.components.RenderedAppIcon
import com.example.ui.components.RenderedTemplateIcon

private enum class StudioControlTab(val label: String, val icon: ImageVector) {
    PACKS("Packs", Icons.Rounded.AutoAwesome),
    SOURCE("Icon", Icons.Rounded.Widgets),
    SHAPE("Shape", Icons.Rounded.CropSquare),
    FRAME("Frame", Icons.Rounded.FilterFrames),
    COLORS("Colors", Icons.Rounded.Palette)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioControlsPanel(
    draft: AppCustomization,
    encodingPhoto: Boolean,
    onUpdateDraft: ((AppCustomization) -> AppCustomization) -> Unit,
    onApplyTemplate: (CuratedStyleTemplate) -> Unit,
    onLaunchPhotoPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = StudioControlTab.entries

    Column(modifier = modifier.fillMaxWidth()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTabIndex,
            edgePadding = 12.dp,
            containerColor = Color.Transparent,
            divider = {}
        ) {
            tabs.forEachIndexed { idx, tab ->
                Tab(
                    selected = selectedTabIndex == idx,
                    onClick = { selectedTabIndex = idx },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(tab.icon, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(tab.label, style = MaterialTheme.typography.labelLarge)
                        }
                    },
                    modifier = Modifier.testTag("studio_tab_${tab.name.lowercase()}")
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        when (tabs[selectedTabIndex]) {
            StudioControlTab.PACKS -> PacksTabContent(
                activePackId = draft.packId,
                onApplyTemplate = onApplyTemplate
            )
            StudioControlTab.SOURCE -> SourceTabContent(
                draft = draft,
                encodingPhoto = encodingPhoto,
                onUpdateDraft = onUpdateDraft,
                onLaunchPhotoPicker = onLaunchPhotoPicker
            )
            StudioControlTab.SHAPE -> ShapeTabContent(
                draft = draft,
                onSelectShape = { shape -> onUpdateDraft { it.copy(shapeId = shape.id) } }
            )
            StudioControlTab.FRAME -> FrameTabContent(
                draft = draft,
                onSelectFrame = { frame -> onUpdateDraft { it.copy(frameId = frame.id) } }
            )
            StudioControlTab.COLORS -> ColorsTabContent(
                draft = draft,
                onUpdateDraft = onUpdateDraft
            )
        }
    }
}

@Composable
private fun PacksTabContent(
    activePackId: String,
    onApplyTemplate: (CuratedStyleTemplate) -> Unit
) {
    var packFilter by remember { mutableStateOf(IconPack.fromId(activePackId).takeIf { it != IconPack.CUSTOM } ?: IconPack.NEON) }
    val templates = remember(packFilter) {
        StyleCatalog.templates.filter { it.pack == packFilter }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(StyleCatalog.stylePacks) { pack ->
                FilterChip(
                    selected = packFilter == pack,
                    onClick = { packFilter = pack },
                    label = { Text(pack.displayName) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(templates, key = { it.id }) { tpl ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .width(96.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onApplyTemplate(tpl) }
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        RenderedTemplateIcon(template = tpl, size = 58.dp)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = tpl.title,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SourceTabContent(
    draft: AppCustomization,
    encodingPhoto: Boolean,
    onUpdateDraft: ((AppCustomization) -> AppCustomization) -> Unit,
    onLaunchPhotoPicker: () -> Unit
) {
    val activeSource = IconSourceType.fromId(draft.sourceType)
    var selectedGlyphCategory by remember { mutableStateOf("Popular") }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconSourceType.entries.forEach { src ->
                FilterChip(
                    selected = activeSource == src,
                    onClick = {
                        if (src == IconSourceType.PHOTO && draft.photoBase64.isNullOrBlank()) {
                            onLaunchPhotoPicker()
                        } else {
                            onUpdateDraft {
                                it.copy(
                                    sourceType = src.id,
                                    foregroundTint = if (src == IconSourceType.ORIGINAL) 0x00000000L
                                    else if (it.foregroundTint == 0L) 0xFFFFFFFFL else it.foregroundTint
                                )
                            }
                        }
                    },
                    label = { Text(src.displayName) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondary,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    modifier = Modifier.testTag("source_chip_${src.id}")
                )
            }
        }

        when (activeSource) {
            IconSourceType.ORIGINAL -> {
                Text(
                    text = "Uses this app's real icon inside your custom shape, gradient backdrop, and frame. Tip: pick a tint in the Colors tab to make a monochrome neon or gold icon!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconSourceType.GLYPH -> {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(StyleCatalog.glyphCategories) { cat ->
                        FilterChip(
                            selected = selectedGlyphCategory == cat,
                            onClick = { selectedGlyphCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                val categoryGlyphs = remember(selectedGlyphCategory) {
                    StyleCatalog.glyphs.filter { it.category == selectedGlyphCategory }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    categoryGlyphs.forEach { glyph ->
                        val isSelected = draft.glyphId == glyph.id
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    onUpdateDraft {
                                        it.copy(
                                            sourceType = IconSourceType.GLYPH.id,
                                            glyphId = glyph.id,
                                            foregroundTint = if (it.foregroundTint == 0L) 0xFFFFFFFFL else it.foregroundTint
                                        )
                                    }
                                }
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(4.dp)
                            ) {
                                RenderedAppIcon(
                                    customization = draft.copy(
                                        sourceType = IconSourceType.GLYPH.id,
                                        glyphId = glyph.id,
                                        foregroundTint = if (draft.foregroundTint == 0L) 0xFFFFFFFFL else draft.foregroundTint
                                    ),
                                    originalIcon = null,
                                    contentDescription = glyph.label,
                                    size = 40.dp,
                                    renderPx = 96
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = glyph.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
            IconSourceType.MONOGRAM -> {
                OutlinedTextField(
                    value = draft.monogramText,
                    onValueChange = { text ->
                        onUpdateDraft {
                            it.copy(
                                sourceType = IconSourceType.MONOGRAM.id,
                                monogramText = text.take(3).uppercase()
                            )
                        }
                    },
                    label = { Text("Monogram letters (1-3 chars)") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            IconSourceType.PHOTO -> {
                FilledTonalButton(
                    onClick = onLaunchPhotoPicker,
                    enabled = !encodingPhoto,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("pick_gallery_photo_button")
                ) {
                    if (encodingPhoto) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Optimizing photo…")
                    } else {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (draft.photoBase64.isNullOrBlank()) "Pick Personal Photo from Gallery"
                            else "Choose a Different Gallery Photo"
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShapeTabContent(
    draft: AppCustomization,
    onSelectShape: (IconShape) -> Unit
) {
    val activeShape = IconShape.fromId(draft.shapeId)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        IconShape.entries.forEach { shape ->
            val selected = activeShape == shape
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .width(92.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable { onSelectShape(shape) }
                    .testTag("shape_${shape.id}")
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    RenderedAppIcon(
                        customization = draft.copy(shapeId = shape.id),
                        originalIcon = null,
                        contentDescription = shape.displayName,
                        size = 46.dp,
                        renderPx = 112
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = shape.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FrameTabContent(
    draft: AppCustomization,
    onSelectFrame: (IconFrame) -> Unit
) {
    val activeFrame = IconFrame.fromId(draft.frameId)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        IconFrame.entries.forEach { frame ->
            val selected = activeFrame == frame
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .width(96.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable { onSelectFrame(frame) }
                    .testTag("frame_${frame.id}")
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    RenderedAppIcon(
                        customization = draft.copy(frameId = frame.id),
                        originalIcon = null,
                        contentDescription = frame.displayName,
                        size = 46.dp,
                        renderPx = 112
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = frame.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorsTabContent(
    draft: AppCustomization,
    onUpdateDraft: ((AppCustomization) -> AppCustomization) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "Background Gradient",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(StyleCatalog.gradientSwatches) { swatch ->
                val isSelected = draft.bgStartColor == swatch.startColor && draft.bgEndColor == swatch.endColor
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(swatch.startColor), Color(swatch.endColor))
                            )
                        )
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else Color.White.copy(alpha = 0.6f),
                            shape = CircleShape
                        )
                        .clickable {
                            onUpdateDraft {
                                it.copy(
                                    bgStartColor = swatch.startColor,
                                    bgEndColor = swatch.endColor
                                )
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = swatch.name,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        Text(
            text = "Foreground Icon Tint",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(StyleCatalog.tintSwatches) { (label, argb) ->
                val isSelected = draft.foregroundTint == argb
                val swatchColor = if (argb == 0L) MaterialTheme.colorScheme.surfaceVariant else Color(argb)
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.outline,
                            shape = CircleShape
                        )
                        .clickable {
                            onUpdateDraft { it.copy(foregroundTint = argb) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (argb == 0L) {
                        Text(
                            text = "OFF",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else if (isSelected) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = label,
                            tint = if (argb == 0xFFFFFFFFL || argb == 0xFFFFF5E1L) Color.Black else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Icon Scale",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${(draft.iconScale * 100).toInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = draft.iconScale.toFloat(),
            onValueChange = { v -> onUpdateDraft { it.copy(iconScale = v.toDouble()) } },
            valueRange = 0.45f..1.15f
        )
    }
}
