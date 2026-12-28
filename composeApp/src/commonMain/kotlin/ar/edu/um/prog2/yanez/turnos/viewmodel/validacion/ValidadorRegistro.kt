package ar.edu.um.prog2.yanez.turnos.viewmodel.validacion

import ar.edu.um.prog2.yanez.turnos.data.cuenta.DatosRegistro

// Las mismas reglas que aplica turnos al registrar. Validar antes evita un pedido que se sabe que va a fallar;
// si igual el servicio rechaza algo, se muestra su mensaje.
class ValidadorRegistro {

    // Devuelve el error de cada campo que no cumple; vacío si todo está bien
    fun validar(datos: DatosRegistro): Map<Campo, String> {
        val errores = mutableMapOf<Campo, String>()
        validarLogin(datos.login)?.let { errores[Campo.LOGIN] = it }
        validarContrasenia(datos.contrasenia)?.let { errores[Campo.CONTRASENIA] = it }
        validarNombre(datos.nombre)?.let { errores[Campo.NOMBRE] = it }
        validarNombre(datos.apellido)?.let { errores[Campo.APELLIDO] = it }
        validarEmail(datos.email)?.let { errores[Campo.EMAIL] = it }
        return errores
    }

    private fun validarLogin(login: String): String? = when {
        login.isBlank() -> OBLIGATORIO
        login.length > LOGIN_MAXIMO -> "Puede tener hasta $LOGIN_MAXIMO caracteres"
        !FORMATO_LOGIN.matches(login) -> "Solo puede tener letras, números y _.@-"
        else -> null
    }

    private fun validarContrasenia(contrasenia: String): String? =
        if (contrasenia.length !in CONTRASENIA_MINIMA..CONTRASENIA_MAXIMA) {
            "Tiene que tener entre $CONTRASENIA_MINIMA y $CONTRASENIA_MAXIMA caracteres"
        } else {
            null
        }

    // Los espacios de los extremos no cuentan, como en turnos
    private fun validarNombre(texto: String): String? {
        val limpio = texto.trim()
        return when {
            limpio.isEmpty() -> OBLIGATORIO
            limpio.length !in NOMBRE_MINIMO..NOMBRE_MAXIMO ->
                "Tiene que tener entre $NOMBRE_MINIMO y $NOMBRE_MAXIMO caracteres"
            else -> null
        }
    }

    private fun validarEmail(email: String): String? = when {
        email.isBlank() -> OBLIGATORIO
        email.length !in EMAIL_MINIMO..EMAIL_MAXIMO -> "Tiene que tener entre $EMAIL_MINIMO y $EMAIL_MAXIMO caracteres"
        !FORMATO_EMAIL.matches(email) -> "Tiene que ser un email válido"
        else -> null
    }

    private companion object {
        const val OBLIGATORIO = "Es obligatorio"
        const val LOGIN_MAXIMO = 50
        const val CONTRASENIA_MINIMA = 4
        const val CONTRASENIA_MAXIMA = 100
        const val NOMBRE_MINIMO = 2
        const val NOMBRE_MAXIMO = 50
        const val EMAIL_MINIMO = 5
        const val EMAIL_MAXIMO = 254
        val FORMATO_LOGIN = Regex("^[_.@A-Za-z0-9-]+$")
        val FORMATO_EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    }
}
