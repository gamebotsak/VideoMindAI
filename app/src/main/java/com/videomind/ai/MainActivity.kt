package com.videomind.ai

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.webkit.URLUtil
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF111827)
private val Blue = Color(0xFF2563EB)

class MainActivity : ComponentActivity() {
    private var sharedText by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        acceptIncomingIntent(intent)
        setContent { VideoMindScreen(sharedText, onDownload = { url, onMessage -> startDownload(url, onMessage) }) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        acceptIncomingIntent(intent)
    }

    private fun acceptIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val incoming = when (intent.action) {
            Intent.ACTION_SEND -> intent.getStringExtra(Intent.EXTRA_TEXT)
            Intent.ACTION_VIEW -> intent.dataString
            else -> null
        }
        if (!incoming.isNullOrBlank()) sharedText = incoming.trim()
    }

    private fun startDownload(raw: String, onMessage: (String) -> Unit) {
        val candidate = Regex("https?://\\S+", RegexOption.IGNORE_CASE)
            .find(raw.trim())?.value?.trimEnd('.', ',', ')', ']', '>')
        if (candidate.isNullOrBlank()) {
            onMessage("Enter a valid public HTTP or HTTPS video URL.")
            return
        }
        val uri = runCatching { Uri.parse(candidate) }.getOrNull()
        if (uri?.host.isNullOrBlank() || !URLUtil.isHttpUrl(candidate) && !URLUtil.isHttpsUrl(candidate)) {
            onMessage("That link is not a valid HTTP/HTTPS URL.")
            return
        }

        // This first milestone downloads direct, publicly accessible media URLs.
        // Social-platform page URLs are not media files and are not treated as supported downloads.
        val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val fileName = URLUtil.guessFileName(candidate, null, null).ifBlank { "videomind-video" }
        val request = DownloadManager.Request(uri)
            .setTitle(fileName)
            .setDescription("VideoMind AI — downloading source media")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "VideoMind/$fileName")
        runCatching {
            val id = dm.enqueue(request)
            getSharedPreferences("videomind", MODE_PRIVATE).edit()
                .putLong("last_download_id", id)
                .putString("last_download_name", fileName)
                .apply()
            onMessage("Download queued: $fileName. Android will show its download notification.")
        }.onFailure {
            onMessage("Could not start download: ${it.message ?: "unknown error"}")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VideoMindScreen(
    sharedText: String,
    onDownload: (String, (String) -> Unit) -> Unit
) {
    var url by remember(sharedText) { mutableStateOf(sharedText) }
    var message by remember { mutableStateOf("Ready. Share a link to VideoMind AI or paste a direct video URL.") }
    val clipboard = LocalClipboardManager.current

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Blue,
            background = Color(0xFFF6F8FC),
            surface = Color.White
        )
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("VideoMind AI", fontWeight = FontWeight.Bold, color = Ink)
                            Text("Offline-first video understanding", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                )
            },
            containerColor = Color(0xFFF6F8FC)
        ) { padding ->
            Column(
                modifier = Modifier.padding(padding).fillMaxSize()
                    .verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Ink),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFF93C5FD))
                            Spacer(Modifier.width(8.dp))
                            Text("Your video, understood.", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "Turn a video into a searchable transcript, visual notes and a detailed AI summary.",
                            color = Color(0xFFD1D5DB), fontSize = 14.sp
                        )
                        AssistChip(
                            onClick = {},
                            label = { Text("Local processing planned", color = Color.White) },
                            leadingIcon = { Icon(Icons.Default.Movie, null, tint = Color.White) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = Color(0xFF263449))
                        )
                    }
                }

                Text("ADD A VIDEO", fontWeight = FontWeight.Bold, color = Ink, fontSize = 12.sp)
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Paste a direct video URL") },
                    leadingIcon = { Icon(Icons.Default.Link, null) },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            val clip = clipboard.getText()?.text.orEmpty()
                            if (clip.isNotBlank()) url = clip
                            else message = "Clipboard is empty."
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.ContentPaste, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Paste")
                    }
                    Button(
                        onClick = { onDownload(url) { message = it } },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Download, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Download")
                    }
                }

                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("CURRENT BUILD: 0.1.0", color = Blue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(message, color = Ink, fontSize = 13.sp)
                    }
                }

                Text("PROCESSING ROADMAP", fontWeight = FontWeight.Bold, color = Ink, fontSize = 12.sp)
                FeatureRow("1", "Download direct media", "Implemented in this starter build", true)
                FeatureRow("2", "Audio transcription", "Whisper.cpp local engine — next milestone", false)
                FeatureRow("3", "On-screen text (OCR)", "Local text extraction — next milestone", false)
                FeatureRow("4", "Visual scene understanding", "Keyframes + local vision model — next milestone", false)
                FeatureRow("5", "Detailed AI summary", "Local LLM + optional online provider — next milestone", false)
                FeatureRow("6", "Automatic source deletion", "Only after verified successful processing", false)

                Text(
                    "Link support note: this build downloads direct public media URLs. YouTube, Instagram, Facebook and X page links need platform-specific access and may be blocked by platform rules, sign-in requirements or DRM.",
                    color = Color(0xFF64748B), fontSize = 11.sp
                )
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun FeatureRow(number: String, title: String, detail: String, done: Boolean) {
    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(10.dp), color = if (done) Color(0xFFDCFCE7) else Color(0xFFEFF3F9)) {
                Text(number, Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                    color = if (done) Color(0xFF166534) else Color(0xFF64748B), fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(detail, color = Color.Gray, fontSize = 11.sp)
            }
            if (done) Text("READY", color = Color(0xFF15803D), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}
