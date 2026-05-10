package org.example.project

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import gui.App
import viewmodel.UsuariViewModel

fun main() = application {
    val viewModel = UsuariViewModel()
    Window(
        onCloseRequest = ::exitApplication,
        title = "TaskQuest",
    ) {
        App(viewModel)
    }
}