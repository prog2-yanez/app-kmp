package ar.edu.um.prog2.yanez.turnos.viewmodel

import ar.edu.um.prog2.yanez.turnos.data.cuenta.Cuenta
import ar.edu.um.prog2.yanez.turnos.data.cuenta.CuentaApiFalsa
import ar.edu.um.prog2.yanez.turnos.network.ErrorApi
import ar.edu.um.prog2.yanez.turnos.network.MensajesDeError
import ar.edu.um.prog2.yanez.turnos.session.AlmacenSesionEnMemoria
import ar.edu.um.prog2.yanez.turnos.session.GestorSesion
import ar.edu.um.prog2.yanez.turnos.session.RelojFijo
import ar.edu.um.prog2.yanez.turnos.session.Sesion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class InicioViewModelTest {

    private val ahora = Instant.parse("2026-12-24T12:00:00Z")
    private val vigente = Sesion("token", ahora + 1.hours)
    private val almacen = AlmacenSesionEnMemoria(vigente)
    private val sesion = GestorSesion(almacen, RelojFijo(ahora))
    private val api = CuentaApiFalsa(Result.success(vigente))

    @BeforeTest
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun limpiar() = Dispatchers.resetMain()

    @Test
    fun alAbrirMuestraElNombreDeLaCuenta() {
        api.cuenta = Result.success(Cuenta(7, "ana", "Ana", "Prueba", "ana@ejemplo.com"))

        val vm = InicioViewModel(api, sesion, MensajesDeError())

        assertFalse(vm.estado.value.cargando)
        assertEquals("Ana", vm.estado.value.nombre)
        assertNull(vm.estado.value.error)
    }

    @Test
    fun siNoPuedeTraerLaCuentaMuestraElErrorYPermiteReintentar() {
        api.cuenta = Result.failure(ErrorApi.SinConexion(RuntimeException()))
        val vm = InicioViewModel(api, sesion, MensajesDeError())
        assertEquals(MensajesDeError.SIN_CONEXION, vm.estado.value.error)

        api.cuenta = Result.success(Cuenta(7, "ana", "Ana", "Prueba", "ana@ejemplo.com"))
        vm.reintentar()

        assertEquals("Ana", vm.estado.value.nombre)
        assertNull(vm.estado.value.error)
    }

    @Test
    fun cerrarSesionBorraLaSesionGuardada() {
        val vm = InicioViewModel(api, sesion, MensajesDeError())

        vm.cerrarSesion()

        assertNull(sesion.sesion.value)
        assertNull(almacen.guardada)
        assertFalse(sesion.vencio)
    }
}
