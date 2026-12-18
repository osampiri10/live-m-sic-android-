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
    val song: String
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
    var songName by remember { mutableStateOf("") }
    var currentSong by remember { mutableStateOf("Sin canción") }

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
                text = "LIVE MUSIC",
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                text = "Música de tus seguidores",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text("REPRODUCIENDO AHORA")

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = currentSong,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text("Canción actual")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("SOLICITAR CANCIÓN")

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Nombre del seguidor") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = songName,
                onValueChange = { songName = it },
                label = { Text("Nombre de la canción") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (username.isNotBlank() &&
                        songName.isNotBlank()
                    ) {
                        requests.add(
                            SongRequest(username, songName)
                        )
                        username = ""
                        songName = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("AGREGAR CANCIÓN")
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "LISTA DE ESPERA",
                    style = MaterialTheme.typography.titleMedium
                )

                Text("${requests.size} canciones")
            }

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(requests) { index, request ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(request.song)
                                Text(
                                    "Pedido por: ${request.user}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            TextButton(
                                onClick = {
                                    currentSong = request.song
                                    requests.removeAt(index)
                                }
                            ) {
                                Text("REPRODUCIR")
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
