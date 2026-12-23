package ar.edu.um.prog2.yanez.turnos.config

// Direcciones base de los dos servicios. Se guardan sin la barra final, así las rutas se arman con "$url/api/...".
class ConfiguracionServicios(catalogoUrl: String, turnosUrl: String) {

    val catalogoUrl: String = normalizar("catalogoUrl", catalogoUrl)
    val turnosUrl: String = normalizar("turnosUrl", turnosUrl)

    private companion object {
        fun normalizar(nombre: String, url: String): String {
            val limpia = url.trim().trimEnd('/')
            require(limpia.startsWith("http://") || limpia.startsWith("https://")) {
                "$nombre tiene que empezar con http:// o https://"
            }
            return limpia
        }
    }
}
