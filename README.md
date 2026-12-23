<!-- calidad:inicio -->
![Calidad](https://img.shields.io/badge/Calidad-sin%20c%C3%B3digo-lightgrey) ![Aprobar](https://img.shields.io/badge/Aprobar-no-red) ![Destacar](https://img.shields.io/badge/Destacar-no-lightgrey)

**Calidad (7 dimensiones):** sin código en `main` (no evaluable).
<!-- calidad:fin -->

# app-kmp

App Android de **Turnos**, hecha con Kotlin Multiplatform y Compose Multiplatform. Es el cliente de los dos servicios del proyecto: el de **catálogo** (profesionales y categorías) y el de **turnos** (cuentas, turnos libres y reservas). Nunca habla con la cátedra: todo pasa por esos servicios.

## Tecnologías

| Tecnología | Versión | Para qué |
|---|---|---|
| Kotlin Multiplatform | 2.2.20 | Lenguaje y código compartido en `commonMain` |
| Compose Multiplatform | 1.9.0 | Pantallas con Material 3 |
| Voyager | 1.1.0-beta03 | Navegación: cada pantalla es una clase `Screen` |
| Ktor (motor CIO) | 3.3.0 | Pedidos HTTP a los servicios |
| kotlinx.serialization | 1.9.0 | JSON de los pedidos y las respuestas |
| Android Gradle Plugin | 8.13.0 | Compilación Android (SDK 36, mínimo 24) |
| Kover | 0.9.1 | Cobertura de las pruebas |
| Gradle | 8.14.3 | Build, con el wrapper (`./gradlew`) |

Las versiones son las del ejemplo de la cátedra y están todas en `gradle/libs.versions.toml`.

## Requisitos

- JDK 21.
- Android SDK con la plataforma 36. Android Studio lo instala; por terminal, se indica su ubicación en `local.properties` (`sdk.dir=/ruta/al/Android/Sdk`) o con la variable `ANDROID_HOME`. `local.properties` no se versiona.
- Un emulador o un teléfono con Android 7.0 (API 24) o superior para ejecutar la app.
- No hace falta instalar Gradle: `./gradlew` descarga la versión correcta. En Windows se usa `gradlew.bat`.

## Configuración

La app usa dos servicios. Sus direcciones están en `gradle.properties`:

| Propiedad | Servicio | Por defecto |
|---|---|---|
| `catalogoUrl` | Catálogo | `http://10.0.2.2:8080` |
| `turnosUrl` | Turnos | `http://10.0.2.2:8081` |

- `10.0.2.2` es la computadora vista desde el emulador de Android: con los servicios levantados en la misma máquina no hace falta cambiar nada.
- Con un teléfono real se usa la IP de la computadora en la red local, sin tocar el código: `./gradlew :composeApp:installDebug -PcatalogoUrl=http://192.168.1.20:8080 -PturnosUrl=http://192.168.1.20:8081`.
- Las URLs tienen que empezar con `http://` o `https://`; si falta una, el build se corta con un mensaje.
- `http://` (sin cifrar) se permite **solo en debug** y solo hacia `10.0.2.2` y `localhost` (`src/debug/res/xml/network_security_config.xml`). La versión release acepta únicamente `https://`.

## Cómo habla con los servicios

- Todos los pedidos pasan por `ClienteHttp` (Ktor): espera hasta 10 segundos para conectar y 15 por pedido, manda el token del usuario en el encabezado `Authorization: Bearer ...` y ignora los campos nuevos que agregue un servicio.
- Cuando un servicio responde un error, el cliente lo convierte en un `ErrorApi`:
  - `ErrorDelServicio`: el status y, si la respuesta es un ProblemDetail, su código (la última parte del `type`, por ejemplo `turno-ocupado` de `urn:turnos:error:turno-ocupado`) y su detalle.
  - `SinConexion`: no se pudo llegar al servicio.
  - `SinRespuesta`: el servicio no respondió a tiempo.
- Las pantallas deciden qué hacer por el tipo de error y su código, nunca por el texto. El texto que ve el usuario lo arma `MensajesDeError`: el detalle en español que ya manda el servicio, o un mensaje propio cuando no hay respuesta.

## Compilar y probar

```bash
./gradlew :composeApp:assembleDebug   # compila el APK de debug
./gradlew :composeApp:installDebug    # lo instala en el emulador o teléfono conectado
./gradlew check                       # corre las pruebas y lint
./gradlew koverHtmlReport             # reporte de cobertura en composeApp/build/reports/kover/html
```

El APK queda en `composeApp/build/outputs/apk/debug/composeApp-debug.apk`. También se puede abrir la carpeta en Android Studio y ejecutar la configuración `composeApp`.

## Integración continua

En cada pull request y en cada push a `dev` y `main`, GitHub Actions compila el APK, corre `check` (pruebas y lint) y genera el reporte de cobertura de Kover, que queda como artefacto de la corrida. Ver `.github/workflows/build.yml`.

## Estructura

```
composeApp/
├── build.gradle.kts                 configuración del módulo: solo Android
└── src/
    ├── commonMain/kotlin/ar/edu/um/prog2/yanez/turnos/
    │   ├── App.kt                   raíz de la app: tema y navegación
    │   ├── config/                  direcciones de los servicios
    │   ├── network/                 cliente HTTP, errores de los servicios y sus mensajes
    │   └── screens/                 pantallas, una clase Screen por archivo
    ├── commonTest/                  pruebas (con el motor falso de Ktor, sin servicios reales)
    ├── androidMain/                 MainActivity, manifiesto y recursos de Android
    └── debug/                       configuración solo de debug: permiso de http hacia la computadora
```

- Paquete y `applicationId`: `ar.edu.um.prog2.yanez.turnos`.
- La app sigue el patrón **MVVM**: cada pantalla dibuja el estado de su `ViewModel` y le manda los eventos del usuario. Las pantallas no llaman a los servicios.
- La raíz (`App`) y las pantallas son **clases**, no funciones sueltas.
