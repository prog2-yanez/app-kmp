package ar.edu.um.prog2.yanez.turnos.network

// Todo lo que puede salir mal al hablar con un servicio. Las pantallas deciden por el tipo y por el código,
// nunca por el texto.
sealed class ErrorApi(mensaje: String, causa: Throwable? = null) : RuntimeException(mensaje, causa) {

    // El servicio respondió con un error. codigo y detalle son null si la respuesta no trajo un ProblemDetail.
    class ErrorDelServicio(val status: Int, val codigo: String?, val detalle: String?) :
        ErrorApi("HTTP $status ${codigo.orEmpty()}".trim())

    // No se pudo llegar al servicio: sin red, servicio apagado o dirección equivocada
    class SinConexion(causa: Throwable) : ErrorApi("Sin conexión con el servicio", causa)

    // Se llegó al servicio pero no respondió a tiempo
    class SinRespuesta(causa: Throwable) : ErrorApi("El servicio no respondió a tiempo", causa)
}
