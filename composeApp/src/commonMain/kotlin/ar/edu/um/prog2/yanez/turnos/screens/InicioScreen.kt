package ar.edu.um.prog2.yanez.turnos.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ar.edu.um.prog2.yanez.turnos.LocalContenedorApp
import ar.edu.um.prog2.yanez.turnos.screens.componentes.Formulario
import ar.edu.um.prog2.yanez.turnos.viewmodel.InicioViewModel
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.screen.ScreenKey
import cafe.adriel.voyager.core.screen.uniqueScreenKey

// Pantalla de la sesión iniciada. La barra con las pestañas de la app llega con "Mis reservas"
class InicioScreen : Screen {

    override val key: ScreenKey = uniqueScreenKey

    @Composable
    override fun Content() {
        val contenedor = LocalContenedorApp.current
        val vm = viewModel(key = key) { InicioViewModel(contenedor.cuentaApi, contenedor.sesion, contenedor.mensajes) }
        val estado by vm.estado.collectAsState()

        Column(
            modifier = Modifier.fillMaxSize().safeContentPadding().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when {
                estado.cargando -> CircularProgressIndicator()
                estado.error != null -> {
                    Formulario.Error(estado.error)
                    Button(onClick = vm::reintentar) { Text("Reintentar") }
                }
                else -> {
                    Text("Hola, ${estado.nombre}", style = MaterialTheme.typography.headlineMedium)
                    Text("Reservá un turno con un profesional", style = MaterialTheme.typography.bodyLarge)
                }
            }
            OutlinedButton(onClick = vm::cerrarSesion) { Text("Cerrar sesión") }
        }
    }
}
