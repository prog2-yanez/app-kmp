package ar.edu.um.prog2.yanez.turnos.session

// Almacén falso para las pruebas: guarda en memoria y deja ver qué quedó guardado
class AlmacenSesionEnMemoria(var guardada: Sesion? = null) : AlmacenSesion {

    override fun cargar(): Sesion? = guardada

    override fun guardar(sesion: Sesion) {
        guardada = sesion
    }

    override fun borrar() {
        guardada = null
    }
}
