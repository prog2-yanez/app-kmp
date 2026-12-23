package ar.edu.um.prog2.yanez.turnos.config

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ConfiguracionServiciosTest {

    @Test
    fun guardaLasUrlsSinLaBarraFinal() {
        val configuracion = ConfiguracionServicios("http://10.0.2.2:8080/", " https://turnos.ejemplo.test// ")

        assertEquals("http://10.0.2.2:8080", configuracion.catalogoUrl)
        assertEquals("https://turnos.ejemplo.test", configuracion.turnosUrl)
    }

    @Test
    fun unaUrlSinHttpNoSeAcepta() {
        val error = assertFailsWith<IllegalArgumentException> {
            ConfiguracionServicios("10.0.2.2:8080", "http://10.0.2.2:8081")
        }

        assertEquals("catalogoUrl tiene que empezar con http:// o https://", error.message)
    }

    @Test
    fun unaUrlVaciaNoSeAcepta() {
        assertFailsWith<IllegalArgumentException> {
            ConfiguracionServicios("http://10.0.2.2:8080", "  ")
        }
    }
}
