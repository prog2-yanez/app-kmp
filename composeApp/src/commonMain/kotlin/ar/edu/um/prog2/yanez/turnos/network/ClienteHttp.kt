package ar.edu.um.prog2.yanez.turnos.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.cio.CIO
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.bearerAuth
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.request
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.io.IOException

// Arma el cliente HTTP que usan las APIs de catálogo y de turnos
class ClienteHttp(private val fuenteDeToken: FuenteDeToken) {

    // El motor se reemplaza por uno falso en las pruebas
    fun crear(motor: HttpClientEngine = CIO.create()): HttpClient = HttpClient(motor) {
        install(ContentNegotiation) { json(JsonApp.json) }
        // Con un servicio colgado la app no se queda esperando para siempre
        install(HttpTimeout) {
            connectTimeoutMillis = TIEMPO_CONEXION_MS
            requestTimeoutMillis = TIEMPO_PEDIDO_MS
        }
        // Se evalúa en cada pedido: el token sale de la sesión del momento
        defaultRequest {
            fuenteDeToken.token()?.takeIf { it.isNotBlank() }?.let { bearerAuth(it) }
        }
        HttpResponseValidator {
            validateResponse { respuesta ->
                if (!respuesta.status.isSuccess()) throw errorDelServicio(respuesta)
            }
            handleResponseExceptionWithRequest { causa, _ -> throw traducir(causa) }
        }
    }

    private suspend fun errorDelServicio(respuesta: HttpResponse): ErrorApi.ErrorDelServicio {
        // Sin cuerpo, o con uno que no es un ProblemDetail, queda solo el status
        val problema = runCatching {
            JsonApp.json.decodeFromString(ProblemDetail.serializer(), respuesta.bodyAsText())
        }.getOrNull()
        val error = ErrorApi.ErrorDelServicio(respuesta.status.value, problema?.codigo(), problema?.detail)
        if (rechazaElToken(respuesta, error)) {
            fuenteDeToken.tokenRechazado()
        }
        return error
    }

    // Solo cuenta un 401 de token vencido o inválido en un pedido que llevaba token. Una contraseña equivocada
    // en el login (credenciales-invalidas) no tiene sesión que cerrar.
    private fun rechazaElToken(respuesta: HttpResponse, error: ErrorApi.ErrorDelServicio): Boolean =
        error.status == HttpStatusCode.Unauthorized.value &&
            error.codigo in CODIGOS_DE_TOKEN_RECHAZADO &&
            respuesta.request.headers.contains(HttpHeaders.Authorization)

    // Los errores de red se convierten en errores de la app; el resto sigue como está
    private fun traducir(causa: Throwable): Throwable = when (causa) {
        is ErrorApi -> causa
        is HttpRequestTimeoutException, is ConnectTimeoutException, is SocketTimeoutException ->
            ErrorApi.SinRespuesta(causa)
        is IOException -> ErrorApi.SinConexion(causa)
        else -> causa
    }

    companion object {
        const val TIEMPO_CONEXION_MS = 10_000L
        const val TIEMPO_PEDIDO_MS = 15_000L
        val CODIGOS_DE_TOKEN_RECHAZADO = setOf("token-invalido", "no-autenticado")
    }
}
