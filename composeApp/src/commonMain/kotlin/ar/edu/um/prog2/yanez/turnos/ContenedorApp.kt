package ar.edu.um.prog2.yanez.turnos

import androidx.compose.runtime.staticCompositionLocalOf
import ar.edu.um.prog2.yanez.turnos.config.ConfiguracionServicios
import ar.edu.um.prog2.yanez.turnos.data.cuenta.CuentaApi
import ar.edu.um.prog2.yanez.turnos.data.cuenta.CuentaApiKtor
import ar.edu.um.prog2.yanez.turnos.network.ClienteHttp
import ar.edu.um.prog2.yanez.turnos.network.MensajesDeError
import ar.edu.um.prog2.yanez.turnos.session.AlmacenSesion
import ar.edu.um.prog2.yanez.turnos.session.GestorSesion
import ar.edu.um.prog2.yanez.turnos.viewmodel.validacion.ValidadorRegistro
import kotlin.time.Clock

// Arma una sola vez las piezas que comparten las pantallas, a mano y sin librería de inyección.
// El orden importa: primero la sesión, porque el cliente HTTP le pide el token.
class ContenedorApp(configuracion: ConfiguracionServicios, almacen: AlmacenSesion) {

    val sesion = GestorSesion(almacen, Clock.System)
    val mensajes = MensajesDeError()
    val validadorRegistro = ValidadorRegistro()
    private val http = ClienteHttp(sesion).crear()
    val cuentaApi: CuentaApi = CuentaApiKtor(http, configuracion)
}

// Las pantallas lo toman de acá: Voyager guarda las pantallas, así que no pueden llevarlo como campo
val LocalContenedorApp = staticCompositionLocalOf<ContenedorApp> {
    error("ContenedorApp no está disponible: falta App.Content()")
}
