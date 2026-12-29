package ar.edu.um.prog2.yanez.turnos.data.cuenta

import ar.edu.um.prog2.yanez.turnos.session.Sesion
import kotlinx.coroutines.CompletableDeferred

// API de cuenta falsa para las pruebas de los ViewModels: devuelve lo que se le diga y anota lo que recibió.
// Con espera se puede dejar un pedido sin terminar, para ver el estado mientras se envía.
class CuentaApiFalsa(
    var resultado: Result<Sesion>,
    var cuenta: Result<Cuenta> = Result.failure(IllegalStateException("sin cuenta"))
) : CuentaApi {

    val registros = mutableListOf<DatosRegistro>()
    val ingresos = mutableListOf<Pair<String, String>>()
    var espera: CompletableDeferred<Unit>? = null

    override suspend fun registrar(datos: DatosRegistro): Sesion {
        registros += datos
        espera?.await()
        return resultado.getOrThrow()
    }

    override suspend fun iniciarSesion(usuario: String, contrasenia: String): Sesion {
        ingresos += usuario to contrasenia
        espera?.await()
        return resultado.getOrThrow()
    }

    override suspend fun consultar(): Cuenta = cuenta.getOrThrow()
}
