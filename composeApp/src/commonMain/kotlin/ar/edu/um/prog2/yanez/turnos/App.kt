package ar.edu.um.prog2.yanez.turnos

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import ar.edu.um.prog2.yanez.turnos.screens.InicioScreen
import ar.edu.um.prog2.yanez.turnos.screens.LoginScreen
import cafe.adriel.voyager.navigator.Navigator

// Raíz de la app. Es una clase y no una función suelta, igual que las pantallas.
// La sesión manda: sin sesión se muestra el login y con sesión Inicio. Iniciar sesión, cerrarla o un token
// vencido pasan por el mismo camino.
class App(private val contenedor: ContenedorApp) {

    @Composable
    fun Content() {
        CompositionLocalProvider(LocalContenedorApp provides contenedor) {
            MaterialTheme {
                val sesion by contenedor.sesion.sesion.collectAsState()
                val conSesion = sesion != null
                // Cada cambio arma una pila nueva: después de cerrar sesión no se puede volver atrás a Inicio
                key(conSesion) {
                    Navigator(screen = if (conSesion) InicioScreen() else LoginScreen())
                }
            }
        }
    }
}
