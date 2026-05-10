package gui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import viewmodel.UsuariViewModel

@Composable
fun EliminarTasca(
    viewModel: UsuariViewModel,
    onBack: () -> Unit
) {
    val usuari = viewModel.usuariActual ?: return
    var error by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        Text("Eliminar tasca", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        if (usuari.tasques.isEmpty()) {
            Text("No tens tasques.")
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(usuari.tasques) { tasca ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(tasca.titol, style = MaterialTheme.typography.titleMedium)
                                Text("ID: ${tasca.id} | Dificultat: ${tasca.dificultat}")
                                Text("Estat: ${if (tasca.completada) "Completada" else "Pendent"}")
                            }
                            Button(
                                onClick = {
                                    usuari.eliminarTasca(tasca.id)
                                    viewModel.actualitzarUsuari(usuari)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text("Eliminar")
                            }
                        }
                    }
                }
            }
        }

        if (error.isNotEmpty()) {
            Text(error, color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Tornar")
        }
    }
}