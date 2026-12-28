package ar.edu.um.prog2.yanez.turnos.session

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class GestorSesionTest {

    private val ahora = Instant.parse("2026-12-24T12:00:00Z")
    private val reloj = RelojFijo(ahora)
    private val vigente = Sesion("token-vigente", ahora + 1.hours)

    @Test
    fun sinSesionGuardadaNoHaySesion() {
        val gestor = GestorSesion(AlmacenSesionEnMemoria(), reloj)

        assertNull(gestor.sesion.value)
        assertNull(gestor.token())
        assertFalse(gestor.vencio)
    }

    @Test
    fun alAbrirRecuperaUnaSesionGuardadaVigente() {
        val gestor = GestorSesion(AlmacenSesionEnMemoria(vigente), reloj)

        assertSame(vigente, gestor.sesion.value)
        assertEquals("token-vigente", gestor.token())
    }

    @Test
    fun alAbrirUnaSesionVencidaSeBorraYSeAvisa() {
        val almacen = AlmacenSesionEnMemoria(Sesion("token-viejo", ahora - 1.minutes))

        val gestor = GestorSesion(almacen, reloj)

        assertNull(gestor.sesion.value)
        assertNull(almacen.guardada)
        assertTrue(gestor.vencio)
    }

    @Test
    fun iniciarGuardaLaSesionYQuitaElAvisoDeVencimiento() {
        val almacen = AlmacenSesionEnMemoria(Sesion("token-viejo", ahora - 1.minutes))
        val gestor = GestorSesion(almacen, reloj)

        gestor.iniciar(vigente)

        assertSame(vigente, gestor.sesion.value)
        assertSame(vigente, almacen.guardada)
        assertFalse(gestor.vencio)
    }

    @Test
    fun cerrarBorraLaSesionSinAvisoDeVencimiento() {
        val almacen = AlmacenSesionEnMemoria(vigente)
        val gestor = GestorSesion(almacen, reloj)

        gestor.cerrar()

        assertNull(gestor.sesion.value)
        assertNull(almacen.guardada)
        assertFalse(gestor.vencio)
    }

    @Test
    fun unTokenRechazadoCierraLaSesionConAviso() {
        val almacen = AlmacenSesionEnMemoria(vigente)
        val gestor = GestorSesion(almacen, reloj)

        gestor.tokenRechazado()

        assertNull(gestor.sesion.value)
        assertNull(almacen.guardada)
        assertTrue(gestor.vencio)
    }

    @Test
    fun siLaSesionVenceMientrasSeUsaNoSeEntregaElToken() {
        val gestor = GestorSesion(AlmacenSesionEnMemoria(vigente), reloj)

        reloj.ahora = vigente.venceEn

        assertNull(gestor.token())
        assertNull(gestor.sesion.value)
        assertTrue(gestor.vencio)
    }

    @Test
    fun elTokenNoApareceEnElTextoDeLaSesion() {
        assertFalse(vigente.toString().contains("token-vigente"))
    }
}
