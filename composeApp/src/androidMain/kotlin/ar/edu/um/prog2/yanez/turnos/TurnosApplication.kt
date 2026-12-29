package ar.edu.um.prog2.yanez.turnos

import android.app.Application
import ar.edu.um.prog2.yanez.turnos.config.ConfiguracionServicios
import ar.edu.um.prog2.yanez.turnos.session.AlmacenSesionKeystore

// El contenedor vive lo que vive el proceso: al girar la pantalla se recrea la Activity, no la sesión
class TurnosApplication : Application() {

    val contenedor: ContenedorApp by lazy {
        ContenedorApp(
            ConfiguracionServicios(BuildConfig.CATALOGO_URL, BuildConfig.TURNOS_URL),
            AlmacenSesionKeystore(this)
        )
    }
}
