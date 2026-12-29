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

// Lo que muestra la pantalla de inicio
data class EstadoInicio(
    val cargando: Boolean = true,
    val nombre: String? = null,
    val error: String? = null
)

class InicioViewModel(
    private val api: CuentaApi,
    private val sesion: GestorSesion,
    private val mensajes: MensajesDeError
) : ViewModel() {

    private val estadoActual = MutableStateFlow(EstadoInicio())

    val estado: StateFlow<EstadoInicio> = estadoActual.asStateFlow()

    init {
        cargar()
    }

    fun reintentar() = cargar()

    // Al cerrar la sesión la app vuelve sola al login
    fun cerrarSesion() = sesion.cerrar()

    private fun cargar() {
        estadoActual.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            try {
                val cuenta = api.consultar()
                estadoActual.update { it.copy(cargando = false, nombre = cuenta.nombre) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                estadoActual.update { it.copy(cargando = false, error = mensajes.para(e)) }
            }
        }
    }
}
