package ar.edu.um.prog2.yanez.turnos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ar.edu.um.prog2.yanez.turnos.data.cuenta.CuentaApi
import ar.edu.um.prog2.yanez.turnos.network.MensajesDeError
import ar.edu.um.prog2.yanez.turnos.session.GestorSesion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Lo que muestra la pantalla de login
data class EstadoLogin(
    val usuario: String = "",
    val contrasenia: String = "",
    val enviando: Boolean = false,
    val error: String? = null,
    // Un aviso que no es un error: la sesión anterior venció
    val aviso: String? = null
)

class LoginViewModel(
    private val api: CuentaApi,
    private val sesion: GestorSesion,
    private val mensajes: MensajesDeError
) : ViewModel() {

    // Se lee al abrir el login: la app vuelve acá justo después de perder la sesión
    private val estadoActual = MutableStateFlow(EstadoLogin(aviso = if (sesion.vencio) SESION_VENCIDA else null))

    val estado: StateFlow<EstadoLogin> = estadoActual.asStateFlow()

    fun cambiarUsuario(usuario: String) = estadoActual.update { it.copy(usuario = usuario, error = null) }

    fun cambiarContrasenia(contrasenia: String) = estadoActual.update { it.copy(contrasenia = contrasenia, error = null) }

    // Al guardar la sesión la app cambia de pantalla: este ViewModel no navega
    fun ingresar() {
        val actual = estadoActual.value
        if (actual.enviando) return
        if (actual.usuario.isBlank() || actual.contrasenia.isEmpty()) {
            estadoActual.update { it.copy(error = FALTAN_DATOS) }
            return
        }
        estadoActual.update { it.copy(enviando = true, error = null, aviso = null) }
        viewModelScope.launch {
            try {
                sesion.iniciar(api.iniciarSesion(actual.usuario.trim(), actual.contrasenia))
                // La contraseña no queda guardada en el estado de una pantalla que ya no se ve
                estadoActual.update { it.copy(enviando = false, contrasenia = "") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                estadoActual.update { it.copy(enviando = false, error = mensajes.para(e)) }
            }
        }
    }

    companion object {
        const val SESION_VENCIDA = "Tu sesión venció. Iniciá sesión de nuevo."
        const val FALTAN_DATOS = "Completá el usuario y la contraseña."
    }
}
