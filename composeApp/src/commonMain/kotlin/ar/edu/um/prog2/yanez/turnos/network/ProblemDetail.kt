package ar.edu.um.prog2.yanez.turnos.network

import kotlinx.serialization.Serializable

// Cuerpo de error de los servicios (application/problem+json), por ejemplo:
// {"type": "urn:turnos:error:turno-ocupado", "status": 409, "detail": "Ese turno ya no está libre; elegí otro"}
@Serializable
data class ProblemDetail(
    val type: String? = null,
    val title: String? = null,
    val status: Int? = null,
    val detail: String? = null
) {

    // El código es la última parte del type: "urn:turnos:error:turno-ocupado" da "turno-ocupado"
    fun codigo(): String? =
        type?.takeIf { it.startsWith(PREFIJO_URN) }?.substringAfterLast(':')?.takeIf { it.isNotBlank() }

    // No puede ser privado: la serialización genera serializer() en este companion
    companion object {
        private const val PREFIJO_URN = "urn:"
    }
}
