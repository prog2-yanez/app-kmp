package ar.edu.um.prog2.yanez.turnos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ar.edu.um.prog2.yanez.turnos.data.cuenta.CuentaApi
import ar.edu.um.prog2.yanez.turnos.data.cuenta.DatosRegistro
import ar.edu.um.prog2.yanez.turnos.network.MensajesDeError
import ar.edu.um.prog2.yanez.turnos.session.GestorSesion
import ar.edu.um.prog2.yanez.turnos.viewmodel.validacion.Campo
import ar.edu.um.prog2.yanez.turnos.viewmodel.validacion.ValidadorRegistro
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Lo que muestra la pantalla de registro
data class EstadoRegistro(
    val login: String = "",
    val contrasenia: String = "",
    val nombre: String = "",
    val apellido: String = "",
    val email: String = "",
    val enviando: Boolean = false,
    // El error de cada campo que no cumple las reglas
    val errores: Map<Campo, String> = emptyMap(),
    // Un error que no es de un campo, por ejemplo el login repetido o sin conexión
    val error: String? = null
)

class RegistroViewModel(
    private val api: CuentaApi,
    private val sesion: GestorSesion,
    private val mensajes: MensajesDeError,
    private val validador: ValidadorRegistro
) : ViewModel() {

    private val estadoActual = MutableStateFlow(EstadoRegistro())

    val estado: StateFlow<EstadoRegistro> = estadoActual.asStateFlow()

    // Al corregir un campo se le quita su error
    fun cambiar(campo: Campo, valor: String) = estadoActual.update {
        val conValor = when (campo) {
            Campo.LOGIN -> it.copy(login = valor)
            Campo.CONTRASENIA -> it.copy(contrasenia = valor)
            Campo.NOMBRE -> it.copy(nombre = valor)
            Campo.APELLIDO -> it.copy(apellido = valor)
            Campo.EMAIL -> it.copy(email = valor)
        }
        conValor.copy(errores = conValor.errores - campo, error = null)
    }

    // Al registrarse la sesión queda iniciada y la app cambia de pantalla
    fun registrarse() {
        val actual = estadoActual.value
        if (actual.enviando) return
        val datos = DatosRegistro(
            login = actual.login.trim(),
            contrasenia = actual.contrasenia,
            nombre = actual.nombre.trim(),
            apellido = actual.apellido.trim(),
            email = actual.email.trim()
        )
        val errores = validador.validar(datos)
        if (errores.isNotEmpty()) {
            estadoActual.update { it.copy(errores = errores, error = null) }
            return
        }
        estadoActual.update { it.copy(enviando = true, errores = emptyMap(), error = null) }
        viewModelScope.launch {
            try {
                sesion.iniciar(api.registrar(datos))
                estadoActual.update { it.copy(enviando = false, contrasenia = "") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                estadoActual.update { it.copy(enviando = false, error = mensajes.para(e)) }
            }
        }
    }
}
