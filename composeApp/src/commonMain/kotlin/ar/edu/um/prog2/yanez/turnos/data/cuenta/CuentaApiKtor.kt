package ar.edu.um.prog2.yanez.turnos.data.cuenta

import ar.edu.um.prog2.yanez.turnos.config.ConfiguracionServicios
import ar.edu.um.prog2.yanez.turnos.session.Sesion
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Instant

// Habla con /api/v1/cuenta de turnos
class CuentaApiKtor(private val http: HttpClient, configuracion: ConfiguracionServicios) : CuentaApi {

    private val base = "${configuracion.turnosUrl}/api/v1/cuenta"

    override suspend fun registrar(datos: DatosRegistro): Sesion {
        val pedido = RegistroRequest(datos.login, datos.contrasenia, datos.nombre, datos.apellido, datos.email)
        return http.post("$base/registro") {
            contentType(ContentType.Application.Json)
            setBody(pedido)
        }.body<TokenResponse>().aSesion()
    }

    override suspend fun iniciarSesion(usuario: String, contrasenia: String): Sesion =
        http.post("$base/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequest(usuario, contrasenia))
        }.body<TokenResponse>().aSesion()

    override suspend fun consultar(): Cuenta = http.get(base).body<CuentaResponse>().aCuenta()
}

// Nombres de los campos tal como los espera turnos (los mismos que JHipster)
@Serializable
private class RegistroRequest(
    val login: String,
    val password: String,
    val firstName: String,
    val lastName: String,
    val email: String
)

@Serializable
private class LoginRequest(val username: String, val password: String)

@Serializable
private class TokenResponse(@SerialName("id_token") val idToken: String, val venceEn: String) {

    fun aSesion(): Sesion = Sesion(idToken, Instant.parse(venceEn))
}

@Serializable
private class CuentaResponse(
    val id: Long,
    val login: String,
    val firstName: String? = null,
    val lastName: String? = null,
    val email: String
) {

    fun aCuenta(): Cuenta = Cuenta(id, login, firstName.orEmpty(), lastName.orEmpty(), email)
}
