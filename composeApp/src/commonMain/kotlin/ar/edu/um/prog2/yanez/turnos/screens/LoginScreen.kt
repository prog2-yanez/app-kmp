package ar.edu.um.prog2.yanez.turnos.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ar.edu.um.prog2.yanez.turnos.LocalContenedorApp
import ar.edu.um.prog2.yanez.turnos.screens.componentes.Formulario
import ar.edu.um.prog2.yanez.turnos.viewmodel.LoginViewModel
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.screen.ScreenKey
import cafe.adriel.voyager.core.screen.uniqueScreenKey
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow

class LoginScreen : Screen {

    // Una clave propia por pantalla: un login nuevo, después de cerrar sesión, arranca con el estado vacío
    override val key: ScreenKey = uniqueScreenKey

    @Composable
    override fun Content() {
        val contenedor = LocalContenedorApp.current
        val navegador = LocalNavigator.currentOrThrow
        val vm = viewModel(key = key) { LoginViewModel(contenedor.cuentaApi, contenedor.sesion, contenedor.mensajes) }
        val estado by vm.estado.collectAsState()

        Column(
            modifier = Modifier.fillMaxSize().safeContentPadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Turnos", style = MaterialTheme.typography.headlineLarge)
            Text("Iniciá sesión para reservar", style = MaterialTheme.typography.bodyLarge)

            estado.aviso?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }

            Formulario.Campo("Usuario", estado.usuario, vm::cambiarUsuario, habilitado = !estado.enviando)
            Formulario.Campo(
                "Contraseña", estado.contrasenia, vm::cambiarContrasenia,
                habilitado = !estado.enviando, esContrasenia = true
            )
            Formulario.Error(estado.error)

            if (estado.enviando) {
                CircularProgressIndicator()
            } else {
                Button(onClick = vm::ingresar, modifier = Modifier.fillMaxWidth()) { Text("Ingresar") }
                TextButton(onClick = { navegador.push(RegistroScreen()) }) { Text("Crear una cuenta") }
            }
        }
    }
}
