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
import models.MissioDiaria
import models.MissioEspecial
import models.MissioNormal

@Composable
fun MenuUsuari(
    viewModel: UsuariViewModel,
    onAfegirTasca: () -> Unit,
    onEliminarTasca: () -> Unit,
    onTancarSessio: () -> Unit
) {
    val usuari = viewModel.usuariActual ?: return
    var filtreSeleccionat by remember { mutableStateOf("Tots") }
    var mostrarConfirmacioEliminar by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }

    val tasquesFiltrades = when (filtreSeleccionat) {
        "Fàcil" -> usuari.tasques.filter { it.dificultat in 1..3 }
        "Mitjà" -> usuari.tasques.filter { it.dificultat in 4..6 }
        "Difícil" -> usuari.tasques.filter { it.dificultat in 7..10 }
        else -> usuari.tasques
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Capçalera
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(usuari.nom, style = MaterialTheme.typography.headlineMedium)
                Text("Nivell ${usuari.nivell}", style = MaterialTheme.typography.bodyLarge)
                LinearProgressIndicator(
                    progress = { usuari.xp.toFloat() / (usuari.nivell * 100).toFloat() },
                    modifier = Modifier.width(200.dp)
                )
                Text("XP: ${usuari.xp} / ${usuari.nivell * 100}", style = MaterialTheme.typography.bodySmall)
            }
            Button(
                onClick = { mostrarConfirmacioEliminar = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Eliminar usuari")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Botons d'acció
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onAfegirTasca, modifier = Modifier.weight(1f)) {
                Text("Afegir tasca")
            }
            Button(onClick = onEliminarTasca, modifier = Modifier.weight(1f)) {
                Text("Eliminar tasca")
            }
            Button(onClick = {
                viewModel.tancarSessio()
                onTancarSessio()
            }, modifier = Modifier.weight(1f)) {
                Text("Tancar sessió")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Filtre per dificultat
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Filtrar: ")
            Box {
                OutlinedButton(onClick = { expanded = true }) {
                    Text(filtreSeleccionat)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    listOf("Tots", "Fàcil", "Mitjà", "Difícil").forEach { opcio ->
                        DropdownMenuItem(
                            text = { Text(opcio) },
                            onClick = {
                                filtreSeleccionat = opcio
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Llista de tasques
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(tasquesFiltrades) { tasca ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(tasca.titol, style = MaterialTheme.typography.titleMedium)
                        Text("ID: ${tasca.id} | Dificultat: ${tasca.dificultat}")
                        Text("Estadística: ${tasca.estadisticaAfectada}")
                        Text("Estat: ${if (tasca.completada) "MOLT BÉ JA HAS AVANÇAT MÉS: Completada" else "Pendent"}")
                        Text("Tipus: ${when(tasca) {
                            is MissioNormal -> "Normal"
                            is MissioDiaria -> "Diària"
                            is MissioEspecial -> "Especial"
                            else -> "Desconegut"
                        }}")
                        if (!tasca.completada) {
                            Button(onClick = {
                                usuari.completarTasca(tasca.id)
                                viewModel.actualitzarUsuari(usuari)
                            }) {
                                Text("Completar")
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog confirmació eliminar usuari
    if (mostrarConfirmacioEliminar) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmacioEliminar = false },
            title = { Text("Eliminar usuari") },
            text = { Text("Estàs segur que vols eliminar el teu usuari?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarUsuari(usuari.id)
                        onTancarSessio()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { mostrarConfirmacioEliminar = false }) {
                    Text("Cancel·lar")
                }
            }
        )
    }
}