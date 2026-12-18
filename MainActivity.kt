
package com.osampiri.livemusic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class SongRequest(
    val user: String,
    val song: String,
    val duration: Int,
    val priority: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MusicApp()
            }
        }
    }
}

@Composable
fun MusicApp() {
    val requests = remember {
        mutableStateListOf<SongRequest>()
    }

    var username by remember { mutableStateOf("") }
    var comment by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("180") }
    var currentSong by remember {
        mutableStateOf("Sin canción")
    }
    var message by remember { mutableStateOf("") }

    fun addRequest() {
        val seconds = duration.toIntOrNull()

        if (username.isBlank()) {
            message = "Escribe el nombre del espectador."
            return
        }

        if (seconds == null || seconds < 1) {
            message = "Duración no válida."
            return
        }

        if (seconds > 300) {
            message = "Canción rechazada: supera los 5 minutos."
            return
        }

        if (!comment.startsWith("!song ", ignoreCase = true)) {
            message = "Usa: !song Título - Artista"
            return
        }

        val song = comment.substringAfter("!song").trim()

        if (!song.contains(" - ") || song.endsWith(" - ")) {
            message = "Escribe título y artista."
            return
        }

        if (requests.any {
                it.user.equals(username.trim(), true) &&
                it.song.equals(song, true)
            }) {
            message = "Esta solicitud ya está registrada."
            return
        }

        requests.add(
            SongRequest(
                user = username.trim(),
                song = song,
                duration = seconds
            )
        )

        message = "¡Solicitud agregada correctamente!"
        username = ""
        comment = ""
        duration = "180"
    }

    fun prioritizeSong(user: String) {
        val index = requests.indexOfLast {
            it.user.equals(user, true)
        }

        if (index < 0) return

        val song = requests.removeAt(index)

        if (song.priority) {
            requests.add(index.coerceAtMost(requests.size), song)
        } else {
            val prioritized = song.copy(priority = true)
            val firstNormal = requests.indexOfFirst {
                !it.priority
            }

            val position = if (firstNormal < 0) {
                requests.size
            } else {
                firstNormal
            }

            requests.add(position, prioritized)
        }

        message = "🌹 Canción priorizada: ${song.user}"
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Text(
                "LIVE MUSIC",
                style = MaterialTheme.typography.headlineLarge
            )

            Text("Administrador de canciones TikTok LIVE")

            Spacer(Modifier.height(20.dp))

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("REPRODUCIENDO AHORA")
                    Spacer(Modifier.height(8.dp))
                    Text(
                        currentSong,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text("SOLICITAR CANCIÓN")

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Nombre del espectador") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text("Comentario !song Título - Artista") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = duration,
                onValueChange = { duration = it },
                label = { Text("Duración en segundos") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { addRequest() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("AGREGAR CANCIÓN")
            }

            Text(message)

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "LISTA DE ESPERA",
                    style = MaterialTheme.typography.titleMedium
                )
                Text("${requests.size} canciones")
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                itemsIndexed(requests) { index, request ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(
                                if (request.priority) "🌹 PRIORIDAD" 
                                else "SOLICITUD NORMAL"
                            )

                            Text(
                                request.song,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text("Pedido por: ${request.user}")
                            Text("Duración: ${request.duration} segundos")

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = {
                                        currentSong = request.song
                                        requests.removeAt(index)
                                        message = "Reproduciendo: ${request.song}"
                                    }
                                ) {
                                    Text("REPRODUCIR")
                                }

                                Spacer(Modifier.width(8.dp))

                                OutlinedButton(
                                    onClick = {
                                        prioritizeSong(request.user)
                                    }
                                ) {
                                    Text("🌹 Rosa")
                                }

                                Spacer(Modifier.width(8.dp))

                                TextButton(
                                    onClick = {
                                        requests.removeAt(index)
                                    }
                                ) {
                                    Text("Eliminar")
                                }
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { requests.clear() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("BORRAR LISTA")
            }
        }
    }
}
