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
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExpenseCategory
import com.example.data.ToolsAndCommunityData
import com.example.data.TripExpense
import com.example.data.VaultPhotoItem
import com.example.platform.ClipboardHelper
import com.example.platform.ExternalLinksHelper
import com.example.platform.PhotoStorageHelper
import com.example.ui.components.DeveloperFooterCard
import com.example.ui.theme.MonoCodeFontFamily
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SignalSaffron
import java.util.Locale

@Composable
fun TripToolsTab(
    tripExpenses: List<TripExpense>,
    checkedPackingIds: Set<String>,
    vaultPin: String,
    vaultPhotos: List<VaultPhotoItem>,
    onAddExpense: (ExpenseCategory, Double, String) -> Unit,
    onDeleteExpense: (String) -> Unit,
    onClearExpenses: () -> Unit,
    onTogglePackingItem: (String) -> Unit,
    onSetVaultPin: (String) -> Unit,
    onAddVaultPhoto: (String, String) -> Unit,
    onDeleteVaultPhoto: (VaultPhotoItem) -> Unit,
    onResetVault: () -> Unit,
    onSpeakPhrase: (String, String) -> Unit
) {
    val context = LocalContext.current

    // Expense Tracker local form state
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.TRAIN) }
    var amountInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }
    val totalExpenditure = remember(tripExpenses) { tripExpenses.sumOf { it.amountInr } }

    // PIN Photo Vault state
    var isVaultUnlocked by remember { mutableStateOf(false) }
    var pinEntry by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }
    var docTitleInput by remember { mutableStateOf("") }
    var previewPhoto by remember { mutableStateOf<VaultPhotoItem?>(null) }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bmp = PhotoStorageHelper.loadScaledBitmapFromUri(context, uri)
            if (bmp != null) {
                PhotoStorageHelper.saveVaultPhoto(context, bmp)?.let { savedPath ->
                    onAddVaultPhoto(docTitleInput.ifBlank { "Ticket / ID Photo" }, savedPath)
                    docTitleInput = ""
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        if (bmp != null) {
            PhotoStorageHelper.saveVaultPhoto(context, bmp)?.let { savedPath ->
                onAddVaultPhoto(docTitleInput.ifBlank { "Camera Ticket / ID" }, savedPath)
                docTitleInput = ""
            }
        }
    }

    fun buildExpenseSummaryText(): String {
        val lines = tripExpenses.joinToString("\n") {
            "• ${it.category.label}: ₹${String.format(Locale.ENGLISH, "%.0f", it.amountInr)} (${it.note})"
        }
        return "Trip Expense Summary (Indian Travel Tracker • Dev: Hasnad Sekh)\n" +
            "Total Expenditure: ₹${String.format(Locale.ENGLISH, "%.0f", totalExpenditure)}\n" +
            if (lines.isNotBlank()) "$lines" else "No expenses logged yet."
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("trip_tools_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. TRIP EXPENSE TRACKER (₹)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("trip_expense_tracker_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = SignalEmerald)
                            Column {
                                Text("Trip Expense Tracker (₹)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("ভ্রমণ খরচ হিসাব (Offline Saved)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SignalEmerald.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "₹${String.format(Locale.ENGLISH, "%.0f", totalExpenditure)}",
                                fontFamily = MonoCodeFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = SignalEmerald,
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                    .testTag("total_expense_text")
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ExpenseCategory.entries) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.label, fontSize = 11.sp) }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = amountInput,
                            onValueChange = { amountInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Amount ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("expense_amount_input")
                        )
                        OutlinedTextField(
                            value = noteInput,
                            onValueChange = { noteInput = it },
                            label = { Text("Note (e.g. SDAH–NMKA)") },
                            singleLine = true,
                            modifier = Modifier.weight(1.3f)
                        )
                    }

                    Button(
                        onClick = {
                            val parsed = amountInput.toDoubleOrNull() ?: 0.0
                            if (parsed > 0.0) {
                                onAddExpense(selectedCategory, parsed, noteInput.trim())
                                amountInput = ""
                                noteInput = ""
                            }
                        },
                        enabled = (amountInput.toDoubleOrNull() ?: 0.0) > 0.0,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_expense_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Log ${selectedCategory.label} Cost")
                    }

                    if (tripExpenses.isNotEmpty()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        tripExpenses.forEach { exp ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${exp.category.label} • ${exp.note}", style = MaterialTheme.typography.labelLarge)
                                    Text(exp.timestamp, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "₹${String.format(Locale.ENGLISH, "%.0f", exp.amountInr)}",
                                        fontFamily = MonoCodeFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    IconButton(onClick = { onDeleteExpense(exp.id) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete Expense", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { ClipboardHelper.copyText(context, "Trip Summary", buildExpenseSummaryText()) },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copy", fontSize = 11.sp)
                            }
                            Button(
                                onClick = { ExternalLinksHelper.shareWhatsApp(context, "", buildExpenseSummaryText()) },
                                modifier = Modifier.weight(1.2f),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("WhatsApp", fontSize = 11.sp)
                            }
                            OutlinedButton(
                                onClick = onClearExpenses,
                                modifier = Modifier.weight(0.9f),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
                            ) {
                                Text("Clear", fontSize = 11.sp, color = Color(0xFFDC2626))
                            }
                        }
                    }
                }
            }
        }

        // 2. SMART TRAVEL PACKING CHECKLIST
        item {
            val totalItems = ToolsAndCommunityData.packingChecklistItems.size
            val doneCount = ToolsAndCommunityData.packingChecklistItems.count { checkedPackingIds.contains(it.id) }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("smart_packing_checklist_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SignalEmerald)
                            Text("Smart Travel Packing Checklist", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "$doneCount/$totalItems Ready",
                            fontFamily = MonoCodeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = SignalEmerald
                        )
                    }
                    ToolsAndCommunityData.packingChecklistItems.forEach { item ->
                        val checked = checkedPackingIds.contains(item.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTogglePackingItem(item.id) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = checked, onCheckedChange = { onTogglePackingItem(item.id) })
                            Column {
                                Text(item.labelEn, style = MaterialTheme.typography.bodyMedium)
                                Text(item.labelBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // 3. OFFLINE PIN-PROTECTED TICKET & ID PHOTO VAULT
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, SignalSaffron.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pin_photo_vault_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = if (isVaultUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                contentDescription = "Vault Lock",
                                tint = SignalSaffron
                            )
                            Column {
                                Text("PIN-Protected Ticket & ID Vault", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("টিকিট ও আধার ভল্ট (100% Offline Private)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (isVaultUnlocked) {
                            OutlinedButton(
                                onClick = { isVaultUnlocked = false; pinEntry = "" },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                            ) {
                                Text("Lock", fontSize = 11.sp)
                            }
                        }
                    }

                    if (vaultPin.isBlank()) {
                        // First-time 4-digit PIN setup
                        OutlinedTextField(
                            value = pinEntry,
                            onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) pinEntry = it },
                            label = { Text("Create 4-Digit Offline Vault PIN") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vault_pin_setup_input")
                        )
                        Button(
                            onClick = {
                                if (pinEntry.length == 4) {
                                    onSetVaultPin(pinEntry)
                                    isVaultUnlocked = true
                                    pinEntry = ""
                                }
                            },
                            enabled = pinEntry.length == 4,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vault_set_pin_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = SignalSaffron)
                        ) {
                            Text("Set 4-Digit PIN & Open Vault")
                        }
                    } else if (!isVaultUnlocked) {
                        // Unlock existing vault
                        OutlinedTextField(
                            value = pinEntry,
                            onValueChange = {
                                if (it.length <= 4 && it.all { c -> c.isDigit() }) {
                                    pinEntry = it
                                    pinError = false
                                }
                            },
                            label = { Text("Enter 4-Digit PIN to View Tickets / IDs (${vaultPhotos.size} saved)") },
                            isError = pinError,
                            supportingText = if (pinError) {
                                { Text("Incorrect PIN. Try again or reset vault.", color = Color(0xFFDC2626)) }
                            } else null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vault_pin_unlock_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    if (pinEntry == vaultPin) {
                                        isVaultUnlocked = true
                                        pinEntry = ""
                                        pinError = false
                                    } else {
                                        pinError = true
                                    }
                                },
                                enabled = pinEntry.length == 4,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("vault_unlock_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = SignalSaffron)
                            ) {
                                Text("Unlock Vault")
                            }
                            TextButton(onClick = { onResetVault(); pinEntry = ""; pinError = false }) {
                                Text("Reset PIN")
                            }
                        }
                    } else {
                        // Unlocked Vault Content
                        OutlinedTextField(
                            value = docTitleInput,
                            onValueChange = { docTitleInput = it },
                            label = { Text("Document Label (e.g. Rajdhani Ticket, Aadhaar)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("vault_add_gallery_button")
                            ) {
                                Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Pick Photo", fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = { cameraLauncher.launch(null) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("vault_add_camera_button")
                            ) {
                                Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Camera", fontSize = 12.sp)
                            }
                        }

                        if (vaultPhotos.isEmpty()) {
                            Text(
                                text = "Vault unlocked. Add train/bus tickets or Aadhaar/Voter ID photos for instant offline access during TTE checks.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            vaultPhotos.forEach { photo ->
                                val bmp = remember(photo.filePath) { BitmapFactory.decodeFile(photo.filePath) }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { previewPhoto = photo }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (bmp != null) {
                                            Image(
                                                bitmap = bmp.asImageBitmap(),
                                                contentDescription = photo.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(54.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(photo.title, style = MaterialTheme.typography.labelLarge)
                                            Text("Saved ${photo.addedAt} • Tap to zoom", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        IconButton(onClick = { onDeleteVaultPhoto(photo) }) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete Vault Document")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. VOICE TRAVEL PHRASEBOOK (BENGALI -> HINDI & ENGLISH TTS)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("voice_phrasebook_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Translate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("Voice Travel Phrasebook (ভয়েস ফ্রেজবুক)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Tap to translate & speak Bengali sentences in Hindi or English", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    ToolsAndCommunityData.voicePhrasebook.forEachIndexed { idx, entry ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(entry.bengali, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${entry.hindi} (${entry.hindiTranslit})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            Text(entry.english, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { onSpeakPhrase(entry.hindi, "hi") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("speak_hi_${entry.id}"),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Speak हिन्दी", fontSize = 11.sp)
                                }
                                Button(
                                    onClick = { onSpeakPhrase(entry.english, "en") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("speak_en_${entry.id}"),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Speak English", fontSize = 11.sp)
                                }
                            }
                        }
                        if (idx < ToolsAndCommunityData.voicePhrasebook.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        }
                    }
                }
            }
        }

        item { DeveloperFooterCard() }
    }

    // Full-screen Lightbox Preview for Vault Photo
    previewPhoto?.let { photo ->
        val fullBmp = remember(photo.filePath) { BitmapFactory.decodeFile(photo.filePath) }
        AlertDialog(
            onDismissRequest = { previewPhoto = null },
            title = { Text(photo.title, style = MaterialTheme.typography.titleMedium) },
            text = {
                if (fullBmp != null) {
                    Image(
                        bitmap = fullBmp.asImageBitmap(),
                        contentDescription = photo.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black)
                    )
                } else {
                    Text("Unable to load saved file.")
                }
            },
            confirmButton = {
                TextButton(onClick = { previewPhoto = null }) { Text("Close") }
            }
        )
    }
}
