package com.hydrocut.editor.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private data class ClipItem(val id: Long, val uri: Uri, val name: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HydroCutApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var clips by remember { mutableStateOf(listOf<ClipItem>()) }
    var selectedId by remember { mutableStateOf<Long?>(null) }
    var tool by remember { mutableStateOf("Trim") }
    var speed by remember { mutableFloatStateOf(1f) }
    var rotation by remember { mutableFloatStateOf(0f) }
    var brightness by remember { mutableFloatStateOf(0f) }
    var contrast by remember { mutableFloatStateOf(1f) }
    var saturation by remember { mutableFloatStateOf(1f) }
    var ratio by remember { mutableStateOf("Original") }
    var quality by remember { mutableStateOf("1080p") }
    var caption by remember { mutableStateOf("") }
    var showCaption by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let {
            runCatching { context.contentResolver.takePersistableUriPermission(it, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            val clip = ClipItem(System.nanoTime(), it, it.lastPathSegment ?: "Video")
            clips = clips + clip
            selectedId = clip.id
        }
    }
    val selected = clips.firstOrNull { it.id == selectedId }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFF63E6BE), secondary = Color(0xFF91A8FF),
        background = Color(0xFF090D12), surface = Color(0xFF121922),
        surfaceVariant = Color(0xFF202B36)
    )) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Column {
                        Text("HydroCut", style = MaterialTheme.typography.titleLarge)
                        Text("VIDEO STUDIO", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    } },
                    actions = { TextButton(onClick = { tool = "Export" }) { Text("Export") } }
                )
            },
            bottomBar = {
                NavigationBar {
                    listOf("Edit", "Audio", "Text", "Adjust").forEach { tab ->
                        NavigationBarItem(
                            selected = tool == tab || (tab == "Edit" && tool in listOf("Trim", "Split", "Crop", "Rotate", "Speed", "Filters")),
                            onClick = { tool = tab; if (tab == "Text") showCaption = true },
                            icon = { Icon(when(tab) {
                                "Audio" -> Icons.Default.MusicNote
                                "Text" -> Icons.Default.TextFields
                                "Adjust" -> Icons.Default.Tune
                                else -> Icons.Default.Movie
                            }, contentDescription = tab) },
                            label = { Text(tab) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(padding).padding(horizontal = 16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("YOUR PROJECT", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    Text(clips.size.toString() + " clips", style = MaterialTheme.typography.labelMedium)
                }
                Spacer(Modifier.height(10.dp))
                Box(Modifier.fillMaxWidth().weight(1f).background(Color(0xFF05080C), RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                    if (selected == null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.PlayCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(54.dp))
                            Text("Your story starts here")
                            Text("Import a video to begin editing", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = { picker.launch(arrayOf("video/*")) }) { Icon(Icons.Default.Add, null); Text(" Import video") }
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.VideoFile, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
                            Text(selected.name, maxLines = 1)
                            Text("Media selected · playback preview is next milestone", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("TIMELINE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    Row {
                        IconButton(onClick = { clips = clips.filterNot { it.id == selectedId }; selectedId = clips.lastOrNull()?.id }, enabled = selected != null) { Icon(Icons.Default.DeleteOutline, "Remove clip") }
                        IconButton(onClick = { picker.launch(arrayOf("video/*")) }) { Icon(Icons.Default.Add, "Add clip") }
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 8.dp)) {
                    items(clips, key = { it.id }) { clip ->
                        Surface(onClick = { selectedId = clip.id }, color = if (clip.id == selectedId) MaterialTheme.colorScheme.primary.copy(alpha = .18f) else MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp)) {
                            Column(Modifier.width(118.dp).padding(10.dp)) {
                                Icon(Icons.Default.Movie, null, tint = MaterialTheme.colorScheme.primary)
                                Text(clip.name, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                                Text("Video clip", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            }
                        }
                    }
                }
                Text("EDIT TOOLS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Trim", "Split", "Crop", "Rotate", "Speed", "Filters", "Text", "Audio").forEach { item ->
                        FilterChip(selected = tool == item, onClick = { tool = item; if (item == "Text") showCaption = true }, label = { Text(item) })
                    }
                }
                when (tool) {
                    "Speed" -> { Text("Speed: " + "%.2f".format(speed) + "x"); Slider(speed, { speed = it }, valueRange = .25f..3f) }
                    "Rotate" -> { Text("Rotation: " + rotation.toInt() + "°"); Slider(rotation, { rotation = it }, valueRange = 0f..270f, steps = 2) }
                    "Crop" -> Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("Original", "16:9", "9:16", "1:1", "4:5").forEach { v -> FilterChip(selected = ratio == v, onClick = { ratio = v }, label = { Text(v) }) }
                    }
                    "Filters", "Adjust" -> {
                        Text("Brightness"); Slider(brightness, { brightness = it }, valueRange = -100f..100f)
                        Text("Contrast"); Slider(contrast, { contrast = it }, valueRange = 0f..2f)
                        Text("Saturation"); Slider(saturation, { saturation = it }, valueRange = 0f..2f)
                    }
                    "Trim" -> Text("Trim range handles will be connected to clip duration metadata.")
                    "Split" -> Text("Split-at-playhead will be implemented with the timeline engine.")
                    "Audio" -> Text("Music import, clip volume and audio fade controls are planned.")
                    "Text" -> Text("Add titles and captions to the project.")
                    "Export" -> Text("Export quality: " + quality + " · Media3 rendering integration is planned.")
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("EXPORT QUALITY", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        listOf("720p", "1080p", "4K").forEach { v -> FilterChip(selected = quality == v, onClick = { quality = v }, label = { Text(v) }) }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
        if (showCaption) {
            AlertDialog(
                onDismissRequest = { showCaption = false },
                title = { Text("Add text overlay") },
                text = { OutlinedTextField(caption, { caption = it }, label = { Text("Title or caption") }) },
                confirmButton = { TextButton(onClick = { showCaption = false }) { Text("Add") } },
                dismissButton = { TextButton(onClick = { showCaption = false }) { Text("Cancel") } }
            )
        }
    }
}
