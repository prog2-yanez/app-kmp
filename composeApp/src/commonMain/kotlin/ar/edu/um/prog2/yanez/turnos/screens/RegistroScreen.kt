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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ar.edu.um.prog2.yanez.turnos.LocalContenedorApp
import ar.edu.um.prog2.yanez.turnos.screens.componentes.Formulario
import ar.edu.um.prog2.yanez.turnos.viewmodel.RegistroViewModel
import ar.edu.um.prog2.yanez.turnos.viewmodel.validacion.Campo
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.screen.ScreenKey
import cafe.adriel.voyager.core.screen.uniqueScreenKey
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow

class RegistroScreen : Screen {

    override val key: ScreenKey = uniqueScreenKey

    @Composable
    override fun Content() {
        val contenedor = LocalContenedorApp.current
        val navegador = LocalNavigator.currentOrThrow
        val vm = viewModel(key = key) {
            RegistroViewModel(contenedor.cuentaApi, contenedor.sesion, contenedor.mensajes, contenedor.validadorRegistro)
        }
        val estado by vm.estado.collectAsState()
        val habilitado = !estado.enviando

        Column(
            modifier = Modifier.fillMaxSize().safeContentPadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Crear una cuenta", style = MaterialTheme.typography.headlineMedium)

            Formulario.Campo("Usuario", estado.login, { vm.cambiar(Campo.LOGIN, it) }, habilitado, estado.errores[Campo.LOGIN])
            Formulario.Campo(
                "Contraseña", estado.contrasenia, { vm.cambiar(Campo.CONTRASENIA, it) }, habilitado,
                estado.errores[Campo.CONTRASENIA], esContrasenia = true
            )
            Formulario.Campo("Nombre", estado.nombre, { vm.cambiar(Campo.NOMBRE, it) }, habilitado, estado.errores[Campo.NOMBRE])
            Formulario.Campo(
                "Apellido", estado.apellido, { vm.cambiar(Campo.APELLIDO, it) }, habilitado, estado.errores[Campo.APELLIDO]
            )
            Formulario.Campo(
                "Email", estado.email, { vm.cambiar(Campo.EMAIL, it) }, habilitado, estado.errores[Campo.EMAIL],
                teclado = KeyboardType.Email
            )
            Formulario.Error(estado.error)

            if (estado.enviando) {
                CircularProgressIndicator()
            } else {
                Button(onClick = vm::registrarse, modifier = Modifier.fillMaxWidth()) { Text("Registrarme") }
                TextButton(onClick = { navegador.pop() }) { Text("Ya tengo una cuenta") }
            }
        }
    }
}
