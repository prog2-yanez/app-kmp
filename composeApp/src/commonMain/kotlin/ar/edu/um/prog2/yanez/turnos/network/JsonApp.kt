package ar.edu.um.prog2.yanez.turnos.network

import kotlinx.serialization.json.Json

// Un único formato de JSON para toda la app
object JsonApp {

    // Un campo nuevo en la respuesta de un servicio no rompe la app: se ignora
    val json: Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }
}
