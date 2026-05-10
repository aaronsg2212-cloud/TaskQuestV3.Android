package gui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MenuPrincipal(
    onCrearUsuari: () -> Unit,
    onIniciarSessio: () -> Unit,
    onSortir: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("TaskQuest", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onCrearUsuari, modifier = Modifier.fillMaxWidth()) {
            Text("Crear usuari")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onIniciarSessio, modifier = Modifier.fillMaxWidth()) {
            Text("Iniciar sessió")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onSortir, modifier = Modifier.fillMaxWidth()) {
            Text("Sortir")
        }
    }
}