package ar.edu.um.prog2.yanez.turnos.network

import kotlin.test.Test
import kotlin.test.assertEquals

class MensajesDeErrorTest {

    private val mensajes = MensajesDeError()

    @Test
    fun usaElDetalleQueMandaElServicio() {
        val error = ErrorApi.ErrorDelServicio(409, "turno-ocupado", "Ese turno ya no está libre; elegí otro")

        assertEquals("Ese turno ya no está libre; elegí otro", mensajes.para(error))
    }

    @Test
    fun sinDetalleUsaUnTextoSegunElStatus() {
        assertEquals(MensajesDeError.SESION_INVALIDA, mensajes.para(ErrorApi.ErrorDelServicio(401, null, null)))
        assertEquals(MensajesDeError.SIN_PERMISO, mensajes.para(ErrorApi.ErrorDelServicio(403, null, " ")))
        assertEquals(MensajesDeError.NO_ENCONTRADO, mensajes.para(ErrorApi.ErrorDelServicio(404, null, null)))
        assertEquals(MensajesDeError.SERVICIO_NO_DISPONIBLE, mensajes.para(ErrorApi.ErrorDelServicio(503, null, null)))
        assertEquals(
            "No se pudo completar el pedido (HTTP 418). Probá de nuevo.",
            mensajes.para(ErrorApi.ErrorDelServicio(418, null, null))
        )
    }

    @Test
    fun losErroresDeRedTienenSuPropioTexto() {
        assertEquals(MensajesDeError.SIN_CONEXION, mensajes.para(ErrorApi.SinConexion(RuntimeException())))
        assertEquals(MensajesDeError.SIN_RESPUESTA, mensajes.para(ErrorApi.SinRespuesta(RuntimeException())))
    }

    @Test
    fun unErrorQueNoEsDeLaApiTieneUnTextoGenerico() {
        assertEquals(MensajesDeError.INESPERADO, mensajes.para(IllegalStateException("interno")))
    }
}
