package ar.edu.um.prog2.yanez.turnos.network

// Convierte un error en el texto que ve el usuario. Los servicios ya mandan el detalle en español; los textos
// propios son para cuando no hay respuesta o la respuesta no trae detalle.
class MensajesDeError {

    fun para(error: Throwable): String = when (error) {
        is ErrorApi.ErrorDelServicio -> error.detalle?.takeIf { it.isNotBlank() } ?: porStatus(error.status)
        is ErrorApi.SinConexion -> SIN_CONEXION
        is ErrorApi.SinRespuesta -> SIN_RESPUESTA
        else -> INESPERADO
    }

    private fun porStatus(status: Int): String = when (status) {
        401 -> SESION_INVALIDA
        403 -> SIN_PERMISO
        404 -> NO_ENCONTRADO
        in 500..599 -> SERVICIO_NO_DISPONIBLE
        else -> "No se pudo completar el pedido (HTTP $status). Probá de nuevo."
    }

    companion object {
        const val SIN_CONEXION = "No hay conexión con el servicio. Revisá tu conexión y probá de nuevo."
        const val SIN_RESPUESTA = "El servicio tardó demasiado en responder. Probá de nuevo."
        const val SESION_INVALIDA = "Tu sesión no es válida. Iniciá sesión de nuevo."
        const val SIN_PERMISO = "No tenés permiso para hacer esto."
        const val NO_ENCONTRADO = "No se encontró lo que buscabas."
        const val SERVICIO_NO_DISPONIBLE = "El servicio no está disponible en este momento. Probá de nuevo más tarde."
        const val INESPERADO = "Ocurrió un error inesperado. Probá de nuevo."
    }
}
