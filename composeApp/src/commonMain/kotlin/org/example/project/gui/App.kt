package gui

import androidx.compose.runtime.*
import androidx.compose.material3.*
import viewmodel.UsuariViewModel

enum class Pantalla {
    MENU_PRINCIPAL,
    CREAR_USUARI,
    INICIAR_SESSIO,
    MENU_USUARI,
    AFEGIR_TASCA,
    ELIMINAR_TASCA
}

@Composable
fun App(viewModel: UsuariViewModel) {
    var pantallaActual by remember { mutableStateOf(Pantalla.MENU_PRINCIPAL) }

    MaterialTheme {
        when (pantallaActual) {
            Pantalla.MENU_PRINCIPAL -> MenuPrincipal(
                onCrearUsuari = { pantallaActual = Pantalla.CREAR_USUARI },
                onIniciarSessio = { pantallaActual = Pantalla.INICIAR_SESSIO },
                onSortir = { System.exit(0) }
            )
            Pantalla.CREAR_USUARI -> CrearUsuari(
                viewModel = viewModel,
                onBack = { pantallaActual = Pantalla.MENU_PRINCIPAL },
                onCreat = { pantallaActual = Pantalla.MENU_PRINCIPAL }
            )
            Pantalla.INICIAR_SESSIO -> IniciarSessio(
                viewModel = viewModel,
                onBack = { pantallaActual = Pantalla.MENU_PRINCIPAL },
                onSessioIniciada = { pantallaActual = Pantalla.MENU_USUARI }
            )
            Pantalla.MENU_USUARI -> MenuUsuari(
                viewModel = viewModel,
                onAfegirTasca = { pantallaActual = Pantalla.AFEGIR_TASCA },
                onEliminarTasca = { pantallaActual = Pantalla.ELIMINAR_TASCA },
                onTancarSessio = { pantallaActual = Pantalla.MENU_PRINCIPAL }
            )
            Pantalla.AFEGIR_TASCA -> AfegirTasca(
                viewModel = viewModel,
                onBack = { pantallaActual = Pantalla.MENU_USUARI }
            )
            Pantalla.ELIMINAR_TASCA -> EliminarTasca(
                viewModel = viewModel,
                onBack = { pantallaActual = Pantalla.MENU_USUARI }
            )
        }
    }
}