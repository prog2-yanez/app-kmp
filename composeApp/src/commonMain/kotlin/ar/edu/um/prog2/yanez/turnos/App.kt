package ar.edu.um.prog2.yanez.turnos

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import ar.edu.um.prog2.yanez.turnos.screens.InicioScreen
import cafe.adriel.voyager.navigator.Navigator

// Raíz de la app. Es una clase y no una función suelta, igual que las pantallas
class App {

    @Composable
    fun Content() {
        MaterialTheme {
            Navigator(screen = InicioScreen())
        }
    }
}
