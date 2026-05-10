package org.example.project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import gui.App
import viewmodel.UsuariViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        //modificació per a poder guardar el json d'android
        val filePath = filesDir.absolutePath + "/usuaris.json"
        val viewModel = UsuariViewModel(filePath)
        setContent {
            App(viewModel)
        }
    }
}