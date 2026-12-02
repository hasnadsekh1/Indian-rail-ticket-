package com.example.platform

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.net.Uri
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

object ClipboardHelper {
    fun copyText(context: Context, label: String, text: String, showToast: Boolean = true) {
        runCatching {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
            if (showToast) {
                Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

/**
 * High-volume synthesized SOS Emergency Alarm Siren using Android AudioTrack on USAGE_ALARM.
 */
class EmergencySirenPlayer {
    private var job: Job? = null
    @Volatile
    private var audioTrack: AudioTrack? = null

    fun start(scope: CoroutineScope) {
        if (job?.isActive == true) return
        job = scope.launch(Dispatchers.Default) {
            val sampleRate = 22050
            val chunkSamples = 2205 // 100ms chunks
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(chunkSamples * 2)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            audioTrack = track
            runCatching { track.play() }

            val samples = ShortArray(chunkSamples)
            var phase = 0.0
            var stepIndex = 0

            try {
                while (isActive) {
                    // Alternating high-urgency European/SOS dual siren sweep (860 Hz <-> 1380 Hz)
                    val freq = if ((stepIndex / 4) % 2 == 0) 1380.0 else 860.0
                    val phaseInc = 2.0 * PI * freq / sampleRate
                    for (i in 0 until chunkSamples) {
                        samples[i] = (sin(phase) * Short.MAX_VALUE * 0.9).toInt().toShort()
                        phase += phaseInc
                        if (phase > 2.0 * PI) phase -= 2.0 * PI
                    }
                    stepIndex++
                    track.write(samples, 0, samples.size)
                }
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
                audioTrack = null
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
        runCatching {
            audioTrack?.stop()
            audioTrack?.release()
        }
        audioTrack = null
    }
}

/**
 * Offline Bitmap processing for:
 * 1) Ticket & ID Vault saving to app-private storage.
 * 2) Community Post Photo automatic Canvas Watermark (GPS + Date/Time + "Dev: Hasnad Sekh").
 */
object PhotoStorageHelper {

    fun loadScaledBitmapFromUri(context: Context, uri: Uri, maxDim: Int = 1080): Bitmap? {
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val raw = BitmapFactory.decodeStream(stream) ?: return@use null
                scaleDown(raw, maxDim)
            }
        }.getOrNull()
    }

    private fun scaleDown(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDim && h <= maxDim) return bitmap
        val ratio = minOf(maxDim.toFloat() / w, maxDim.toFloat() / h)
        return Bitmap.createScaledBitmap(
            bitmap,
            (w * ratio).toInt().coerceAtLeast(1),
            (h * ratio).toInt().coerceAtLeast(1),
            true
        )
    }

    fun saveVaultPhoto(context: Context, bitmap: Bitmap): String? {
        return runCatching {
            val dir = File(context.filesDir, "ticket_vault").apply { mkdirs() }
            val file = File(dir, "vault_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { out ->
                scaleDown(bitmap, 1280).compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
            file.absolutePath
        }.getOrNull()
    }

    fun saveWatermarkedCommunityPhoto(
        context: Context,
        source: Bitmap,
        gpsText: String
    ): String? {
        return runCatching {
            val base = scaleDown(source, 1080).copy(Bitmap.Config.ARGB_8888, true)
            val canvas = Canvas(base)
            val w = base.width.toFloat()
            val h = base.height.toFloat()
            val bannerHeight = (h * 0.16f).coerceIn(72f, 150f)

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(188, 10, 17, 32)
                style = Paint.Style.FILL
            }
            canvas.drawRect(Rect(0, (h - bannerHeight).toInt(), w.toInt(), h.toInt()), bgPaint)

            val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(255, 143, 0)
                strokeWidth = 4f
            }
            canvas.drawLine(0f, h - bannerHeight, w, h - bannerHeight, accentPaint)

            val textSizeMain = (bannerHeight * 0.27f).coerceIn(18f, 34f)
            val textSizeSub = (bannerHeight * 0.22f).coerceIn(15f, 28f)

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = textSizeMain
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(110, 231, 183)
                textSize = textSizeSub
                typeface = Typeface.MONOSPACE
            }

            val dateStamp = SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.ENGLISH).format(Date())
            val padX = (w * 0.03f).coerceAtLeast(16f)
            canvas.drawText(
                "GPS: $gpsText",
                padX,
                h - bannerHeight + textSizeMain + 10f,
                titlePaint
            )
            canvas.drawText(
                "$dateStamp  |  Dev: Hasnad Sekh",
                padX,
                h - 14f,
                subPaint
            )

            val dir = File(context.filesDir, "community_photos").apply { mkdirs() }
            val file = File(dir, "post_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { out ->
                base.compress(Bitmap.CompressFormat.JPEG, 86, out)
            }
            file.absolutePath
        }.getOrNull()
    }

    fun deletePhotoFile(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching { File(path).delete() }
    }
}
