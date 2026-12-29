package ar.edu.um.prog2.yanez.turnos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val contenedor = (application as TurnosApplication).contenedor
        setContent {
            App(contenedor).Content()
        }
    }
}
