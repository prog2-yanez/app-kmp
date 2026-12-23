package ar.edu.um.prog2.yanez.turnos.network

// De dónde sale el token del usuario. El cliente lo pide en cada pedido, así siempre usa el de la sesión actual.
fun interface FuenteDeToken {
    // null si no hay sesión
    fun token(): String?
}
