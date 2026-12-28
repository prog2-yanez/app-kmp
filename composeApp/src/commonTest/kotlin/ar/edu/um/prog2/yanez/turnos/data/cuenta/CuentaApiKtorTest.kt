package ar.edu.um.prog2.yanez.turnos.data.cuenta

import ar.edu.um.prog2.yanez.turnos.config.ConfiguracionServicios
import ar.edu.um.prog2.yanez.turnos.network.ClienteHttp
import ar.edu.um.prog2.yanez.turnos.network.ErrorApi
import ar.edu.um.prog2.yanez.turnos.network.JsonApp
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Instant

class CuentaApiKtorTest {

    private val pedidos = mutableListOf<HttpRequestData>()

    private fun api(respuesta: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData): CuentaApi {
        val http = ClienteHttp { null }.crear(MockEngine { pedido ->
            pedidos += pedido
            respuesta(pedido)
        })
        return CuentaApiKtor(http, ConfiguracionServicios("http://catalogo:8080", "http://turnos:8081"))
    }

    @Test
    fun registrarMandaLosDatosConLosNombresDeTurnosYDevuelveLaSesion() = runTest {
        val api = api { respond(TOKEN, HttpStatusCode.Created, JSON) }

        val sesion = api.registrar(DatosRegistro("ana", "secreta1", "Ana", "Prueba", "ana@ejemplo.com"))

        val pedido = pedidos.single()
        assertEquals(HttpMethod.Post, pedido.method)
        assertEquals("http://turnos:8081/api/v1/cuenta/registro", pedido.url.toString())
        val cuerpo = cuerpo(pedido)
        assertEquals("ana", cuerpo["login"]?.jsonPrimitive?.content)
        assertEquals("secreta1", cuerpo["password"]?.jsonPrimitive?.content)
        assertEquals("Ana", cuerpo["firstName"]?.jsonPrimitive?.content)
        assertEquals("Prueba", cuerpo["lastName"]?.jsonPrimitive?.content)
        assertEquals("ana@ejemplo.com", cuerpo["email"]?.jsonPrimitive?.content)
        assertEquals("token-de-prueba", sesion.token)
        assertEquals(Instant.parse("2026-12-24T13:00:00Z"), sesion.venceEn)
    }

    @Test
    fun iniciarSesionMandaUsuarioYContrasenia() = runTest {
        val api = api { respond(TOKEN, HttpStatusCode.OK, JSON) }

        val sesion = api.iniciarSesion("ana", "secreta1")

        val pedido = pedidos.single()
        assertEquals("http://turnos:8081/api/v1/cuenta/login", pedido.url.toString())
        assertEquals("ana", cuerpo(pedido)["username"]?.jsonPrimitive?.content)
        assertEquals("secreta1", cuerpo(pedido)["password"]?.jsonPrimitive?.content)
        assertEquals("token-de-prueba", sesion.token)
    }

    @Test
    fun consultarDevuelveLaCuentaDelUsuario() = runTest {
        val api = api {
            respond(
                """{"id":7,"login":"ana","firstName":"Ana","lastName":"Prueba","email":"ana@ejemplo.com",""" +
                    """"langKey":"es","activated":true,"authorities":["ROLE_USER"]}""",
                HttpStatusCode.OK,
                JSON
            )
        }

        val cuenta = api.consultar()

        assertEquals(HttpMethod.Get, pedidos.single().method)
        assertEquals("http://turnos:8081/api/v1/cuenta", pedidos.single().url.toString())
        assertEquals(7L, cuenta.id)
        assertEquals("Ana", cuenta.nombre)
        assertEquals("Prueba", cuenta.apellido)
    }

    @Test
    fun unLoginRepetidoLlegaComoErrorDelServicio() = runTest {
        val api = api {
            respond(
                """{"type":"urn:turnos:error:login-repetido","status":409,"detail":"Ya existe una cuenta con el login ana"}""",
                HttpStatusCode.Conflict,
                PROBLEM_JSON
            )
        }

        val error = assertFailsWith<ErrorApi.ErrorDelServicio> {
            api.registrar(DatosRegistro("ana", "secreta1", "Ana", "Prueba", "ana@ejemplo.com"))
        }

        assertEquals("login-repetido", error.codigo)
    }

    @Test
    fun laContraseniaNoApareceEnElTextoDeLosDatos() {
        val datos = DatosRegistro("ana", "secreta1", "Ana", "Prueba", "ana@ejemplo.com")

        assertEquals(false, datos.toString().contains("secreta1"))
    }

    private fun cuerpo(pedido: HttpRequestData): JsonObject =
        JsonApp.json.parseToJsonElement((pedido.body as TextContent).text).jsonObject

    private companion object {
        const val TOKEN = """{"id_token":"token-de-prueba","venceEn":"2026-12-24T13:00:00Z"}"""
        val JSON = headersOf(HttpHeaders.ContentType, "application/json")
        val PROBLEM_JSON = headersOf(HttpHeaders.ContentType, "application/problem+json")
    }
}
