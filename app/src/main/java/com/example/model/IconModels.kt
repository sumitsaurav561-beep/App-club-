package com.example.model

import android.graphics.Bitmap
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class IconPack(val id: String, val displayName: String, val subtitle: String) {
    NEON("neon", "Neon Pulse", "Luminous cyber glow & electric gradients"),
    GLASS("glass", "Crystal Glass", "Frosted translucent sheen & pastel prisms"),
    MINIMAL("minimal", "Pure Minimal", "Crisp matte studio tones & clean balance"),
    GOLD("gold", "Royal Gold", "Brushed luxury gold & velvet metallic trim"),
    RETRO("retro", "Retro Arcade", "Synthwave sunset & classic 8-bit energy"),
    CUSTOM("custom", "Custom Studio", "Handcrafted bespoke look");

    companion object {
        fun fromId(raw: String?): IconPack =
            entries.firstOrNull { it.id == raw } ?: NEON
    }
}

enum class IconSourceType(val id: String, val displayName: String) {
    ORIGINAL("original", "App Icon"),
    GLYPH("glyph", "Stylish Glyph"),
    MONOGRAM("monogram", "Monogram"),
    PHOTO("photo", "Gallery Photo");

    companion object {
        fun fromId(raw: String?): IconSourceType =
            entries.firstOrNull { it.id == raw } ?: ORIGINAL
    }
}

enum class IconShape(val id: String, val displayName: String) {
    SQUIRCLE("squircle", "Squircle"),
    CIRCLE("circle", "Circle"),
    ROUNDED("rounded", "Rounded"),
    HEXAGON("hexagon", "Hexagon"),
    TEARDROP("teardrop", "Teardrop"),
    DIAMOND("diamond", "Diamond"),
    SHIELD("shield", "Shield");

    companion object {
        fun fromId(raw: String?): IconShape =
            entries.firstOrNull { it.id == raw } ?: SQUIRCLE
    }
}

enum class IconFrame(val id: String, val displayName: String) {
    NONE("none", "Clean"),
    NEON_GLOW("neon_glow", "Neon Glow"),
    DOUBLE_RING("double_ring", "Double Ring"),
    GOLD_TRIM("gold_trim", "Gold Trim"),
    GLASS_BEVEL("glass_bevel", "Glass Bevel"),
    RETRO_PIXEL("retro_pixel", "Retro Frame"),
    DASHED("dashed", "Dashed");

    companion object {
        fun fromId(raw: String?): IconFrame =
            entries.firstOrNull { it.id == raw } ?: NONE
    }
}

@Keep
@IgnoreExtraProperties
data class AppCustomization(
    @DocumentId val id: String = "",
    val userId: String = "",
    val packageName: String = "",
    val customLabel: String = "",
    val packId: String = IconPack.NEON.id,
    val sourceType: String = IconSourceType.ORIGINAL.id,
    val glyphId: String = "",
    val monogramText: String = "",
    val photoBase64: String? = null,
    val shapeId: String = IconShape.SQUIRCLE.id,
    val frameId: String = IconFrame.NONE.id,
    val bgStartColor: Long = 0xFF6C3BFFL,
    val bgEndColor: Long = 0xFFFF3E8AL,
    val foregroundTint: Long = 0xFFFFFFFFL,
    val iconScale: Double = 0.78,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(ownerUid: String): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "userId" to ownerUid,
            "packageName" to packageName.trim().take(150),
            "customLabel" to customLabel.trim().take(40).ifBlank { "App" },
            "packId" to IconPack.fromId(packId).id,
            "sourceType" to IconSourceType.fromId(sourceType).id,
            "glyphId" to glyphId.trim().take(64),
            "monogramText" to monogramText.trim().take(4),
            "photoBase64" to photoBase64?.takeIf { it.isNotBlank() && it.length <= 60000 },
            "shapeId" to IconShape.fromId(shapeId).id,
            "frameId" to IconFrame.fromId(frameId).id,
            "bgStartColor" to bgStartColor,
            "bgEndColor" to bgEndColor,
            "foregroundTint" to foregroundTint,
            "iconScale" to iconScale.coerceIn(0.4, 1.2),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    fun toUpdateMap(): Map<String, Any> {
        val map = mutableMapOf<String, Any>(
            "customLabel" to customLabel.trim().take(40).ifBlank { "App" },
            "packId" to IconPack.fromId(packId).id,
            "sourceType" to IconSourceType.fromId(sourceType).id,
            "glyphId" to glyphId.trim().take(64),
            "monogramText" to monogramText.trim().take(4),
            "shapeId" to IconShape.fromId(shapeId).id,
            "frameId" to IconFrame.fromId(frameId).id,
            "bgStartColor" to bgStartColor,
            "bgEndColor" to bgEndColor,
            "foregroundTint" to foregroundTint,
            "iconScale" to iconScale.coerceIn(0.4, 1.2),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        val validPhoto = photoBase64?.takeIf { it.isNotBlank() && it.length <= 60000 }
        if (validPhoto != null) {
            map["photoBase64"] = validPhoto
        } else {
            map["photoBase64"] = FieldValue.delete()
        }
        return map
    }
}

@Keep
@IgnoreExtraProperties
data class StudioPreset(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val packId: String = IconPack.CUSTOM.id,
    val shapeId: String = IconShape.SQUIRCLE.id,
    val frameId: String = IconFrame.NONE.id,
    val bgStartColor: Long = 0xFF6C3BFFL,
    val bgEndColor: Long = 0xFFFF3E8AL,
    val foregroundTint: Long = 0xFFFFFFFFL,
    val iconScale: Double = 0.78,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(ownerUid: String): Map<String, Any> = mapOf(
        "userId" to ownerUid,
        "name" to name.trim().take(40).ifBlank { "My Style" },
        "packId" to IconPack.fromId(packId).id,
        "shapeId" to IconShape.fromId(shapeId).id,
        "frameId" to IconFrame.fromId(frameId).id,
        "bgStartColor" to bgStartColor,
        "bgEndColor" to bgEndColor,
        "foregroundTint" to foregroundTint,
        "iconScale" to iconScale.coerceIn(0.4, 1.2),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

data class InstalledApp(
    val packageName: String,
    val originalLabel: String,
    val originalIcon: Bitmap?,
    val customization: AppCustomization? = null
) {
    val displayLabel: String
        get() = customization?.customLabel?.takeIf { it.isNotBlank() } ?: originalLabel

    val hasCustomization: Boolean
        get() = customization != null
}

data class CuratedStyleTemplate(
    val id: String,
    val title: String,
    val pack: IconPack,
    val shape: IconShape,
    val frame: IconFrame,
    val bgStartColor: Long,
    val bgEndColor: Long,
    val foregroundTint: Long,
    val sampleGlyphId: String,
    val iconScale: Double = 0.78
)

data class GlyphOption(
    val id: String,
    val label: String,
    val category: String
)

data class StudioGradientSwatch(
    val name: String,
    val startColor: Long,
    val endColor: Long,
    val recommendedTint: Long
)

fun sanitizePackageDocId(packageName: String): String {
    val sanitized = packageName
        .replace('.', '_')
        .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        .trim('_')
        .take(128)
    return sanitized.ifBlank { "app_unknown" }
}
