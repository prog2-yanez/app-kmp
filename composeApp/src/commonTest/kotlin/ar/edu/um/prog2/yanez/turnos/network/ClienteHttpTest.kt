package ar.edu.um.prog2.yanez.turnos.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull

class ClienteHttpTest {

    @Serializable
    data class Saludo(val texto: String)

    private val pedidos = mutableListOf<HttpRequestData>()
    private var rechazos = 0

    private fun cliente(
        token: String? = null,
        respuesta: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData
    ): HttpClient = ClienteHttp(object : FuenteDeToken {
        override fun token() = token
        override fun tokenRechazado() {
            rechazos++
        }
    }).crear(MockEngine { pedido ->
        pedidos += pedido
        respuesta(pedido)
    })

    @Test
    fun leeUnaRespuestaCorrecta() = runTest {
        val http = cliente {
            respond("""{"texto":"hola","campoNuevo":1}""", HttpStatusCode.OK, JSON)
        }

        assertEquals(Saludo("hola"), http.get("http://servicio/saludo").body<Saludo>())
    }

    @Test
    fun unProblemDetailDaElCodigoYElDetalleDelServicio() = runTest {
        val http = cliente {
            respond(
                """{"type":"urn:turnos:error:turno-ocupado","title":"Conflicto","status":409,""" +
                    """"detail":"Ese turno ya no está libre; elegí otro"}""",
                HttpStatusCode.Conflict,
                PROBLEM_JSON
            )
        }

        val error = assertFailsWith<ErrorApi.ErrorDelServicio> { http.get("http://servicio/reservas") }

        assertEquals(409, error.status)
        assertEquals("turno-ocupado", error.codigo)
        assertEquals("Ese turno ya no está libre; elegí otro", error.detalle)
    }

    @Test
    fun unErrorSinCuerpoDaSoloElStatus() = runTest {
        val http = cliente { respond("", HttpStatusCode.ServiceUnavailable) }

        val error = assertFailsWith<ErrorApi.ErrorDelServicio> { http.get("http://servicio/reservas") }

        assertEquals(503, error.status)
        assertNull(error.codigo)
        assertNull(error.detalle)
    }

    @Test
    fun conSesionMandaElTokenEnCadaPedido() = runTest {
        val http = cliente(token = "token-de-prueba") { respond("{}", HttpStatusCode.OK, JSON) }

        http.get("http://servicio/cuenta")

        assertEquals("Bearer token-de-prueba", pedidos.single().headers[HttpHeaders.Authorization])
    }

    @Test
    fun sinSesionNoMandaElEncabezadoDelToken() = runTest {
        val http = cliente(token = null) { respond("{}", HttpStatusCode.OK, JSON) }

        http.get("http://servicio/cuenta/login")

        assertFalse(pedidos.single().headers.contains(HttpHeaders.Authorization))
    }

    @Test
    fun siNoSePuedeLlegarAlServicioEsSinConexion() = runTest {
        val http = cliente { throw IOException("Connection refused") }

        assertFailsWith<ErrorApi.SinConexion> { http.get("http://servicio/cuenta") }
    }

    @Test
    fun siElServicioNoRespondeATiempoEsSinRespuesta() = runTest {
        val http = cliente { pedido -> throw HttpRequestTimeoutException(pedido.url.toString(), 15_000) }

        assertFailsWith<ErrorApi.SinRespuesta> { http.get("http://servicio/cuenta") }
    }

    @Test
    fun unTokenVencidoAvisaQueSeRechazoElToken() = runTest {
        val http = cliente(token = "token-vencido") {
            respond(problema(401, "token-invalido"), HttpStatusCode.Unauthorized, PROBLEM_JSON)
        }

        assertFailsWith<ErrorApi.ErrorDelServicio> { http.get("http://servicio/reservas") }

        assertEquals(1, rechazos)
    }

    @Test
    fun unaContraseniaEquivocadaNoCierraNingunaSesion() = runTest {
        val http = cliente(token = null) {
            respond(problema(401, "credenciales-invalidas"), HttpStatusCode.Unauthorized, PROBLEM_JSON)
        }

        assertFailsWith<ErrorApi.ErrorDelServicio> { http.get("http://servicio/cuenta/login") }

        assertEquals(0, rechazos)
    }

    @Test
    fun unPedidoSinTokenRechazadoNoCierraNingunaSesion() = runTest {
        val http = cliente(token = null) {
            respond(problema(401, "no-autenticado"), HttpStatusCode.Unauthorized, PROBLEM_JSON)
        }

        assertFailsWith<ErrorApi.ErrorDelServicio> { http.get("http://servicio/cuenta") }

        assertEquals(0, rechazos)
    }

    private fun problema(status: Int, codigo: String) =
        """{"type":"urn:turnos:error:$codigo","status":$status,"detail":"detalle"}"""

    private companion object {
        val JSON = headersOf(HttpHeaders.ContentType, "application/json")
        val PROBLEM_JSON = headersOf(HttpHeaders.ContentType, "application/problem+json")
    }
}
