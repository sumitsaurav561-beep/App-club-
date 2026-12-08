package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.engine.IconBitmapRenderer
import com.example.model.AppCustomization
import com.example.model.CuratedStyleTemplate
import com.example.model.IconSourceType
import com.example.model.StudioPreset

@Composable
fun RenderedAppIcon(
    customization: AppCustomization?,
    originalIcon: Bitmap?,
    contentDescription: String,
    size: Dp = 64.dp,
    renderPx: Int = 192,
    modifier: Modifier = Modifier
) {
    val renderedBitmap = remember(
        customization?.packId,
        customization?.sourceType,
        customization?.glyphId,
        customization?.monogramText,
        customization?.photoBase64,
        customization?.shapeId,
        customization?.frameId,
        customization?.bgStartColor,
        customization?.bgEndColor,
        customization?.foregroundTint,
        customization?.iconScale,
        customization?.customLabel,
        originalIcon,
        renderPx
    ) {
        if (customization != null) {
            IconBitmapRenderer.render(customization, originalIcon, renderPx)
        } else {
            originalIcon
        }
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (renderedBitmap != null) {
            val imageBitmap = remember(renderedBitmap) { renderedBitmap.asImageBitmap() }
            Image(
                bitmap = imageBitmap,
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (customization == null) Modifier.clip(RoundedCornerShape(16.dp))
                        else Modifier
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = contentDescription,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(size * 0.5f)
                )
            }
        }
    }
}

@Composable
fun RenderedTemplateIcon(
    template: CuratedStyleTemplate,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val synthetic = remember(template) {
        AppCustomization(
            customLabel = template.title,
            packId = template.pack.id,
            sourceType = IconSourceType.GLYPH.id,
            glyphId = template.sampleGlyphId,
            shapeId = template.shape.id,
            frameId = template.frame.id,
            bgStartColor = template.bgStartColor,
            bgEndColor = template.bgEndColor,
            foregroundTint = template.foregroundTint,
            iconScale = template.iconScale
        )
    }
    RenderedAppIcon(
        customization = synthetic,
        originalIcon = null,
        contentDescription = template.title,
        size = size,
        renderPx = 160,
        modifier = modifier
    )
}

@Composable
fun RenderedPresetIcon(
    preset: StudioPreset,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val synthetic = remember(preset) {
        AppCustomization(
            customLabel = preset.name,
            packId = preset.packId,
            sourceType = IconSourceType.GLYPH.id,
            glyphId = "spark",
            shapeId = preset.shapeId,
            frameId = preset.frameId,
            bgStartColor = preset.bgStartColor,
            bgEndColor = preset.bgEndColor,
            foregroundTint = if (preset.foregroundTint == 0L) 0xFFFFFFFFL else preset.foregroundTint,
            iconScale = preset.iconScale
        )
    }
    RenderedAppIcon(
        customization = synthetic,
        originalIcon = null,
        contentDescription = preset.name,
        size = size,
        renderPx = 144,
        modifier = modifier
    )
}
