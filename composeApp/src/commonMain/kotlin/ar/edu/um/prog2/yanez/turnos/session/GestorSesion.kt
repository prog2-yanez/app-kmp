package ar.edu.um.prog2.yanez.turnos.session

import ar.edu.um.prog2.yanez.turnos.network.FuenteDeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.time.Clock

// La sesión del usuario: la tiene en memoria, la guarda en el almacén y le da el token al cliente HTTP.
// La app la observa: con sesión muestra Inicio, sin sesión el login.
class GestorSesion(private val almacen: AlmacenSesion, private val reloj: Clock) : FuenteDeToken {

    private val actual = MutableStateFlow(sesionGuardadaVigente())

    val sesion: StateFlow<Sesion?> = actual.asStateFlow()

    // true si la última vez que se perdió la sesión fue porque venció o la rechazaron, y no porque el usuario
    // la cerró. El login lo usa para avisarle.
    var vencio: Boolean = false
        private set

    fun iniciar(sesion: Sesion) {
        almacen.guardar(sesion)
        vencio = false
        actual.value = sesion
    }

    // El usuario cerró la sesión
    fun cerrar() {
        almacen.borrar()
        actual.value = null
    }

    // Venció o un servicio rechazó el token: se marca antes de vaciarla para que el login ya lo sepa
    fun expirar() {
        vencio = true
        cerrar()
    }

    // Un token vencido no se manda: se cierra la sesión y el pedido sale sin token
    override fun token(): String? {
        val sesion = actual.value ?: return null
        if (!sesion.vigenteEn(reloj.now())) {
            expirar()
            return null
        }
        return sesion.token
    }

    override fun tokenRechazado() = expirar()

    private fun sesionGuardadaVigente(): Sesion? {
        val guardada = almacen.cargar() ?: return null
        if (guardada.vigenteEn(reloj.now())) return guardada
        // Venció mientras la app estaba cerrada: se borra y se avisa en el login
        almacen.borrar()
        vencio = true
        return null
    }
}
