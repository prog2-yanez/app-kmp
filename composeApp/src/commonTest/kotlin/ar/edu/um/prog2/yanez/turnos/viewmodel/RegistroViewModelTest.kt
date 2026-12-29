package ar.edu.um.prog2.yanez.turnos.viewmodel

import ar.edu.um.prog2.yanez.turnos.data.cuenta.CuentaApiFalsa
import ar.edu.um.prog2.yanez.turnos.network.ErrorApi
import ar.edu.um.prog2.yanez.turnos.network.MensajesDeError
import ar.edu.um.prog2.yanez.turnos.session.AlmacenSesionEnMemoria
import ar.edu.um.prog2.yanez.turnos.session.GestorSesion
import ar.edu.um.prog2.yanez.turnos.session.RelojFijo
import ar.edu.um.prog2.yanez.turnos.session.Sesion
import ar.edu.um.prog2.yanez.turnos.viewmodel.validacion.Campo
import ar.edu.um.prog2.yanez.turnos.viewmodel.validacion.ValidadorRegistro
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class RegistroViewModelTest {

    private val ahora = Instant.parse("2026-12-24T12:00:00Z")
    private val nueva = Sesion("token-nuevo", ahora + 1.hours)
    private val api = CuentaApiFalsa(Result.success(nueva))
    private val sesion = GestorSesion(AlmacenSesionEnMemoria(), RelojFijo(ahora))
    private val vm = RegistroViewModel(api, sesion, MensajesDeError(), ValidadorRegistro())

    @BeforeTest
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun limpiar() = Dispatchers.resetMain()

    private fun completar() {
        vm.cambiar(Campo.LOGIN, " ana ")
        vm.cambiar(Campo.CONTRASENIA, "secreta1")
        vm.cambiar(Campo.NOMBRE, " Ana ")
        vm.cambiar(Campo.APELLIDO, "Prueba")
        vm.cambiar(Campo.EMAIL, "ana@ejemplo.com")
    }

    @Test
    fun conDatosValidosRegistraEIniciaLaSesion() {
        completar()

        vm.registrarse()

        val datos = api.registros.single()
        assertEquals("ana", datos.login)
        assertEquals("Ana", datos.nombre)
        assertSame(nueva, sesion.sesion.value)
        assertEquals("", vm.estado.value.contrasenia)
    }

    @Test
    fun conCamposInvalidosMarcaCadaUnoYNoEnvia() {
        vm.cambiar(Campo.LOGIN, "ana")
        vm.cambiar(Campo.NOMBRE, "A")

        vm.registrarse()

        assertTrue(api.registros.isEmpty())
        val errores = vm.estado.value.errores
        assertEquals(setOf(Campo.CONTRASENIA, Campo.NOMBRE, Campo.APELLIDO, Campo.EMAIL), errores.keys)
    }

    @Test
    fun alCorregirUnCampoSeLeQuitaSuError() {
        vm.registrarse()

        vm.cambiar(Campo.EMAIL, "ana@ejemplo.com")

        assertNull(vm.estado.value.errores[Campo.EMAIL])
        assertTrue(vm.estado.value.errores.containsKey(Campo.LOGIN))
    }

    @Test
    fun unLoginRepetidoMuestraElMensajeDelServicio() {
        api.resultado = Result.failure(
            ErrorApi.ErrorDelServicio(409, "login-repetido", "Ya existe una cuenta con el login ana")
        )
        completar()

        vm.registrarse()

        assertEquals("Ya existe una cuenta con el login ana", vm.estado.value.error)
        assertNull(sesion.sesion.value)
    }
}
