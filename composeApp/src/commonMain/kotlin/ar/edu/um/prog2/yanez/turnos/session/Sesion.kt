package ar.edu.um.prog2.yanez.turnos.session

import kotlin.time.Instant

// El token que emitió turnos y hasta cuándo vale
class Sesion(val token: String, val venceEn: Instant) {

    fun vigenteEn(momento: Instant): Boolean = momento < venceEn

    // El token nunca aparece si este objeto termina en un log
    override fun toString(): String = "Sesion(venceEn=$venceEn)"
}
