package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CommunityCategory
import com.example.data.CommunityPostV2
import com.example.data.CrowdLevel
import com.example.data.GpsTelemetry
import com.example.data.IndianState
import com.example.data.ToolsAndCommunityData
import com.example.platform.ExternalLinksHelper
import com.example.platform.PhotoStorageHelper
import com.example.ui.components.DeveloperFooterCard
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SignalSaffron
import java.util.Locale

@Composable
fun CommunityPostsTab(
    selectedState: IndianState,
    gpsTelemetry: GpsTelemetry,
    savedPosts: List<CommunityPostV2>,
    onAddPost: (String, CommunityCategory, CrowdLevel, String, String?, String) -> Unit,
    onDeletePost: (CommunityPostV2) -> Unit
) {
    val context = LocalContext.current
    var filterCategory by remember { mutableStateOf(CommunityCategory.ALL) }
    var authorInput by remember { mutableStateOf("") }
    var postCategory by remember { mutableStateOf(CommunityCategory.CROWD_JAM) }
    var selectedCrowd by remember { mutableStateOf(CrowdLevel.MODERATE) }
    var messageInput by remember { mutableStateOf("") }
    var pendingPhotoPath by remember { mutableStateOf<String?>(null) }
    var zoomedImagePath by remember { mutableStateOf<String?>(null) }

    val currentGpsLabel = remember(gpsTelemetry, selectedState) {
        val lat = gpsTelemetry.latitude
        val lon = gpsTelemetry.longitude
        if (lat != null && lon != null) {
            "${String.format(Locale.ENGLISH, "%.4f°N", lat)}, ${String.format(Locale.ENGLISH, "%.4f°E", lon)}"
        } else {
            "${selectedState.englishName} (${selectedState.primaryHub})"
        }
    }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bmp = PhotoStorageHelper.loadScaledBitmapFromUri(context, uri)
            if (bmp != null) {
                pendingPhotoPath = PhotoStorageHelper.saveWatermarkedCommunityPhoto(context, bmp, currentGpsLabel)
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        if (bmp != null) {
            pendingPhotoPath = PhotoStorageHelper.saveWatermarkedCommunityPhoto(context, bmp, currentGpsLabel)
        }
    }

    val visiblePosts = remember(savedPosts, filterCategory) {
        val all = savedPosts + ToolsAndCommunityData.defaultCommunityFeed
        all.filter { filterCategory == CommunityCategory.ALL || it.category == filterCategory }
    }

    val composerCategories = listOf(
        CommunityCategory.HOSPITAL_HELP,
        CommunityCategory.CROWD_JAM,
        CommunityCategory.CARPOOL,
        CommunityCategory.LOST_FOUND,
        CommunityCategory.ROUTE_FEEDBACK
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("community_posts_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Post Composer with Camera/Gallery Watermark & Live Crowd Meter
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text(
                        text = "Community Help, Crowd Meter, Carpool & Lost-Found",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Photos auto-stamp Live GPS + Date/Time + \"Dev: Hasnad Sekh\" watermark",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = authorInput,
                        onValueChange = { authorInput = it },
                        label = { Text("Your Name / Station (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(composerCategories) { cat ->
                            FilterChip(
                                selected = postCategory == cat,
                                onClick = { postCategory = cat },
                                label = { Text(cat.label, fontSize = 11.sp) }
                            )
                        }
                    }

                    // Live Crowd Meter Selector when Crowd/Jam or Carpool is picked
                    if (postCategory == CommunityCategory.CROWD_JAM || postCategory == CommunityCategory.CARPOOL) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Live Crowd Meter (ভিড়ের অবস্থা):", style = MaterialTheme.typography.labelMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(CrowdLevel.EMPTY, CrowdLevel.MODERATE, CrowdLevel.HEAVY).forEach { lvl ->
                                    FilterChip(
                                        selected = selectedCrowd == lvl,
                                        onClick = { selectedCrowd = lvl },
                                        label = { Text(lvl.label, fontSize = 11.sp) },
                                        modifier = Modifier.testTag("crowd_${lvl.id}")
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = messageInput,
                        onValueChange = { messageInput = it },
                        label = { Text("Report hospital help, live jam, carpool seat, or lost item...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("community_post_input")
                    )

                    // Watermarked Camera / Gallery Upload Row
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { cameraLauncher.launch(null) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("community_camera_button")
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Camera + GPS", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("community_gallery_button")
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Gallery Photo", fontSize = 11.sp)
                        }
                    }

                    // Preview Pending Watermarked Photo
                    pendingPhotoPath?.let { path ->
                        val bmp = remember(path) { BitmapFactory.decodeFile(path) }
                        if (bmp != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, SignalEmerald)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "Watermarked Preview",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "GPS + Date/Time + Dev: Hasnad Sekh watermark stamped!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SignalEmerald,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = {
                                        PhotoStorageHelper.deletePhotoFile(path)
                                        pendingPhotoPath = null
                                    }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Remove Photo")
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val crowdToSave = if (postCategory == CommunityCategory.CROWD_JAM || postCategory == CommunityCategory.CARPOOL) {
                                selectedCrowd
                            } else CrowdLevel.NONE
                            onAddPost(
                                authorInput,
                                postCategory,
                                crowdToSave,
                                messageInput,
                                pendingPhotoPath,
                                currentGpsLabel
                            )
                            messageInput = ""
                            pendingPhotoPath = null
                        },
                        enabled = messageInput.isNotBlank() || pendingPhotoPath != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_community_post_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = SignalSaffron)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Publish Offline Community Update")
                    }
                }
            }
        }

        // Feed Category Filter Bar
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(CommunityCategory.entries) { cat ->
                    FilterChip(
                        selected = filterCategory == cat,
                        onClick = { filterCategory = cat },
                        label = { Text(cat.label, fontSize = 11.sp) },
                        modifier = Modifier.testTag("feed_filter_${cat.name}")
                    )
                }
            }
        }

        // Feed Cards
        items(visiblePosts, key = { it.id }) { post ->
            CommunityPostCardV2(
                post = post,
                onShareWhatsApp = {
                    val crowdSuffix = if (post.crowdLevel != CrowdLevel.NONE) " | Crowd: ${post.crowdLevel.label}" else ""
                    val msg = "[${post.category.label}$crowdSuffix]\n" +
                        "${post.message}\n" +
                        "Location: ${post.gpsLabel} (${post.timestamp})\n" +
                        "Shared via Indian Travel Tracker • Dev: Hasnad Sekh"
                    ExternalLinksHelper.shareWhatsApp(context, "", msg)
                },
                onDelete = { onDeletePost(post) },
                onZoomPhoto = { path -> zoomedImagePath = path }
            )
        }

        item { DeveloperFooterCard() }
    }

    zoomedImagePath?.let { path ->
        val bmp = remember(path) { BitmapFactory.decodeFile(path) }
        AlertDialog(
            onDismissRequest = { zoomedImagePath = null },
            title = { Text("Watermarked Field Photo", style = MaterialTheme.typography.titleMedium) },
            text = {
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Field Report Photo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { zoomedImagePath = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun CommunityPostCardV2(
    post: CommunityPostV2,
    onShareWhatsApp: () -> Unit,
    onDelete: () -> Unit,
    onZoomPhoto: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = post.category.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    if (post.crowdLevel != CrowdLevel.NONE) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = post.crowdLevel.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                if (post.isUserCreated) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete Post", modifier = Modifier.size(18.dp))
                    }
                }
            }

            Text(
                text = "${post.author} • ${post.timestamp}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(post.message, style = MaterialTheme.typography.bodyMedium)

            post.photoPath?.let { path ->
                val bmp = remember(path) { BitmapFactory.decodeFile(path) }
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Watermarked Community Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(185.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onZoomPhoto(path) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = post.gpsLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = onShareWhatsApp,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("WhatsApp", fontSize = 11.sp)
                }
            }
        }
    }
}
