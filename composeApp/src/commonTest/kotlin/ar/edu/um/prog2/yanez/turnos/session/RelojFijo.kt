package ar.edu.um.prog2.yanez.turnos.session

import kotlin.time.Clock
import kotlin.time.Instant

// Reloj para las pruebas: marca la hora que se le diga
class RelojFijo(var ahora: Instant) : Clock {

    override fun now(): Instant = ahora
}
