package com.hydrocut.editor.model

import android.net.Uri

data class TimelineClip(
    val id: Long,
    val source: Uri,
    val displayName: String,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long? = null,
    val speed: Float = 1f,
    val rotationDegrees: Float = 0f,
    val volume: Float = 1f
)

data class ColorGrade(
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f
)

data class TextLayer(
    val id: Long,
    val text: String,
    val startMs: Long = 0L,
    val endMs: Long? = null
)

data class ExportProfile(
    val label: String,
    val width: Int,
    val height: Int,
    val videoBitrate: Int
) {
    companion object {
        val HD = ExportProfile("720p", 1280, 720, 8_000_000)
        val FULL_HD = ExportProfile("1080p", 1920, 1080, 16_000_000)
        val UHD = ExportProfile("4K", 3840, 2160, 35_000_000)
    }
}

data class EditProject(
    val clips: List<TimelineClip> = emptyList(),
    val textLayers: List<TextLayer> = emptyList(),
    val colorGrade: ColorGrade = ColorGrade(),
    val aspectRatio: String = "Original",
    val exportProfile: ExportProfile = ExportProfile.FULL_HD
)
