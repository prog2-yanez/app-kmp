package ar.edu.um.prog2.yanez.turnos.data.cuenta

import ar.edu.um.prog2.yanez.turnos.session.Sesion

// Las operaciones de cuenta de turnos. Las pantallas dependen de esta interfaz, no de cómo se hace el pedido.
// Si algo sale mal, lanzan un ErrorApi.
interface CuentaApi {

    // Crea la cuenta y devuelve la sesión ya iniciada
    suspend fun registrar(datos: DatosRegistro): Sesion

    suspend fun iniciarSesion(usuario: String, contrasenia: String): Sesion

    // La cuenta del usuario de la sesión actual
    suspend fun consultar(): Cuenta
}
