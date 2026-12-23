package ar.edu.um.prog2.yanez.turnos.network

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ProblemDetailTest {

    @Test
    fun elCodigoEsLaUltimaParteDelType() {
        assertEquals("profesional-no-encontrado", ProblemDetail(type = "urn:catalogo:error:profesional-no-encontrado").codigo())
    }

    @Test
    fun sinTypeOConUnTypeQueNoEsUrnNoHayCodigo() {
        assertNull(ProblemDetail().codigo())
        assertNull(ProblemDetail(type = "about:blank").codigo())
        assertNull(ProblemDetail(type = "urn:turnos:error:").codigo())
    }
}
