package ar.edu.um.prog2.yanez.turnos.session

// Dónde queda guardada la sesión entre una apertura de la app y la siguiente
interface AlmacenSesion {

    // null si no hay una sesión guardada o no se pudo leer
    fun cargar(): Sesion?

    fun guardar(sesion: Sesion)

    fun borrar()
}
