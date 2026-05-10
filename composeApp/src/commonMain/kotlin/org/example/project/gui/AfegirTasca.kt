package gui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import models.Tasca
import utils.Utils
import viewmodel.UsuariViewModel

@Composable
fun AfegirTasca(
    viewModel: UsuariViewModel,
    onBack: () -> Unit
) {
    val usuari = viewModel.usuariActual ?: return
    var id by remember { mutableStateOf("") }
    var titol by remember { mutableStateOf("") }
    var dificultat by remember { mutableStateOf("1") }
    var tipusSeleccionat by remember { mutableStateOf("Normal") }
    var estadisticaSeleccionada by remember { mutableStateOf(usuari.estadistiques.first().nom) }
    var error by remember { mutableStateOf("") }
    var expandedTipus by remember { mutableStateOf(false) }
    var expandedEstad by remember { mutableStateOf(false) }
    var expandedDif by remember { mutableStateOf(false) }

    val tipusList = listOf("Normal", "Diària", "Especial")
    val dificultatList = (1..10).map { it.toString() }

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Afegir tasca", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = id,
            onValueChange = { id = it },
            label = { Text("ID (només números)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = titol,
            onValueChange = { titol = it },
            label = { Text("Títol") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Dificultat desplegable
        Box {
            OutlinedButton(onClick = { expandedDif = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Dificultat: $dificultat")
            }
            DropdownMenu(expanded = expandedDif, onDismissRequest = { expandedDif = false }) {
                dificultatList.forEach { opcio ->
                    DropdownMenuItem(
                        text = { Text(opcio) },
                        onClick = { dificultat = opcio; expandedDif = false }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        // Tipus desplegable
        Box {
            OutlinedButton(onClick = { expandedTipus = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Tipus: $tipusSeleccionat")
            }
            DropdownMenu(expanded = expandedTipus, onDismissRequest = { expandedTipus = false }) {
                tipusList.forEach { opcio ->
                    DropdownMenuItem(
                        text = { Text(opcio) },
                        onClick = { tipusSeleccionat = opcio; expandedTipus = false }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        // Estadistica desplegable
        Box {
            OutlinedButton(onClick = { expandedEstad = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Estadística: $estadisticaSeleccionada")
            }
            DropdownMenu(expanded = expandedEstad, onDismissRequest = { expandedEstad = false }) {
                usuari.estadistiques.forEach { est ->
                    DropdownMenuItem(
                        text = { Text(est.nom) },
                        onClick = { estadisticaSeleccionada = est.nom; expandedEstad = false }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        if (error.isNotEmpty()) {
            Text(error, color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(onClick = {
            when {
                id.isEmpty() || titol.isEmpty() -> error = "Tots els camps són obligatoris."
                !Utils.validarId(id) -> error = "L'ID només pot contenir números."
                !Utils.validarNom(titol) -> error = "El títol no pot començar per número ni tenir caràcters especials."
                usuari.tasques.any { it.id == id } -> error = "Ja existeix una tasca amb aquest ID."
                else -> {
                    val tipusCodi = when (tipusSeleccionat) {
                        "Normal" -> "1"
                        "Diària" -> "2"
                        "Especial" -> "3"
                        else -> "1"
                    }
                    val tasca = Tasca.crear(tipusCodi, id, titol, dificultat.toInt(), estadisticaSeleccionada)
                    if (tasca != null) {
                        usuari.afegirTasca(tasca)
                        viewModel.actualitzarUsuari(usuari)
                        onBack()
                    }
                }
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Afegir")
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Tornar")
        }
    }
}