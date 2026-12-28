package ar.edu.um.prog2.yanez.turnos.viewmodel.validacion

import ar.edu.um.prog2.yanez.turnos.data.cuenta.DatosRegistro
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ValidadorRegistroTest {

    private val validador = ValidadorRegistro()

    private fun datos(
        login: String = "ana",
        contrasenia: String = "secreta1",
        nombre: String = "Ana",
        apellido: String = "Prueba",
        email: String = "ana@ejemplo.com"
    ) = DatosRegistro(login, contrasenia, nombre, apellido, email)

    @Test
    fun datosValidosNoTienenErrores() {
        assertTrue(validador.validar(datos()).isEmpty())
    }

    @Test
    fun elLoginSoloAceptaLetrasNumerosYAlgunosSimbolos() {
        assertEquals("Solo puede tener letras, números y _.@-", validador.validar(datos(login = "ana perez"))[Campo.LOGIN])
        assertTrue(validador.validar(datos(login = "ana.perez_1@um-2")).isEmpty())
        assertEquals("Puede tener hasta 50 caracteres", validador.validar(datos(login = "a".repeat(51)))[Campo.LOGIN])
    }

    @Test
    fun laContraseniaTieneEntre4Y100Caracteres() {
        assertTrue(validador.validar(datos(contrasenia = "abc")).containsKey(Campo.CONTRASENIA))
        assertTrue(validador.validar(datos(contrasenia = "abcd")).isEmpty())
        assertTrue(validador.validar(datos(contrasenia = "a".repeat(101))).containsKey(Campo.CONTRASENIA))
    }

    @Test
    fun nombreYApellidoNoCuentanLosEspaciosDeLosExtremos() {
        assertEquals("Tiene que tener entre 2 y 50 caracteres", validador.validar(datos(nombre = " A "))[Campo.NOMBRE])
        assertEquals("Es obligatorio", validador.validar(datos(apellido = "   "))[Campo.APELLIDO])
    }

    @Test
    fun elEmailTieneQueSerValido() {
        assertEquals("Tiene que ser un email válido", validador.validar(datos(email = "ana@ejemplo"))[Campo.EMAIL])
        assertEquals("Es obligatorio", validador.validar(datos(email = ""))[Campo.EMAIL])
    }
}
