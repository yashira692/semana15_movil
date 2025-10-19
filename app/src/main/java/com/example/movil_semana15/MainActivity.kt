package com.example.movil_semana15.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.google.firebase.FirebaseApp
import com.example.movil_semana15.ui.theme.Movil_semana15Theme  // ajusta al nombre real de tu theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializa Firebase
        FirebaseApp.initializeApp(this)

        setContent {
            // Llamamos a nuestra app con navegación
            Movil_semana15Theme {      // si tu theme se llama distinto, cámbialo aquí
                AuthApp()
            }
        }
    }
}
