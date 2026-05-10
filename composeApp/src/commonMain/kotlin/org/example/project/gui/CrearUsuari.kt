package gui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import viewmodel.UsuariViewModel
import utils.Utils

@Composable
fun CrearUsuari(
    viewModel: UsuariViewModel,
    onBack: () -> Unit,
    onCreat: () -> Unit
) {
    var id by remember { mutableStateOf("") }
    var nom by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Crear usuari", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = id,
            onValueChange = { id = it },
            label = { Text("ID (només números)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = nom,
            onValueChange = { nom = it },
            label = { Text("Nom d'usuari") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (error.isNotEmpty()) {
            Text(error, color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(onClick = {
            when {
                id.isEmpty() || nom.isEmpty() -> error = "Tots els camps són obligatoris."
                !Utils.validarId(id) -> error = "L'ID només pot contenir números."
                !Utils.validarNom(nom) -> error = "El nom no pot començar per número ni tenir caràcters especials."
                viewModel.obtenirUsuaris().any { it.id == id } -> error = "Ja existeix un usuari amb aquest ID."
                else -> {
                    viewModel.crearUsuari(id, nom)
                    onCreat()
                }
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Crear")
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Tornar")
        }
    }
}