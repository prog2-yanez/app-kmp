package ar.edu.um.prog2.yanez.turnos.viewmodel

import ar.edu.um.prog2.yanez.turnos.data.cuenta.CuentaApiFalsa
import ar.edu.um.prog2.yanez.turnos.network.ErrorApi
import ar.edu.um.prog2.yanez.turnos.network.MensajesDeError
import ar.edu.um.prog2.yanez.turnos.session.AlmacenSesionEnMemoria
import ar.edu.um.prog2.yanez.turnos.session.GestorSesion
import ar.edu.um.prog2.yanez.turnos.session.RelojFijo
import ar.edu.um.prog2.yanez.turnos.session.Sesion
import kotlinx.coroutines.CompletableDeferred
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
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val ahora = Instant.parse("2026-12-24T12:00:00Z")
    private val nueva = Sesion("token-nuevo", ahora + 1.hours)
    private val api = CuentaApiFalsa(Result.success(nueva))

    @BeforeTest
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun limpiar() = Dispatchers.resetMain()

    private fun gestor(almacen: AlmacenSesionEnMemoria = AlmacenSesionEnMemoria()) = GestorSesion(almacen, RelojFijo(ahora))

    @Test
    fun conUsuarioYContraseniaIniciaLaSesionYBorraLaContrasenia() {
        val sesion = gestor()
        val vm = LoginViewModel(api, sesion, MensajesDeError())

        vm.cambiarUsuario("  ana ")
        vm.cambiarContrasenia("secreta1")
        vm.ingresar()

        assertEquals(listOf("ana" to "secreta1"), api.ingresos)
        assertSame(nueva, sesion.sesion.value)
        assertEquals("", vm.estado.value.contrasenia)
        assertFalse(vm.estado.value.enviando)
        assertNull(vm.estado.value.error)
    }

    @Test
    fun sinUsuarioOContraseniaNoEnvia() {
        val vm = LoginViewModel(api, gestor(), MensajesDeError())

        vm.cambiarUsuario("ana")
        vm.ingresar()

        assertTrue(api.ingresos.isEmpty())
        assertEquals(LoginViewModel.FALTAN_DATOS, vm.estado.value.error)
    }

    @Test
    fun unaContraseniaEquivocadaMuestraElMensajeDelServicio() {
        api.resultado = Result.failure(
            ErrorApi.ErrorDelServicio(401, "credenciales-invalidas", "Usuario o contraseña incorrectos")
        )
        val sesion = gestor()
        val vm = LoginViewModel(api, sesion, MensajesDeError())

        vm.cambiarUsuario("ana")
        vm.cambiarContrasenia("otra")
        vm.ingresar()

        assertEquals("Usuario o contraseña incorrectos", vm.estado.value.error)
        assertNull(sesion.sesion.value)
        assertFalse(vm.estado.value.enviando)
    }

    @Test
    fun sinConexionMuestraSuMensaje() {
        api.resultado = Result.failure(ErrorApi.SinConexion(RuntimeException()))
        val vm = LoginViewModel(api, gestor(), MensajesDeError())

        vm.cambiarUsuario("ana")
        vm.cambiarContrasenia("secreta1")
        vm.ingresar()

        assertEquals(MensajesDeError.SIN_CONEXION, vm.estado.value.error)
    }

    @Test
    fun mientrasEnviaNoMandaOtroPedido() {
        val espera = CompletableDeferred<Unit>()
        api.espera = espera
        val vm = LoginViewModel(api, gestor(), MensajesDeError())
        vm.cambiarUsuario("ana")
        vm.cambiarContrasenia("secreta1")

        vm.ingresar()
        assertTrue(vm.estado.value.enviando)
        vm.ingresar()
        espera.complete(Unit)

        assertEquals(1, api.ingresos.size)
        assertFalse(vm.estado.value.enviando)
    }

    @Test
    fun siLaSesionAnteriorVencioMuestraElAviso() {
        val sesion = gestor(AlmacenSesionEnMemoria(Sesion("token-viejo", ahora - 1.minutes)))

        val vm = LoginViewModel(api, sesion, MensajesDeError())

        assertEquals(LoginViewModel.SESION_VENCIDA, vm.estado.value.aviso)
    }

    @Test
    fun alEscribirSeBorraElErrorAnterior() {
        val vm = LoginViewModel(api, gestor(), MensajesDeError())
        vm.ingresar()

        vm.cambiarUsuario("a")

        assertNull(vm.estado.value.error)
    }
}
