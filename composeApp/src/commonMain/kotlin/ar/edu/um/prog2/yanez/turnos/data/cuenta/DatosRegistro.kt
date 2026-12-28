package ar.edu.um.prog2.yanez.turnos.data.cuenta

// Lo que completa la persona para crear su cuenta
class DatosRegistro(
    val login: String,
    val contrasenia: String,
    val nombre: String,
    val apellido: String,
    val email: String
) {

    // La contraseña nunca aparece si este objeto termina en un log
    override fun toString(): String = "DatosRegistro(login=$login, email=$email)"
}
