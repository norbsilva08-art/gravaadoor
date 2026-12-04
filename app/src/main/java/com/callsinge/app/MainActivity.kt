package com.callsinge.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import java.text.DateFormat
import java.util.Date

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CallSingeApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CallSingeApp() {
    val context = LocalContext.current
    var isRecording by remember { mutableStateOf(false) }
    var darkMode by remember { mutableStateOf(false) }
    var recordings by remember { mutableStateOf(emptyList<File>()) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    fun refreshRecordings() {
        val directory = File(context.filesDir, "records")
        recordings = directory.listFiles()
            ?.filter { it.isFile && it.extension == "m4a" }
            ?.sortedByDescending { it.lastModified() }
            .orEmpty()
    }

    LaunchedEffect(Unit) { refreshRecordings() }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val audioGranted = grants[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        val notificationsGranted = Build.VERSION.SDK_INT < 33 ||
            grants[Manifest.permission.POST_NOTIFICATIONS] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

        if (audioGranted && notificationsGranted) {
            ContextCompat.startForegroundService(
                context,
                Intent(context, RecordingService::class.java).setAction(RecordingService.ACTION_START)
            )
            isRecording = true
            statusMessage = null
        } else {
            statusMessage = "Permita o microfone e as notificações para iniciar uma gravação visível."
        }
    }

    val colors = if (darkMode) androidx.compose.material3.darkColorScheme() else androidx.compose.material3.lightColorScheme()
    MaterialTheme(colorScheme = colors) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("CallSinge") },
                        actions = {
                            Text("Modo escuro")
                            Switch(checked = darkMode, onCheckedChange = { darkMode = it })
                        }
                    )
                }
            ) { padding ->
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Gravador de áudio", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Esta versão grava somente o áudio captado pelo microfone. Não grava chamadas telefônicas.")
                            Text("A gravação é manual e indicada por uma notificação persistente. Avise e obtenha consentimento das pessoas presentes.")
                        }
                    }

                    if (isRecording) {
                        Button(
                            onClick = {
                                context.startService(Intent(context, RecordingService::class.java).setAction(RecordingService.ACTION_STOP))
                                isRecording = false
                                refreshRecordings()
                                statusMessage = "Gravação finalizada."
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Parar gravação") }
                    } else {
                        Button(
                            onClick = {
                                val permissions = buildList {
                                    add(Manifest.permission.RECORD_AUDIO)
                                    if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                permissionLauncher.launch(permissions.toTypedArray())
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Iniciar gravação manual") }
                    }

                    statusMessage?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Gravações locais", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Text("${recordings.size}")
                    }
                    if (recordings.isEmpty()) {
                        Text("Ainda não há gravações neste dispositivo.")
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(recordings, key = { it.name }) { file ->
                                RecordingRow(file = file, onShare = {
                                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "audio/mp4"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Compartilhar gravação"))
                                })
                            }
                        }
                    }
                    Text(
                        "Armazenamento sem criptografia. Os arquivos ficam na área privada do app; compartilhar cria acesso para o destino escolhido.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun RecordingRow(file: File, onShare: () -> Unit) {
    Card {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(file.name, fontWeight = FontWeight.Medium)
                Text(
                    "${DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(file.lastModified()))} · ${file.length() / 1024} KB",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Button(onClick = onShare) { androidx.compose.material3.Icon(Icons.Default.Share, contentDescription = "Compartilhar") }
        }
    }
}
